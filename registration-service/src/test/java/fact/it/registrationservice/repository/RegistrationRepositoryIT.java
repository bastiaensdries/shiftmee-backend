package fact.it.registrationservice.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fact.it.registrationservice.model.Registration;
import fact.it.registrationservice.model.RegistrationStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

@DataJpaTest
@Testcontainers
class RegistrationRepositoryIT {

    private static final String AN_EMAIL = "an@example.com";
    private static final String BO_EMAIL = "bo@example.com";
    private static final String CAS_EMAIL = "cas@example.com";

    @Container @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    private final RegistrationRepository registrationRepository;

    RegistrationRepositoryIT(@Autowired RegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
    }

    // Elke test draait in een transactie die achteraf wordt teruggedraaid.
    @BeforeEach
    void saveRegistrations() {
        save("bar", AN_EMAIL, RegistrationStatus.APPROVED);
        save("afbraak", AN_EMAIL, RegistrationStatus.APPROVED);
        save("bar", BO_EMAIL, RegistrationStatus.PENDING);
    }

    @Test
    void findByVolunteerEmail_volunteerHasRegistrations_returnsOnlyOwnRegistrations() {
        // Act
        List<Registration> found = registrationRepository.findByVolunteerEmail(AN_EMAIL);

        // Assert
        assertThat(found)
                .extracting(Registration::getShiftId)
                .containsExactlyInAnyOrder("bar", "afbraak");
        assertThat(found).extracting(Registration::getVolunteerEmail).containsOnly(AN_EMAIL);
    }

    @Test
    void findByVolunteerEmail_volunteerHasNoRegistrations_returnsEmptyList() {
        // Act
        List<Registration> found = registrationRepository.findByVolunteerEmail(CAS_EMAIL);

        // Assert
        assertThat(found).isEmpty();
    }

    @Test
    void existsByShiftIdAndVolunteerEmail_registrationExists_returnsTrue() {
        // Act and assert
        assertThat(registrationRepository.existsByShiftIdAndVolunteerEmail("bar", BO_EMAIL))
                .isTrue();
    }

    @Test
    void existsByShiftIdAndVolunteerEmail_onlyOtherShiftOrVolunteer_returnsFalse() {
        // Act and assert
        assertThat(registrationRepository.existsByShiftIdAndVolunteerEmail("afbraak", BO_EMAIL))
                .isFalse();
    }

    @Test
    void countByShiftIdAndStatus_countsOnlyThatShiftAndStatus() {
        // Act and assert
        assertThat(
                        registrationRepository.countByShiftIdAndStatus(
                                "bar", RegistrationStatus.APPROVED))
                .isEqualTo(1);
        assertThat(
                        registrationRepository.countByShiftIdAndStatus(
                                "bar", RegistrationStatus.REJECTED))
                .isZero();
    }

    @Test
    void save_sameShiftAndVolunteer_isRefusedByDatabase() {
        // Act and assert
        assertThatThrownBy(() -> save("bar", AN_EMAIL, RegistrationStatus.PENDING))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void save(String shiftId, String volunteerEmail, RegistrationStatus status) {
        registrationRepository.saveAndFlush(
                Registration.builder()
                        .eventId("event-id")
                        .eventName("Zomerfestival")
                        .shiftId(shiftId)
                        .shiftName("Shift")
                        .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                        .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                        .volunteerEmail(volunteerEmail)
                        .status(status)
                        .createdAt(LocalDateTime.of(2027, 5, 2, 14, 30))
                        .build());
    }
}
