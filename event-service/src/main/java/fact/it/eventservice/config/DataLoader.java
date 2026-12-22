package fact.it.eventservice.config;

import fact.it.eventservice.model.Event;
import fact.it.eventservice.model.Image;
import fact.it.eventservice.model.Location;
import fact.it.eventservice.model.Shift;
import fact.it.eventservice.repository.EventRepository;
import fact.it.eventservice.repository.ImageRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final ImageRepository imageRepository;

    @Override
    public void run(String... args) throws IOException {
        if (eventRepository.count() > 0) {
            return;
        }
        String festivalImageUrl = saveImage("zomerfestival.jpg", MediaType.IMAGE_JPEG_VALUE);
        String runImageUrl = saveImage("buurtloop.png", MediaType.IMAGE_PNG_VALUE);
        eventRepository.saveAll(List.of(zomerfestival(festivalImageUrl), buurtloop(runImageUrl)));
    }

    // Geeft het pad van de bewaarde foto terug. Een mapper mag hier niet: architectuurregel 4.
    private String saveImage(String fileName, String contentType) throws IOException {
        Image image =
                Image.builder()
                        .id(UUID.randomUUID().toString())
                        .contentType(contentType)
                        .data(new ClassPathResource("images/" + fileName).getContentAsByteArray())
                        .build();
        imageRepository.save(image);
        return "/images/" + image.getId();
    }

    private Event zomerfestival(String imageUrl) {
        return Event.builder()
                .name("Zomerfestival")
                .description("Muziekfestival in het park")
                .location(
                        Location.builder()
                                .name("Stadspark")
                                .street("Parklaan 1")
                                .postalCode("2300")
                                .city("Turnhout")
                                .build())
                .startDate(LocalDate.of(2027, 7, 10))
                .endDate(LocalDate.of(2027, 7, 11))
                .contactEmail("organisator@example.com")
                .imageUrl(imageUrl)
                .shifts(
                        List.of(
                                Shift.builder()
                                        .id(UUID.randomUUID().toString())
                                        .name("Bar")
                                        .description("Drank uitschenken en glazen ophalen")
                                        .startTime(LocalDateTime.of(2027, 7, 10, 18, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 10, 22, 0))
                                        .helpersNeeded(5)
                                        .meetingPoint("Infostand")
                                        .build(),
                                Shift.builder()
                                        .id(UUID.randomUUID().toString())
                                        .name("Afbraak")
                                        .description("Tenten en tafels opruimen")
                                        .startTime(LocalDateTime.of(2027, 7, 11, 22, 0))
                                        .endTime(LocalDateTime.of(2027, 7, 12, 2, 0))
                                        .helpersNeeded(8)
                                        .meetingPoint("Hoofdpodium")
                                        .build()))
                .build();
    }

    private Event buurtloop(String imageUrl) {
        return Event.builder()
                .name("Buurtloop")
                .description("Loopwedstrijd voor jong en oud")
                .location(
                        Location.builder()
                                .name("Sporthal")
                                .postalCode("2300")
                                .city("Turnhout")
                                .build())
                .startDate(LocalDate.of(2027, 5, 22))
                .endDate(LocalDate.of(2027, 5, 22))
                .contactEmail("organisator@example.com")
                .imageUrl(imageUrl)
                .shifts(
                        List.of(
                                Shift.builder()
                                        .id(UUID.randomUUID().toString())
                                        .name("Inschrijvingen")
                                        .startTime(LocalDateTime.of(2027, 5, 22, 8, 0))
                                        .endTime(LocalDateTime.of(2027, 5, 22, 10, 0))
                                        .helpersNeeded(1)
                                        .build(),
                                Shift.builder()
                                        .id(UUID.randomUUID().toString())
                                        .name("Bevoorrading")
                                        .description("Water uitdelen aan de lopers")
                                        .startTime(LocalDateTime.of(2027, 5, 22, 9, 30))
                                        .endTime(LocalDateTime.of(2027, 5, 22, 12, 30))
                                        .helpersNeeded(3)
                                        .build()))
                .build();
    }
}
