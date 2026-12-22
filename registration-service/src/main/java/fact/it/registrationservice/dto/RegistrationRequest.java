package fact.it.registrationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {
    @NotBlank(message = "Event id is required")
    private String eventId;

    @NotBlank(message = "Shift id is required")
    private String shiftId;

    @Size(max = 500, message = "Motivation can be at most 500 characters")
    private String motivation;
}
