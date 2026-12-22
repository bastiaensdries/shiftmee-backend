package fact.it.registrationservice.controller;

import fact.it.registrationservice.dto.RegistrationRequest;
import fact.it.registrationservice.dto.RegistrationResponse;
import fact.it.registrationservice.dto.StatusRequest;
import fact.it.registrationservice.service.RegistrationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private static final String USER_EMAIL_HEADER = "X-User-Email";

    private final RegistrationService registrationService;

    @GetMapping
    public List<RegistrationResponse> getRegistrations(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail) {
        return registrationService.getRegistrations(userEmail);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse createRegistration(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail,
            @Valid @RequestBody RegistrationRequest request) {
        return registrationService.createRegistration(userEmail, request);
    }

    @PutMapping("/{id}")
    public RegistrationResponse updateStatus(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail,
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusRequest request) {
        return registrationService.updateStatus(userEmail, id, request);
    }
}
