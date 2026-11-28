package ru.uniteam.webplatform.containers.data.repositories;


import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.uniteam.models.Skill;
import ru.uniteam.models.University;
import ru.uniteam.webplatform.data.entities.UserEntity;
import ru.uniteam.webplatform.data.repositories.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@Transactional
public class UserRepositoryIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18.3");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void addOneUserExpectSuccess() {
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);

        assertEquals(1, userRepository.findAll().size());

        Optional<UserEntity> userDb = userRepository.findById(user.getId());
        assertTrue(userDb.isPresent());
        assertEquals(user, userDb.get());
    }

    @Test
    void findUserByEmailExpectSuccess() {
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);

        assertEquals(1, userRepository.findAll().size());

        Optional<UserEntity> userDb = userRepository.findUserEntityByEmail("test@gmail.com");
        assertTrue(userDb.isPresent());
        assertEquals(user, userDb.get());
    }

    @Test
    void findUserByEmailExpectFailure() {
        UserEntity user = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(user);

        assertEquals(1, userRepository.findAll().size());
        Optional<UserEntity> userDb = userRepository.findUserEntityByEmail("incorrect@gmail.com");
        assertTrue(userDb.isEmpty());
    }

    @Test
    void findUserByUniversityExpectOnePerson() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());

        List<UserEntity> userDb = userRepository.findByUniversity(University.HSE);
        assertEquals(1, userDb.size());
        assertEquals(userHSE, userDb.getFirst());
    }

    @Test
    void findUserByUniversityExpectOnePersonGivenTwoPeople() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity userMEPHI = new UserEntity("Test", "Test", "testM@gmail.com", University.MEPHI, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);
        userRepository.save(userMEPHI);

        assertEquals(2, userRepository.findAll().size());

        List<UserEntity> userDb = userRepository.findByUniversity(University.HSE);
        assertEquals(1, userDb.size());
        assertEquals(userHSE, userDb.getFirst());
    }

    @Test
    void findUserByCourseExpectOne() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());
        List<UserEntity> userInDb = userRepository.findByCourse(1);
        assertEquals(1, userInDb.size());
        assertEquals(userHSE, userInDb.getFirst());
    }


    @Test
    void findUserByCourseExpectZero() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());
        List<UserEntity> userInDb = userRepository.findByCourse(2);
        assertEquals(0, userInDb.size());
    }

    @Test
    void findUserByCourseAndUniversityExpectOne() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());
        List<UserEntity> userInDb = userRepository.findByUniversityAndCourse(University.HSE, 1);
        assertEquals(1, userInDb.size());
        assertEquals(userHSE, userInDb.getFirst());
    }

    @Test
    void findUserByCourseAndUniversityExpectZeroIncorrectUn() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());
        List<UserEntity> userInDb = userRepository.findByUniversityAndCourse(University.MEPHI, 1);
        assertEquals(0, userInDb.size());
    }

    @Test
    void findUserByCourseAndUniversityExpectZeroIncorrectCo() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());
        List<UserEntity> userInDb = userRepository.findByUniversityAndCourse(University.MEPHI, 2);
        assertEquals(0, userInDb.size());
    }

    @Test
    void updateTokens() {
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        userRepository.save(userHSE);

        assertEquals(1, userRepository.findAll().size());

        userRepository.updateUserEntityRefreshTokenByEmail("r",
                LocalDateTime.of(2025, 2, 2, 2, 2),
                "test@gmail.com");

        entityManager.flush();
        entityManager.clear();


        Optional<UserEntity> dbUser = userRepository.findById(userHSE.getId());
        assertTrue(dbUser.isPresent());
        assertEquals("r", dbUser.get().getRefreshToken());
        assertEquals(LocalDateTime.of(2025, 2, 2, 2, 2),
                dbUser.get().getRefreshTokenExpire());
    }

    @Test
    void checkUserSkillsSet(){
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        assertThrows(UnsupportedOperationException.class, () -> userHSE.getSkills().add(Skill.LINODE));
    }

    @Test
    void checkTwoEqualEmails(){
        UserEntity userHSE = new UserEntity("Test", "Test", "test@gmail.com", University.HSE, Set.of(Skill.ANDROID), 1, "a");
        UserEntity userMai = new UserEntity("Test", "Test", "test@gmail.com", University.MAI, Set.of(Skill.ANDROID), 1, "a");

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAll(List.of(userHSE, userMai)));
    }
}
