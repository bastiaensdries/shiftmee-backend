package fact.it.registrationservice.service;

import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.StatusRequest;
import java.util.List;

public interface RegistrationService {

    List<RegistrationResponse> getRegistrations(String userEmail);

    RegistrationResponse createRegistration(String userEmail, RegistrationRequest request);

    RegistrationResponse updateStatus(String userEmail, Long id, StatusRequest request);
}
