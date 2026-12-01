# 🎓 UniTeam — Платформа для межстуденческого взаимодействия

<div align="center">

[![Status](https://img.shields.io/badge/status-alpha-orange?style=for-the-badge)](https://github.com/MatveyKonovalov/UniTeam)
[![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-green?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Latest-blue?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![JWT](https://img.shields.io/badge/JWT-Security-blueviolet?style=for-the-badge)](https://jwt.io/)

**Платформа, которая связывает студентов вузов для совместных проектов и командной работы**

[GitHub](https://github.com/MatveyKonovalov/UniTeam) • [О проекте](#-о-проекте) • [Функциональность](#-функциональность) • [Установка](#-установка) • [API](#-api) • [Архитектура](#-архитектура)

</div>

---

<p align="center">
<table>
<tr>
<td width="50%"><img src="https://github.com/user-attachments/assets/d5fd947e-982e-440a-ab85-11a77b96e199" alt="изображение" width="100%"/></td>
<td width="50%"><img src="https://github.com/user-attachments/assets/12be8d8b-b72b-4e3b-a97e-43fc333a16fc" alt="изображение" width="100%"/></td>
</tr>
<tr>
<td width="50%"><img src="https://github.com/user-attachments/assets/1ddfc95c-3d98-4042-94d5-5df5f4ca6c60" alt="изображение" width="100%"/></td>
<td width="50%"><img src="https://github.com/user-attachments/assets/405e5225-1c4a-428b-813a-d5e050205f9b" alt="изображение" width="100%"/></td>
</tr>
</table>
</p>

---


## 🚀 О проекте

**UniTeam** — это веб-платформа, которая помогает студентам внутри одного учебного заведения находить единомышленников и объединяться в команды для выполнения проектов.

### Проблема, которую я решаю

- 😞 Студенты не знают, с кем сотрудничать над проектами
- 📍 Сложно найти людей из своего вуза с нужными навыками
- 🎯 Нет удобного способа управлять командными задачами
- ⏰ Отсутствует система отслеживания дедлайнов

### Моё решение

- ✅ Найти открытые команды в своём вузе за несколько кликов
- ✅ Просмотреть профили участников и их навыки
- ✅ Присоединиться к интересующему проекту
- ✅ Распределять задачи между участниками и отслеживать их статус
- ✅ Отправлять задачи на ревью и принимать результат команды
- ✅ Указывать сроки выполнения задач
- ⏳ Уведомления о дедлайнах (в планах)

---

## ✨ Функциональность

### 👤 Для пользователей

- **Регистрация и авторизация** через JWT токены
- **Профиль студента** с указанием университета, курса и навыков
- **Поиск команд** по вузу и фильтрам
- **Просмотр открытых проектов** с описанием и требованиями
- **Карточка проекта** — описание, стек, состав команды и ваша роль
- **Присоединение к команде** и выход из неё
- **Управление профилем** (редактирование информации)
- **Звёзды проектов** — отметить понравившийся проект и найти его в профиле
- **Мои задачи** — список своих незавершённых задач на главной странице с проектом, сроком и статусом

### 👥 Для командных лидеров

- **Создание проекта** с указанием целей и требований
- **Редактирование проекта** (название, описание, стек технологий)
- **Рассмотрение заявок** — принять или отклонить кандидата
- **Управление составом** — удаление участников
- **Управление ролями** — назначение и снятие заместителя
- **Выдача задач** участникам (капитан — заместителям и участникам, заместитель — участникам)
- **Ревью задач** — выполнить или отправить на доработку (капитан проверяет задачи замов и участников, заместитель — задачи участников)
- **Отслеживание прогресса** — статусы задач и вкладки «Текущие» и «История» на карточке проекта

### 📋 Задачи

Задачи живут внутри проекта и назначаются конкретному участнику.

**Жизненный цикл задачи:**

1. Капитан или заместитель выдаёт задачу — статус **«Не начата»** (`ACTIVE`).
2. Исполнитель нажимает «Взять в работу» — статус **«В работе»** (`IN_PROGRESS`).
3. Исполнитель отправляет задачу на ревью — статус **«На ревью»** (`ON_REVIEW`).
4. Проверяющий либо отмечает задачу выполненной (`COMPLETED`), либо отправляет на доработку (`UNDER_DEVELOPMENT`). Задача на доработке можно снова отправить на ревью.

**Где что видно:**

- **Главная страница** — блок «Мои задачи»: открытые задачи с кнопками «Взять в работу» и «На ревью», выполненные — в свёрнутом списке.
- **Карточка проекта** — блок «Задачи проекта» (только для участников проекта):
  - вкладка «Текущие» — все задачи, кроме выполненных, отсортированы по сроку;
  - вкладка «История» — все задачи проекта, включая выполненные;
  - просроченные незавершённые задачи подсвечиваются.

### 🔑 Роли в проекте

Интерфейс показывает только те действия, которые доступны текущему пользователю в конкретном проекте. Права проверяются и на бэкенде.

| Действие | Капитан | Заместитель | Участник | Не в проекте |
|---|:---:|:---:|:---:|:---:|
| Просмотр карточки и состава | ✅ | ✅ | ✅ | ✅ |
| Подать заявку | — | — | — | ✅ |
| Покинуть проект | ✅ | ✅ | ✅ | — |
| Редактировать проект | ✅ | ✅ | — | — |
| Принимать / отклонять заявки | ✅ | ✅ | — | — |
| Удалить участника | ✅ | ✅ | — | — |
| Удалить заместителя | ✅ | — | — | — |
| Назначить / понизить заместителя | ✅ | — | — | — |
| Выдать задачу | ✅ | ✅ | — | — |
| Взять задачу в работу и отправить на ревью (свои задачи) | ✅ | ✅ | ✅ | — |
| Провести ревью задачи заместителя | ✅ | — | — | — |
| Провести ревью задачи участника | ✅ | ✅ | — | — |

Заместитель выдаёт задачи только участникам, капитан — заместителям и участникам. Ревью проводят только над задачами в статусе «На ревью»: выполнить или отправить на доработку.

Если капитан покидает проект, его роль переходит заместителю (или другому участнику). Если уходит последний участник, проект удаляется.

### 🛡️ Безопасность

- **JWT аутентификация** для защиты endpoints
- **Role-based access control** (RBAC) — разделение прав
- **Шифрование паролей** с использованием BCrypt
- **Проверка принадлежности** к команде перед доступом

---

## 🛠️ Стек технологий

### Backend
- **Java 21** — современная версия языка
- **Spring Boot 4.1** — фреймворк для быстрой разработки
- **Spring Security** — аутентификация и авторизация
- **Spring Data JPA** — работа с базой данных
- **JWT (jjwt)** — токены для безопасности

### Frontend
- **Vanilla JS** — одностраничный интерфейс в `frontend-server/public/index.html`
- **Node.js 18+** — отдельный сервер, раздающий интерфейс и проксирующий `/api/...` в backend (без внешних npm-зависимостей)

### Database
- **PostgreSQL** — надёжная реляционная БД
- **Hibernate** — ORM для работы с данными

### Build & Tools
- **Gradle Kotlin DSL** — управление зависимостями
- **Lombok** — уменьшение boilerplate кода
- **JUnit 5** — модульное тестирование

### Architecture
- **Multi-module проект** (webplatform + domain)
- **Clean Architecture** — разделение на слои
- **DTO паттерн** — для передачи данных между слоями
- **Service слой** — бизнес-логика
- **Repository паттерн** — работа с БД

---

## 📦 Установка

### Требования

- JDK 21
- PostgreSQL (настройки подключения — в `src/main/resources/application.properties`)
- Gradle (или IntelliJ IDEA)
- Node.js 18 или новее

### Запуск

```bash
# 1. Клонировать репозиторий
git clone https://github.com/MatveyKonovalov/UniTeam.git
cd UniTeam

# 2. Запустить PostgreSQL и backend (http://localhost:8080)
gradle bootRun

# 3. В другом терминале запустить frontend (http://localhost:3000)
cd frontend-server
npm start
```

Открой **http://localhost:3000**. Проверить frontend-сервер можно по `http://localhost:3000/health`.

Если backend работает на другом адресе:

```bash
BACKEND_URL=http://localhost:8081 PORT=3000 npm start
```

Параметры frontend-сервера задаются переменными окружения: `PORT` (по умолчанию `3000`) и `BACKEND_URL` (по умолчанию `http://localhost:8080`).

---

## 🔌 API

Базовый префикс: `/api/v0`. Все эндпоинты, кроме `auth` и `info`, требуют заголовок `Authorization: Bearer <accessToken>`.

| Группа | Эндпоинты |
|---|---|
| Авторизация | `POST /auth/register`, `POST /auth/login`, `POST /auth/logout` |
| Справочники | `GET /info/universities`, `GET /info/skills`, `GET /info/projectTypes` |
| Профиль | `GET /users`, `POST /users/add_skill/{skill}`, `DELETE /users/delete_skill/{skill}`, `POST /users/set_course/{course}`, `POST /users/set_university/{un}` |
| Участие в проектах | `POST /users/join_project/{projectId}`, `DELETE /users/leave_project/{projectId}` |
| Проекты | `GET /projects`, `POST /projects`, `GET /projects/{id}`, `PUT /projects/{id}/common_info` |
| Состав и заявки | `GET /projects/{id}/members`, `GET /projects/{id}/candidates`, `GET /projects/{id}/cancelled_candidates`, `POST /projects/{id}/add/{userId}`, `POST /projects/{id}/cancel/{userId}` |
| Роли | `POST /projects/{id}/appoint_as_deputy/{userId}`, `POST /projects/{id}/demote_position/{userId}`, `DELETE /projects/{id}/{userId}` |
| Звёзды | `POST /users/give_star/{projectId}`, `DELETE /users/delete_star/{projectId}`, `POST /users/projects_star` |
| Задачи | `POST /users/tasks` (мои задачи), `POST /users/tasks/project/{projectId}` (задачи проекта), `POST /users/tasks/give_task/{projectId}/{userId}`, `POST /users/tasks/apply/{taskId}`, `POST /users/tasks/onreview/{taskId}`, `POST /users/tasks/under_develop/{taskId}`, `POST /users/task/complete/{taskId}` |

Эндпоинты задач и звёзд принимают `POST` без тела, кроме `give_task` (тело — JSON с `title`, `description`, `taskType`, `projectId`, `userId`, необязательным `deadLine`).

---

## Бизнес логика

### Для пользователей
- **Количество навыков** - максимум пользователь может владеть 10 навыками
- **Количество проектов** - максимум пользователь может состоять в 5 проектах
- **Курс** - от 1 до 6
- **Ограничение на курс** - не может присоединиться к проекту,
  если его курс меньше минимального указанного в этом проекте

### Для проектов
- **Стек технологий** - максимум 20 технологий в стеке

### Для задач
- **Выдача** - задачу выдают капитан и заместители с учётом ролей исполнителя (см. таблицу выше)
- **Отправка на ревью** - только из статуса «В работе» или «На доработке»
- **Ревью** - только для задач в статусе «На ревью»





---

## 🏗 Архитектура

Backend разделён на два Gradle-модуля:

| Модуль | Содержимое |
|--------|------------|
| **domain** | Чистая доменная логика (enum'ы, use-case проверки, исключения) без Spring |
| **webplatform** | Spring Boot: контроллеры → сервисы → репозитории → JPA / PostgreSQL |

Слои (сверху вниз):

1. **Controllers** — `AuthController`, `CommonInfo` (открытые); `ProjectController`, `UserController`, `TaskController` (с JWT)
2. **Services** — `UserService`, `ProjectService`, `ProjectTaskService`, `CommonHelper`, `DeleteUserInProject`, мапперы (`UserMapper`, `ProjectMapper`, `ProjectTaskMapper`), справочники (`SkillService`, `UniversityService`, `ProjectTypeService`)
3. **Repositories** — Spring Data JPA (`UserRepository`, `ProjectRepository`, `UserProjectRepository`, `ProjectTaskRepository`)
4. **Entities** — `UserEntity`, `ProjectEntity`, `UserProjectEntity`, `ProjectTaskEntity`
5. **Domain** — `University`, `Skill`, `ProjectRole`, `TaskStatus`, `TaskType`, use-case'ы проверки

Безопасность: JWT (access + refresh), BCrypt, права по роли в проекте и в системе.

📐 Подробное описание — в **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)**: диаграммы слоёв, модели данных, жизненного цикла задачи, бизнес-правила и структура тестов. Диаграмма классов — **[docs/class-diagram.puml](docs/class-diagram.puml)**.

---

## 🧪 Тесты

Автотесты написаны на **JUnit 5** и **Mockito**.

### Что покрыто

**domain (unit):**
- `CheckEmailUseCase`, `CheckCourse`, `CheckNotNull`, `CheckUniversity`, `CanUserBorrowProject`, `CheckUserSkills`
- `University`, `Skill`, `UserData`, enum'ы, исключения, `Pair`

**src (unit + Mockito):**
- **Сервисы:** `UserService`, `ProjectService`, `ProjectTaskService`, `CommonHelper`, `DeleteUserInProject`, справочники
- **Мапперы:** `UserMapper`, `ProjectMapper`, `ProjectTaskMapper`
- **Контроллеры:** `ProjectController`, `UserController`, `TaskController`, `CommonInfo`, `UserGetterFromRequest`
- Репозитории мокаются в service-тестах

### Запуск

```bash
# все тесты
./gradlew test

# только domain
./gradlew :domain:test

# тесты + отчёт покрытия Jacoco
./gradlew test jacocoTestReport
```

Отчёт покрытия: `build/reports/jacoco/test/html/index.html`

Unit-тесты не требуют базы данных. Интеграционные тесты (`*IT`) поднимают **PostgreSQL в Testcontainers**, поэтому для их запуска нужен Docker. Конфигурация тестов — `src/test/resources/application.properties`.

Структура тестовых классов — в [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#8-тесты).


---
<div align="center">

**Сделано с ❤️ для студентов**

⭐ Если проект вам нравится, не забудьте поставить звёздочку на [GitHub](https://github.com/MatveyKonovalov/UniTeam)!

</div>