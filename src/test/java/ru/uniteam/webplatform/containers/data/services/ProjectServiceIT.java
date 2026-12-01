package ru.uniteam.webplatform.containers.data.services;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.uniteam.models.Skill;
import ru.uniteam.models.University;
import ru.uniteam.models.exceptions.UserHasTooManyProjectsException;
import ru.uniteam.models.projects.ProjectType;
import ru.uniteam.models.users.ProjectRole;
import ru.uniteam.webplatform.data.entities.ProjectEntity;
import ru.uniteam.webplatform.data.entities.UserEntity;
import ru.uniteam.webplatform.data.entities.dto.projects.PostProject;
import ru.uniteam.webplatform.data.entities.dto.projects.ProjectAllInfo;
import ru.uniteam.webplatform.data.repositories.ProjectRepository;
import ru.uniteam.webplatform.data.repositories.UserRepository;
import ru.uniteam.webplatform.data.services.projects.ProjectMapper;
import ru.uniteam.webplatform.data.services.projects.ProjectService;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
public class ProjectServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.3");

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void checkAddNewProjectExpectSuccess() {
        UserEntity captain = getUser();
        userRepository.save(captain);

        PostProject project = getPostProject();

        ProjectAllInfo info = projectService.addNewProject(captain, project);
        assertEquals(1, projectRepository.findAll().size());
        Optional<ProjectEntity> projectInDb = projectRepository.findById(info.project().id());
        ProjectEntity projectEntity = projectMapper.toProjectEntityFromPostProject(project, captain.getUniversity());

        assertTrue(projectInDb.isPresent());
        assertEquals(projectEntity.getName(), projectInDb.get().getName());
        assertEquals(projectEntity.getDescription(), projectInDb.get().getDescription());
        assertEquals(projectEntity.getMinCourse(), projectInDb.get().getMinCourse());
        assertEquals(projectEntity.getSkills(), projectInDb.get().getSkills());
        assertEquals(projectEntity.getProjectType(), projectInDb.get().getProjectType());
        assertEquals(projectEntity.getStars(), projectInDb.get().getStars());
    }

    @Test
    void checkAddNewProjectExpectFailureCaptainCourseLowerThanMin() {
        UserEntity captain = getUser();
        userRepository.save(captain);

        PostProject project = getPostProject(2);
        assertThrows(IllegalArgumentException.class, () -> projectService.addNewProject(captain, project));
    }

    @Test
    void captainHasTooManyProjectExpectFailure(){
        UserEntity captain = getUser();

        for (int i = 0; i < 5; i++){
            captain.addProjectEntity(getProject(), ProjectRole.CAPTAIN);
        }
        assertThrows(UserHasTooManyProjectsException.class, () -> captain.addProjectEntity(getProject(), ProjectRole.CAPTAIN));
    }


    // help func
    private UserEntity getUser() {
        return new UserEntity("test",
                "test",
                "test@gmail.com",
                University.HSE,
                Set.of(Skill.AGILE),
                1, "a");
    }

    private ProjectEntity getProject() {
        return new ProjectEntity("test", "test", University.HSE, ProjectType.ANALYTICS, 1);
    }
//
//    private ProjectEntity getProject(int minCourse) {
//        return new ProjectEntity("test", "test", University.HSE, ProjectType.ANALYTICS, minCourse);
//    }

    private PostProject getPostProject() {
        return new PostProject("test", "test", ProjectType.ANALYTICS, List.of(Skill.AGILE), 1);
    }

    private PostProject getPostProject(int minCourse) {
        return new PostProject("test", "test", ProjectType.ANALYTICS, List.of(Skill.AGILE), minCourse);
    }
}
