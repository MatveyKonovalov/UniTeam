# Архитектура UniTeam

Этот документ описывает устройство backend-части платформы UniTeam: модули, слои, модель данных, бизнес-правила, безопасность и тесты. Общее описание проекта и инструкция по запуску — в [README.md](../README.md).

Диаграммы:

- **Компоненты и слои** — раздел [Слои](#2-слои) ниже (Mermaid).
- **Модель данных** — раздел [Модель данных](#4-модель-данных) (Mermaid).
- **Жизненный цикл задачи** — раздел [Задачи](#5-задачи) (Mermaid).
- **Диаграмма классов** — [class-diagram.puml](class-diagram.puml) (PlantUML).

---

## 1. Модули

Проект состоит из двух Gradle-модулей:

| Модуль | Пакет | Назначение |
|--------|-------|------------|
| **domain** | `ru.uniteam.models`, `ru.uniteam.usecases`, `ru.uniteam.datastructure` | Чистая доменная логика: enum'ы (`University`, `Skill`, `ProjectRole`, `TaskStatus`, `TaskType`, `ProjectType`, `Role`), use-case проверки, доменные исключения. Не зависит от Spring. |
| **webplatform** | `ru.uniteam.webplatform` | Spring Boot приложение: контроллеры, сервисы, репозитории, JPA-сущности, безопасность. Зависит от `domain`. |

Отдельно в корне лежит `frontend-server/` — Node.js-сервер без внешних зависимостей, который раздаёт `public/index.html` и проксирует запросы `/api/...` в backend. Он не входит в Gradle-сборку.

---

## 2. Слои

```mermaid
flowchart TD
    subgraph Client["Клиент"]
        UI["index.html (Vanilla JS)"]
        FS["frontend-server (Node.js, прокси /api)"]
    end

    subgraph Web["webplatform (Spring Boot)"]
        direction TB
        subgraph Ctrl["Controllers"]
            AC["AuthController"]
            CI["CommonInfo"]
            PC["ProjectController"]
            UC["UserController"]
            TC["TaskController"]
            GEH["GlobalExceptionHandler"]
        end
        subgraph Sec["Security"]
            SC["SecurityConfig"]
            JF["JwtAuthenticationFilter"]
            JTP["JwtTokenProvider"]
            TS["TokenService"]
            CUDS["CustomUserDetailsService"]
        end
        subgraph Svc["Services"]
            US["UserService"]
            PS["ProjectService"]
            PTS["ProjectTaskService"]
            CH["CommonHelper"]
            DUP["DeleteUserInProject"]
            REF["SkillService / UniversityService / ProjectTypeService"]
            MAP["UserMapper / ProjectMapper / ProjectTaskMapper"]
        end
        subgraph Repo["Repositories (Spring Data JPA)"]
            UR["UserRepository"]
            PR["ProjectRepository"]
            UPR["UserProjectRepository"]
            PTR["ProjectTaskRepository"]
        end
        subgraph Ent["Entities"]
            UE["UserEntity"]
            PE["ProjectEntity"]
            UPE["UserProjectEntity"]
            PTE["ProjectTaskEntity"]
        end
    end

    subgraph Domain["domain (без Spring)"]
        DM["enum'ы + use-case проверки + исключения"]
    end

    DB[(PostgreSQL)]

    UI --> FS --> Ctrl
    AC --> TS
    JF --> CUDS
    Ctrl --> Svc
    Svc --> Repo
    Repo --> Ent
    Ent --> DB
    Ent -.использует.-> Domain
    Svc -.использует.-> Domain
```

Запросы проходят сверху вниз: контроллер получает пользователя из JWT (`UserGetterFromRequest`), передаёт его в сервис, сервис проверяет права и бизнес-правила, работает с репозиториями и возвращает DTO (Java records), которые собирают мапперы.

---

## 3. Контроллеры и API

Базовый префикс — `/api/v0` (`CommonPrefix.PREFIX`).

| Контроллер | Префикс | Доступ | Зависимости |
|------------|---------|--------|-------------|
| `AuthController` | `/auth` | открытый | `AuthenticationManager`, `JwtTokenProvider`, `TokenService`, `UserRepository`, `UserMapper` |
| `CommonInfo` | `/info` | открытый | `UniversityService`, `SkillService`, `ProjectTypeService` |
| `ProjectController` | `/projects` | JWT | `UserService`, `ProjectService` |
| `UserController` | `/users` | JWT | `UserService`, `ProjectService` |
| `TaskController` | `/users` (задачи) | JWT | `ProjectTaskService`, `UserService` |

`ProjectController`, `UserController` и `TaskController` наследуют `UserGetterFromRequest`, который достаёт текущего `UserEntity` из контекста безопасности.

`GlobalExceptionHandler` переводит исключения в `ApiResponse`:
- `IllegalArgumentException` → 404 (`handleNotFound`);
- `PermissionException` → 403 (`handleForbidden`);
- прочие исключения → 500 (`handleAll`).

---

## 4. Модель данных

```mermaid
erDiagram
    users ||--o{ users_projects : "состоит в"
    projects ||--o{ users_projects : "содержит"
    users_projects ||--o{ projects_tasks : "выполняет"
    users ||--o{ students_stars : "ставит звезду"
    projects ||--o{ students_stars : "получает звезду"
    users ||--o{ users_skills : "владеет"
    projects ||--o{ projects_skills : "требует"

    users {
        bigint user_id PK
        varchar email UK
        varchar first_name
        varchar last_name
        varchar password_hash
        varchar university
        int course
        int current_amount_project
        varchar user_role_in_system
        varchar refresh_token
        timestamp refresh_token_expire
    }
    projects {
        bigint project_id PK
        varchar name
        varchar description
        varchar university
        varchar project_type
        int min_course
    }
    users_projects {
        bigint id PK
        bigint user_id FK
        bigint project_id FK
        varchar role
        timestamp joining_time
    }
    projects_tasks {
        bigint id PK
        bigint up_id FK
        varchar title
        varchar description
        varchar task_status
        varchar task_type
        timestamp dead_line
    }
    students_stars {
        bigint student_id FK
        bigint project_id FK
    }
    users_skills {
        bigint user_id FK
        varchar skill
    }
    projects_skills {
        bigint project_id FK
        varchar skill
    }
```

Ключевые моменты:

- **`users_projects`** (`UserProjectEntity`) — связь «пользователь ↔ проект» с ролью в проекте. Уникальность пары `(user_id, project_id)` задана ограничением `uk_user_project`.
- **`projects_tasks`** (`ProjectTaskEntity`) ссылается не на пользователя напрямую, а на членство `UserProjectEntity` (`up_id`). Поэтому задача всегда привязана к конкретному членству в проекте. При удалении участника из проекта его задачи в этом проекте удаляются вместе с членством (`DeleteUserInProject.deleteUserFromProject`).
- **Звёзды** — связь M:N между `UserEntity` и `ProjectEntity` через таблицу `students_stars` с уникальным ограничением `uk_user_project_star`.
- Навыки пользователей и проектов хранятся как `@ElementCollection` из enum'а `Skill`.

---

## 5. Задачи

### Статусы

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: выдана капитаном или замом
    ACTIVE --> IN_PROGRESS: исполнитель «Взять в работу»
    IN_PROGRESS --> ON_REVIEW: «Отправить на ревью»
    UNDER_DEVELOPMENT --> ON_REVIEW: «Отправить на ревью»
    ON_REVIEW --> COMPLETED: ревьюер принял
    ON_REVIEW --> UNDER_DEVELOPMENT: ревьюер вернул на доработку
    COMPLETED --> [*]
```

### Кто что может

Выдача задачи (`ProjectTaskService.giveNewTask`): капитан может выдавать задачи заместителям и участникам, заместитель — только участникам. Ревью (`completeTask`, `underDevelopmentTask`): капитан проверяет задачи заместителей и участников, заместитель — задачи участников. Проверки выполняются в сервисе, `PermissionException` возвращает 403. Полная матрица прав — в README.

### Сценарий выдачи и ревью

```mermaid
sequenceDiagram
    actor C as Капитан
    actor U as Участник
    participant TC as TaskController
    participant PTS as ProjectTaskService
    participant CH as CommonHelper
    participant PTR as ProjectTaskRepository

    C->>TC: POST /users/tasks/give_task/{projectId}/{userId}
    TC->>PTS: giveNewTask(executor, employeeId, projectId, task)
    PTS->>CH: getMembers(projectId), isCaptainOrSubCaptain(...)
    PTS->>PTR: save(ProjectTaskEntity со статусом ACTIVE)
    PTS-->>TC: ProjectTaskGet
    TC-->>C: 200 OK

    U->>TC: POST /users/tasks/apply/{taskId}
    TC->>PTS: applyTask(executor, taskId)
    PTS->>PTR: статус IN_PROGRESS
    U->>TC: POST /users/tasks/onreview/{taskId}
    TC->>PTS: sendTaskOnReview(executor, taskId)
    PTS->>PTR: статус ON_REVIEW

    C->>TC: POST /users/task/complete/{taskId}
    TC->>PTS: completeTask(executor, taskId)
    PTS->>PTR: статус COMPLETED
```

---

## 6. Бизнес-правила

| Правило | Значение | Где реализовано |
|---------|----------|-----------------|
| Навыков у пользователя | максимум 10 | `CheckUserSkills` (domain) |
| Навыков в стеке проекта | максимум 20 | `CheckUniversityStack` (domain), `ProjectEntity.addSkill` |
| Проектов у пользователя | максимум 5 | `CanUserBorrowProject.canBorrow` (domain), `UserEntity.canBorrowNewProject` |
| Курс студента | от 1 до 6 | `CheckCourse` (domain), `UserEntity.setCourse` |
| Курс для вступления | не ниже `minCourse` проекта | `UserEntity.addProjectEntity` |
| Email | проверка формата | `CheckEmailUseCase` (domain) |
| Выход последнего участника | проект удаляется | см. README (раздел «Роли в проекте») |

Пользователь, отменённый в проекте (`CANCELLED`), не занимает слот из пяти проектов: счётчик `currentAmountProject` уменьшается в `projectCancel` и `leaveTheProject`.

---

## 7. Безопасность

- **Аутентификация** — JWT. Access-токен живёт 1 час (`jwt.access-token-expiration`), refresh-токен — 30 дней (`jwt.refresh-token-expiration`).
- **Фильтр** — `JwtAuthenticationFilter` проверяет заголовок `Authorization: Bearer <token>`. `SecurityConfig` открывает `/api/v0/auth/**`, `/api/v0/info/**` и `OPTIONS`-запросы; `/api/v0/projects/**` и `/api/v0/users/**` требуют роли, путь `/api/v0/admin/**` — роль `ADMIN`, остальные запросы требуют аутентификации.
- **Refresh-токен** хранится в таблице `users` (`refresh_token`, `refresh_token_expire`) и управляется `TokenService`: сохранение, проверка, отзыв при выходе.
- **Пароли** хешируются через `PasswordEncoder` (BCrypt).
- **Права в проекте** определяются ролью `ProjectRole` из `UserProjectEntity`. Интерфейс скрывает недоступные действия, но проверка выполняется на backend.

---

## 8. Тесты

Тесты разделены на три группы:

| Группа | Расположение | Инструменты | Что проверяет |
|--------|--------------|-------------|---------------|
| Domain (unit) | `domain/src/test` | JUnit 5 | use-case проверки, enum'ы, `University`, `Skill`, `Pair` |
| Unit с моками | `src/test/.../data/services`, `.../controllers` | JUnit 5, Mockito | сервисы, мапперы, контроллеры, `DeleteUserInProject` |
| Integration (IT) | `src/test/.../containers` | Testcontainers (PostgreSQL 18.3), H2 для конфигурации | репозитории, `ProjectServiceIT`, контекст приложения |

Структура:

```
src/test/java/ru/uniteam/webplatform/
├── controllers/
│   ├── closed/   UserControllerTest, TaskControllerTest, ProjectControllerTest, UserGetterFromRequestTest
│   └── opened/   CommonInfoTest
├── data/
│   ├── services/
│   │   ├── projects/  ProjectServiceTest, ProjectMapperTest
│   │   ├── users/     UserServiceTest, UserMapperTest
│   │   ├── tasks/     ProjectTaskServiceTest, ProjectTaskMapperTest
│   │   └── CommonHelperTest, CommonServicesTest
│   └── entities/usecases/  DeleteUserInProjectTest
└── containers/
    ├── ApplicationContextIT
    └── data/
        ├── services/       ProjectServiceIT
        └── repositories/   ProjectRepositoryIT, UserRepositoryIT, UserProjectRepositoryIT, ProjectTaskRepositoryIT
```

Запуск:

```bash
./gradlew test                  # все тесты
./gradlew :domain:test          # только domain
./gradlew test jacocoTestReport # с отчётом покрытия
```

Integration-тесты требуют Docker, так как поднимают PostgreSQL в контейнере.

---

## 9. CI

Файл `.github/workflows/ci.yml` запускается на push и pull request в ветки `main`, `master`, `develop`:

1. установка JDK 21 (Temurin);
2. `./gradlew build -x test`;
3. `./gradlew test jacocoTestReport`;
4. загрузка результатов тестов как артефакта.

---

## 10. Диаграмма классов

Полная диаграмма классов с зависимостями, сущностями и доменными enum'ами — в [class-diagram.puml](class-diagram.puml). Открыть можно в IntelliJ IDEA (плагин PlantUML), в VS Code (расширение PlantUML) или на [plantuml.com](https://www.plantuml.com/plantuml/uml).