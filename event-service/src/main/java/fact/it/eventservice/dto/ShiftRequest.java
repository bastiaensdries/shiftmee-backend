package fact.it.eventservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftRequest {
    @NotBlank(message = "Shift name is required")
    @Size(max = 100, message = "Shift name can be at most 100 characters")
    private String name;

    @Size(max = 1000, message = "Shift description can be at most 1000 characters")
    private String description;

    @NotNull(message = "Shift start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "Shift end time is required")
    private LocalDateTime endTime;

    @Min(value = 1, message = "At least one helper is needed")
    private int helpersNeeded;

    private String meetingPoint;

    private String imageUrl;
}
