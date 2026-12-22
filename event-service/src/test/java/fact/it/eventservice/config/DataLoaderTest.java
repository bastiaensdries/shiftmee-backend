package fact.it.eventservice.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.eventservice.model.Event;
import fact.it.eventservice.model.Image;
import fact.it.eventservice.model.Location;
import fact.it.eventservice.model.Shift;
import fact.it.eventservice.repository.EventRepository;
import fact.it.eventservice.repository.ImageRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    @Mock private EventRepository eventRepository;
    @Mock private ImageRepository imageRepository;

    @Captor private ArgumentCaptor<Iterable<Event>> captor;
    @Captor private ArgumentCaptor<Image> imageCaptor;

    private DataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader = new DataLoader(eventRepository, imageRepository);
    }

    @Test
    void run_noEventsExist_savesBothProjectsWithTheirShifts() throws IOException {
        // Arrange
        when(eventRepository.count()).thenReturn(0L);

        // Act
        dataLoader.run();

        // Assert
        verify(eventRepository).saveAll(captor.capture());
        List<Event> events = new ArrayList<>();
        captor.getValue().forEach(events::add);
        assertThat(events).hasSize(2);

        Event first = events.get(0);
        assertThat(first.getId()).isNull();
        assertThat(first.getName()).isEqualTo("Zomerfestival");
        assertThat(first.getDescription()).isEqualTo("Muziekfestival in het park");
        assertThat(first.getStartDate()).isEqualTo(LocalDate.of(2027, 7, 10));
        assertThat(first.getEndDate()).isEqualTo(LocalDate.of(2027, 7, 11));
        assertThat(first.getContactEmail()).isEqualTo("organisator@example.com");

        Location firstLocation = first.getLocation();
        assertThat(firstLocation.getName()).isEqualTo("Stadspark");
        assertThat(firstLocation.getStreet()).isEqualTo("Parklaan 1");
        assertThat(firstLocation.getPostalCode()).isEqualTo("2300");
        assertThat(firstLocation.getCity()).isEqualTo("Turnhout");

        assertThat(first.getShifts()).hasSize(2);
        Shift bar = first.getShifts().get(0);
        assertThat(bar.getId()).isNotBlank();
        assertThat(bar.getName()).isEqualTo("Bar");
        assertThat(bar.getDescription()).isEqualTo("Drank uitschenken en glazen ophalen");
        assertThat(bar.getStartTime()).isEqualTo(LocalDateTime.of(2027, 7, 10, 18, 0));
        assertThat(bar.getEndTime()).isEqualTo(LocalDateTime.of(2027, 7, 10, 22, 0));
        assertThat(bar.getHelpersNeeded()).isEqualTo(5);
        assertThat(bar.getMeetingPoint()).isEqualTo("Infostand");
        assertThat(bar.getImageUrl()).isNull();

        Shift afbraak = first.getShifts().get(1);
        assertThat(afbraak.getId()).isNotBlank();
        assertThat(afbraak.getName()).isEqualTo("Afbraak");
        assertThat(afbraak.getDescription()).isEqualTo("Tenten en tafels opruimen");
        assertThat(afbraak.getStartTime()).isEqualTo(LocalDateTime.of(2027, 7, 11, 22, 0));
        assertThat(afbraak.getEndTime()).isEqualTo(LocalDateTime.of(2027, 7, 12, 2, 0));
        assertThat(afbraak.getHelpersNeeded()).isEqualTo(8);
        assertThat(afbraak.getMeetingPoint()).isEqualTo("Hoofdpodium");
        assertThat(afbraak.getImageUrl()).isNull();

        Event second = events.get(1);
        assertThat(second.getId()).isNull();
        assertThat(second.getName()).isEqualTo("Buurtloop");
        assertThat(second.getDescription()).isEqualTo("Loopwedstrijd voor jong en oud");
        assertThat(second.getStartDate()).isEqualTo(LocalDate.of(2027, 5, 22));
        assertThat(second.getEndDate()).isEqualTo(LocalDate.of(2027, 5, 22));
        assertThat(second.getContactEmail()).isEqualTo("organisator@example.com");

        Location secondLocation = second.getLocation();
        assertThat(secondLocation.getName()).isEqualTo("Sporthal");
        assertThat(secondLocation.getStreet()).isNull();
        assertThat(secondLocation.getPostalCode()).isEqualTo("2300");
        assertThat(secondLocation.getCity()).isEqualTo("Turnhout");

        assertThat(second.getShifts()).hasSize(2);
        Shift inschrijvingen = second.getShifts().get(0);
        assertThat(inschrijvingen.getId()).isNotBlank();
        assertThat(inschrijvingen.getName()).isEqualTo("Inschrijvingen");
        assertThat(inschrijvingen.getDescription()).isNull();
        assertThat(inschrijvingen.getStartTime()).isEqualTo(LocalDateTime.of(2027, 5, 22, 8, 0));
        assertThat(inschrijvingen.getEndTime()).isEqualTo(LocalDateTime.of(2027, 5, 22, 10, 0));
        assertThat(inschrijvingen.getHelpersNeeded()).isEqualTo(1);
        assertThat(inschrijvingen.getMeetingPoint()).isNull();
        assertThat(inschrijvingen.getImageUrl()).isNull();

        Shift bevoorrading = second.getShifts().get(1);
        assertThat(bevoorrading.getId()).isNotBlank();
        assertThat(bevoorrading.getName()).isEqualTo("Bevoorrading");
        assertThat(bevoorrading.getDescription()).isEqualTo("Water uitdelen aan de lopers");
        assertThat(bevoorrading.getStartTime()).isEqualTo(LocalDateTime.of(2027, 5, 22, 9, 30));
        assertThat(bevoorrading.getEndTime()).isEqualTo(LocalDateTime.of(2027, 5, 22, 12, 30));
        assertThat(bevoorrading.getHelpersNeeded()).isEqualTo(3);
        assertThat(bevoorrading.getMeetingPoint()).isNull();
        assertThat(bevoorrading.getImageUrl()).isNull();

        List<String> shiftIds =
                List.of(bar.getId(), afbraak.getId(), inschrijvingen.getId(), bevoorrading.getId());
        assertThat(shiftIds).doesNotContainNull().doesNotHaveDuplicates();
    }

    @Test
    void run_noEventsExist_savesPhotoOfEachProject() throws IOException {
        // Arrange
        when(eventRepository.count()).thenReturn(0L);

        // Act
        dataLoader.run();

        // Assert
        verify(eventRepository).saveAll(captor.capture());
        List<Event> events = new ArrayList<>();
        captor.getValue().forEach(events::add);
        verify(imageRepository, times(2)).save(imageCaptor.capture());
        List<Image> images = imageCaptor.getAllValues();
        assertThat(images).extracting(Image::getId).doesNotContainNull().doesNotHaveDuplicates();

        Image festivalPhoto = images.get(0);
        assertThat(festivalPhoto.getContentType()).isEqualTo("image/jpeg");
        assertThat(festivalPhoto.getData()).isEqualTo(photo("zomerfestival.jpg"));
        assertThat(events.get(0).getImageUrl()).isEqualTo("/images/" + festivalPhoto.getId());

        Image runPhoto = images.get(1);
        assertThat(runPhoto.getContentType()).isEqualTo("image/png");
        assertThat(runPhoto.getData()).isEqualTo(photo("buurtloop.png"));
        assertThat(events.get(1).getImageUrl()).isEqualTo("/images/" + runPhoto.getId());
    }

    @Test
    void run_eventsAlreadyExist_savesNothing() throws IOException {
        // Arrange
        when(eventRepository.count()).thenReturn(2L);

        // Act
        dataLoader.run();

        // Assert
        verify(eventRepository, never()).saveAll(any());
        verify(imageRepository, never()).save(any());
    }

    private byte[] photo(String fileName) throws IOException {
        return new ClassPathResource("images/" + fileName).getContentAsByteArray();
    }
}
