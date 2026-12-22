package fact.it.eventservice.model;

import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    @Id private String id;

    private String name;

    private String description;

    private Location location;

    private LocalDate startDate;

    private LocalDate endDate;

    private String contactEmail;

    private String imageUrl;

    private List<Shift> shifts;
}
