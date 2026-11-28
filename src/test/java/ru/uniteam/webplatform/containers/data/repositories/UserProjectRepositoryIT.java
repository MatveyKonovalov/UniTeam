package ru.uniteam.webplatform.containers.data.repositories;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.uniteam.models.Skill;
import ru.uniteam.models.University;
import ru.uniteam.models.projects.ProjectType;
import ru.uniteam.models.users.ProjectRole;
import ru.uniteam.webplatform.data.entities.ProjectEntity;
import ru.uniteam.webplatform.data.entities.UserEntity;
import ru.uniteam.webplatform.data.entities.UserProjectEntity;
import ru.uniteam.webplatform.data.repositories.ProjectRepository;
import ru.uniteam.webplatform.data.repositories.UserProjectRepository;
import ru.uniteam.webplatform.data.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
public class UserProjectRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.3");

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserProjectRepository userProjectRepository;


    @Test
    void checkAddNewRecordExpectSuccess() {
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);
        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();

        UserProjectEntity up = new UserProjectEntity(user, project, ProjectRole.EMPLOYEE);
        userProjectRepository.save(up);

        assertEquals(1, userProjectRepository.findAll().size());
        Optional<UserProjectEntity> db = userProjectRepository.findById(up.getId());
        assertTrue(db.isPresent());
        assertEquals(up, db.get());
    }

    @Test
    void checkFindByIdExpectSuccess() {
        UserEntity user1 = new UserEntity("Test", "Test", "test1@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user2 = new UserEntity("Test", "Test", "test2@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");

        userRepository.saveAll(List.of(user1, user2));

        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();
        UserProjectEntity up1 = new UserProjectEntity(user1, project, ProjectRole.EMPLOYEE);
        UserProjectEntity up2 = new UserProjectEntity(user2, project, ProjectRole.EMPLOYEE);
        userProjectRepository.saveAll(List.of(up1, up2));


        List<UserProjectEntity> ups = userProjectRepository.findAllByProjectEntityId(project);
        assertEquals(2, ups.size());
        assertEquals(up1, ups.stream().filter(up -> up.getId().equals(up1.getId())).toList().getFirst());
        assertEquals(up2, ups.stream().filter(up -> up.getId().equals(up2.getId())).toList().getFirst());
    }

    @Test
    void checkDBConstraint() {
        UserEntity user1 = new UserEntity("Test", "Test", "test1@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");

        userRepository.save(user1);

        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();

        UserProjectEntity up1 = new UserProjectEntity(user1, project, ProjectRole.EMPLOYEE);
        UserProjectEntity up2 = new UserProjectEntity(user1, project, ProjectRole.EMPLOYEE);
        DataIntegrityViolationException exc = assertThrows(DataIntegrityViolationException.class,
                () -> userProjectRepository.saveAll(List.of(up1, up2)));
    }

    @Test
    void checkFindEmployees(){
        UserEntity user1 = new UserEntity("Test", "Test", "test1@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user2 = new UserEntity("Test", "Test", "test2@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user3 = new UserEntity("Test", "Test", "test3@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user4 = new UserEntity("Test", "Test", "test4@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user5 = new UserEntity("Test", "Test", "test5@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");

        userRepository.saveAll(List.of(user1, user2, user3, user4, user5));

        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();
        UserProjectEntity up1 = new UserProjectEntity(user1, project, ProjectRole.EMPLOYEE);
        UserProjectEntity up2 = new UserProjectEntity(user2, project, ProjectRole.CANDIDATE);
        UserProjectEntity up3 = new UserProjectEntity(user3, project, ProjectRole.CANCELLED);
        UserProjectEntity up4 = new UserProjectEntity(user4, project, ProjectRole.CAPTAIN);
        UserProjectEntity up5 = new UserProjectEntity(user5, project, ProjectRole.SUBCAPTAIN);
        userProjectRepository.saveAll(List.of(up1, up2, up3, up4, up5));


        List<UserProjectEntity> ups = userProjectRepository.findEmployeesByProjectEntityId(project);
        assertEquals(3, ups.size());
        assertEquals(up1, ups.stream().filter(up -> up.getId().equals(up1.getId())).toList().getFirst());
        assertEquals(up4, ups.stream().filter(up -> up.getId().equals(up4.getId())).toList().getFirst());
        assertEquals(up5, ups.stream().filter(up -> up.getId().equals(up5.getId())).toList().getFirst());
    }

    @Test
    void findUserInProjectExpectSuccess(){
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);
        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();

        UserProjectEntity up = new UserProjectEntity(user, project, ProjectRole.EMPLOYEE);
        userProjectRepository.save(up);

        Optional<UserProjectEntity> db = userProjectRepository.findUserInProject(user, project);
        assertTrue(db.isPresent());
        assertEquals(up, db.get());
    }

    @Test
    void findUserInProjectExpectFailure(){
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity user2 = new UserEntity("Test", "Test", "test2@gmail.com",
                University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);
        userRepository.save(user2);

        ProjectEntity project = new ProjectEntity("test", "test",
                0, University.HSE, ProjectType.ANALYTICS, 2);

        projectRepository.save(project);

        entityManager.flush();
        entityManager.clear();

        UserProjectEntity up = new UserProjectEntity(user, project, ProjectRole.EMPLOYEE);
        userProjectRepository.save(up);

        Optional<UserProjectEntity> db = userProjectRepository.findUserInProject(user2, project);
        assertTrue(db.isEmpty());
    }

}
