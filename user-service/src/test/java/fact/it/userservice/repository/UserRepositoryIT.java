package fact.it.userservice.repository;

import static org.assertj.core.api.Assertions.assertThat;

import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@DataJpaTest
@Testcontainers
class UserRepositoryIT {

    private static final String AN_EMAIL = "an@example.com";
    private static final String BO_EMAIL = "bo@example.com";
    private static final String UNKNOWN_EMAIL = "onbekend@example.com";

    @Container @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    private final UserRepository userRepository;

    UserRepositoryIT(@Autowired UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Elke test draait in een transactie die achteraf wordt teruggedraaid.
    @BeforeEach
    void saveUsers() {
        userRepository.saveAndFlush(user(AN_EMAIL, "An"));
        userRepository.saveAndFlush(user(BO_EMAIL, "Bo"));
    }

    @Test
    void findByEmail_userExists_returnsUser() {
        // Act
        Optional<User> found = userRepository.findByEmail(AN_EMAIL);

        // Assert
        assertThat(found).map(User::getName).contains("An");
    }

    @Test
    void findByEmail_userDoesNotExist_returnsEmpty() {
        // Act
        Optional<User> found = userRepository.findByEmail(UNKNOWN_EMAIL);

        // Assert
        assertThat(found).isEmpty();
    }

    @Test
    void findByEmailIn_someEmailsExist_returnsOnlyMatchingUsers() {
        // Act
        List<User> found = userRepository.findByEmailIn(List.of(BO_EMAIL, UNKNOWN_EMAIL));

        // Assert
        assertThat(found).extracting(User::getEmail).containsExactly(BO_EMAIL);
    }

    @Test
    void findByEmailIn_allEmailsExist_returnsAllUsers() {
        // Act
        List<User> found = userRepository.findByEmailIn(List.of(AN_EMAIL, BO_EMAIL));

        // Assert
        assertThat(found).extracting(User::getEmail).containsExactlyInAnyOrder(AN_EMAIL, BO_EMAIL);
    }

    @Test
    void findByEmailIn_noEmailsExist_returnsEmptyList() {
        // Act
        List<User> found = userRepository.findByEmailIn(List.of(UNKNOWN_EMAIL));

        // Assert
        assertThat(found).isEmpty();
    }

    @Test
    void existsByEmail_userExists_returnsTrue() {
        // Act and assert
        assertThat(userRepository.existsByEmail(AN_EMAIL)).isTrue();
    }

    @Test
    void existsByEmail_userDoesNotExist_returnsFalse() {
        // Act and assert
        assertThat(userRepository.existsByEmail(UNKNOWN_EMAIL)).isFalse();
    }

    private static User user(String email, String name) {
        return User.builder().email(email).name(name).role(Role.VOLUNTEER).build();
    }
}
