package ru.uniteam.webplatform.containers.data.repositories;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.uniteam.models.Skill;
import ru.uniteam.models.University;
import ru.uniteam.models.projects.ProjectType;
import ru.uniteam.webplatform.data.entities.ProjectEntity;
import ru.uniteam.webplatform.data.entities.UserEntity;
import ru.uniteam.webplatform.data.repositories.ProjectRepository;
import ru.uniteam.webplatform.data.repositories.UserRepository;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class ProjectRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.3");

    @Autowired
    private ProjectRepository repository;

    @Autowired
    private UserRepository userRepository;


    @Test
    void addProjectExpectSuccess() {
        ProjectEntity project = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);

        repository.save(project);

        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById(project.getProjectId()).isPresent());
        assertEquals(project, repository.findById(project.getProjectId()).get());
    }

    @Test
    void checkProjectOrderExpectSuccess() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        UserEntity person = new UserEntity("a", "b", "test@gmail.com", University.HSE, Set.of(Skill.AGILE), 1, "a");

        userRepository.save(person);

        repository.save(project1);
        repository.save(project2);

        person.addProjectStar(project2);
        List<ProjectEntity> projects = repository.findAll();
        assertEquals(2, projects.size());
        assertEquals(project2, projects.getFirst());
        assertEquals(project1, projects.get(1));
    }

    @Test
    void checkProjectFindByMinCourse() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 1);

        repository.save(project1);
        repository.save(project2);

        List<ProjectEntity> projects = repository.findProjectEntitiesByMinCourse(1);
        assertEquals(1, projects.size());
        assertEquals(project2, projects.getFirst());
    }

    @Test
    void checkProjectFindByUniversity() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.MEPHI, ProjectType.ANALYTICS, 1);

        repository.save(project1);
        repository.save(project2);

        List<ProjectEntity> projects = repository.findProjectEntitiesByUniversity(University.HSE);
        assertEquals(1, projects.size());
        assertEquals(project1, projects.getFirst());
    }

    @Test
    void checkProjectFindByMinCourseAndUniversityExpectSecond() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 1);

        repository.save(project1);
        repository.save(project2);

        List<ProjectEntity> projects = repository.findProjectsByUniversityAndMinCourse(University.HSE, 1);
        assertEquals(1, projects.size());
        assertEquals(project2, projects.getFirst());
    }

    @Test
    void checkProjectFindByMinCourseAndUniversityExpectZeroIncorrectCourse() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.MAI, ProjectType.ANALYTICS, 1);

        repository.save(project1);
        repository.save(project2);

        List<ProjectEntity> projects = repository.findProjectsByUniversityAndMinCourse(University.HSE, 1);
        assertTrue(projects.isEmpty());
    }

    @Test
    void checkProjectFindByMinCourseAndUniversityExpectZeroIncorrectUn() {
        ProjectEntity project1 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 2);
        ProjectEntity project2 = new ProjectEntity("test", "test",
                 University.HSE, ProjectType.ANALYTICS, 1);

        repository.save(project1);
        repository.save(project2);

        List<ProjectEntity> projects = repository.findProjectsByUniversityAndMinCourse(University.MAI, 4);
        assertTrue(projects.isEmpty());
    }
}
