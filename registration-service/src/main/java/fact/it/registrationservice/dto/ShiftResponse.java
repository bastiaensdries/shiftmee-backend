package fact.it.registrationservice.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftResponse {
    private String id;

    private String name;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private int helpersNeeded;
}
