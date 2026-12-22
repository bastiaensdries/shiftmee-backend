package fact.it.registrationservice.dto;

import fact.it.registrationservice.model.RegistrationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusRequest {
    @NotNull(message = "Status is required")
    private RegistrationStatus status;
}
