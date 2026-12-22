package fact.it.eventservice.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private String id;

    private String name;

    private String description;

    private LocationDto location;

    private LocalDate startDate;

    private LocalDate endDate;

    private String contactEmail;

    private String imageUrl;

    private List<ShiftResponse> shifts;
}
