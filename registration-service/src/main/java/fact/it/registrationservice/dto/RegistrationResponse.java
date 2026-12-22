package fact.it.registrationservice.dto;

import fact.it.registrationservice.model.RegistrationStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationResponse {
    private Long id;

    private String eventId;

    private String eventName;

    private String shiftId;

    private String shiftName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private VolunteerResponse volunteer;

    private String motivation;

    private RegistrationStatus status;

    private LocalDateTime createdAt;
}
