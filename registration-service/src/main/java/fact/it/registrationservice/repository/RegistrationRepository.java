package fact.it.registrationservice.repository;

import fact.it.registrationservice.model.Registration;
import fact.it.registrationservice.model.RegistrationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByVolunteerEmail(String volunteerEmail);

    boolean existsByShiftIdAndVolunteerEmail(String shiftId, String volunteerEmail);

    long countByShiftIdAndStatus(String shiftId, RegistrationStatus status);
}
