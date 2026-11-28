package ru.uniteam.webplatform.containers.data.repositories;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.uniteam.models.Skill;
import ru.uniteam.models.University;
import ru.uniteam.models.projects.ProjectType;
import ru.uniteam.models.tasks.TaskStatus;
import ru.uniteam.models.tasks.TaskType;
import ru.uniteam.models.users.ProjectRole;
import ru.uniteam.webplatform.data.entities.ProjectEntity;
import ru.uniteam.webplatform.data.entities.ProjectTaskEntity;
import ru.uniteam.webplatform.data.entities.UserEntity;
import ru.uniteam.webplatform.data.entities.UserProjectEntity;
import ru.uniteam.webplatform.data.repositories.ProjectRepository;
import ru.uniteam.webplatform.data.repositories.ProjectTaskRepository;
import ru.uniteam.webplatform.data.repositories.UserProjectRepository;
import ru.uniteam.webplatform.data.repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class ProjectTaskRepositoryIT {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.3");

    @Autowired
    private ProjectTaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserProjectRepository userProjectRepository;
    @Autowired
    private EntityManager em;

    @Test
    void getProjectTask_returnsOnlyTasksOfGivenProject() {
        UserEntity user = saveUser("a@example.com");
        ProjectEntity p1 = saveProject("P1");
        ProjectEntity p2 = saveProject("P2");
        UserProjectEntity up1 = saveMembership(user, p1, ProjectRole.EMPLOYEE);
        UserProjectEntity up2 = saveMembership(user, p2, ProjectRole.EMPLOYEE);
        saveTask(up1, "в первом проекте", LocalDateTime.now().plusDays(1));
        saveTask(up2, "во втором проекте", LocalDateTime.now().plusDays(2));
        flushAndClear();

        List<ProjectTaskEntity> result = taskRepository.getProjectTask(p1);

        assertThat(result).extracting(ProjectTaskEntity::getTitle)
                .containsExactly("в первом проекте");
    }

    @Test
    void getProjectTask_ordersByDeadline() {
        UserEntity user = saveUser("a@example.com");
        ProjectEntity project = saveProject("P");
        UserProjectEntity up = saveMembership(user, project, ProjectRole.EMPLOYEE);
        saveTask(up, "поздняя", LocalDateTime.now().plusDays(5));
        saveTask(up, "ранняя", LocalDateTime.now().plusDays(1));
        flushAndClear();

        List<ProjectTaskEntity> result = taskRepository.getProjectTask(project);

        assertThat(result).extracting(ProjectTaskEntity::getTitle)
                .containsExactly("ранняя", "поздняя");
    }

    @Test
    void getUserTasks_returnsTasksOfUserAcrossProjects() {
        UserEntity alice = saveUser("alice@example.com");
        UserEntity bob = saveUser("bob@example.com");
        ProjectEntity p1 = saveProject("P1");
        ProjectEntity p2 = saveProject("P2");
        UserProjectEntity aliceP1 = saveMembership(alice, p1, ProjectRole.EMPLOYEE);
        UserProjectEntity aliceP2 = saveMembership(alice, p2, ProjectRole.EMPLOYEE);
        UserProjectEntity bobP1 = saveMembership(bob, p1, ProjectRole.EMPLOYEE);
        saveTask(aliceP1, "алиса-1", LocalDateTime.now().plusDays(1));
        saveTask(aliceP2, "алиса-2", LocalDateTime.now().plusDays(2));
        saveTask(bobP1, "боб", LocalDateTime.now().plusDays(3));
        flushAndClear();

        List<ProjectTaskEntity> result = taskRepository.getUserTasks(alice);

        assertThat(result).extracting(ProjectTaskEntity::getTitle)
                .containsExactly("алиса-1", "алиса-2");
    }

    @Test
    void deleteAllTasksByUserAndProject_removesOnlyThatUsersTasksInProject() {
        UserEntity alice = saveUser("alice@example.com");
        UserEntity bob = saveUser("bob@example.com");
        ProjectEntity p1 = saveProject("P1");
        ProjectEntity p2 = saveProject("P2");
        UserProjectEntity aliceP1 = saveMembership(alice, p1, ProjectRole.EMPLOYEE);
        UserProjectEntity aliceP2 = saveMembership(alice, p2, ProjectRole.EMPLOYEE);
        UserProjectEntity bobP1 = saveMembership(bob, p1, ProjectRole.EMPLOYEE);
        saveTask(aliceP1, "удалится", LocalDateTime.now().plusDays(1));
        saveTask(aliceP2, "останется у алисы в другом проекте", LocalDateTime.now().plusDays(1));
        saveTask(bobP1, "останется у боба", LocalDateTime.now().plusDays(1));
        flushAndClear();

        taskRepository.deleteAllTasksByUserAndProject(alice, p1);
        flushAndClear();

        assertThat(taskRepository.findAll())
                .extracting(ProjectTaskEntity::getTitle)
                .containsExactlyInAnyOrder("останется у алисы в другом проекте", "останется у боба");
    }

    @Test
    void changingTaskStatus_isPersisted() {
        UserEntity user = saveUser("a@example.com");
        ProjectEntity project = saveProject("P");
        UserProjectEntity up = saveMembership(user, project, ProjectRole.EMPLOYEE);
        ProjectTaskEntity task = saveTask(up, "задача", LocalDateTime.now().plusDays(1));
        flushAndClear();

        ProjectTaskEntity loaded = taskRepository.findById(task.getId()).orElseThrow();
        loaded.setTaskStatus(TaskStatus.ON_REVIEW);
        flushAndClear();

        ProjectTaskEntity reloaded = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(reloaded.getTaskStatus()).isEqualTo(TaskStatus.ON_REVIEW);
    }

    // ----- вспомогательные методы -----

    private UserEntity saveUser(String email) {
        UserEntity user = new UserEntity("Ivan", "Ivanov", email, University.MSU,
                new HashSet<>(Set.of(Skill.JAVA)), 3, "password-hash");
        return userRepository.save(user);
    }

    private ProjectEntity saveProject(String name) {
        ProjectEntity project = new ProjectEntity(name, "Описание", 0,
                University.MSU, ProjectType.DEVELOPMENT, 1);
        return projectRepository.save(project);
    }

    private UserProjectEntity saveMembership(UserEntity user, ProjectEntity project, ProjectRole role) {
        return userProjectRepository.save(new UserProjectEntity(user, project, role));
    }

    private ProjectTaskEntity saveTask(UserProjectEntity up, String title, LocalDateTime deadline) {
        ProjectTaskEntity task = new ProjectTaskEntity(title, "Описание", TaskStatus.ACTIVE,
                TaskType.BACKEND, up, deadline);
        return taskRepository.save(task);
    }

    private void flushAndClear() {
        em.flush();
        em.clear();
    }
}