package fact.it.eventservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.mapper.ImageMapper;
import fact.it.eventservice.model.Image;
import fact.it.eventservice.repository.ImageRepository;
import java.io.IOException;
import java.util.Optional;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ImageServiceImplTest {

    private static final byte[] DATA = {1, 2, 3};

    @Mock private ImageRepository imageRepository;

    @Captor private ArgumentCaptor<Image> captor;

    private ImageServiceImpl imageService;

    @BeforeEach
    void setUp() {
        imageService = new ImageServiceImpl(imageRepository, new ImageMapper());
    }

    @ParameterizedTest
    @ValueSource(strings = {"image/jpeg", "image/png"})
    void saveImage_allowedType_savesImageAndReturnsItsPath(String contentType) throws IOException {
        // Arrange
        when(imageRepository.save(any())).then(returnsFirstArg());

        // Act
        ImageResponse response = imageService.saveImage(file(contentType));

        // Assert
        verify(imageRepository).save(captor.capture());
        Image saved = captor.getValue();
        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getContentType()).isEqualTo(contentType);
        assertThat(saved.getData()).isEqualTo(DATA);
        assertThat(response.getImageUrl()).isEqualTo("/images/" + saved.getId());
    }

    @Test
    void saveImage_twoImages_givesEachImageItsOwnId() throws IOException {
        // Arrange
        when(imageRepository.save(any())).then(returnsFirstArg());

        // Act
        imageService.saveImage(file("image/jpeg"));
        imageService.saveImage(file("image/jpeg"));

        // Assert
        verify(imageRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(Image::getId).doesNotHaveDuplicates();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"image/gif", "application/pdf"})
    void saveImage_otherType_throwsBadRequest(String contentType) {
        // Arrange
        MultipartFile file = file(contentType);

        // Act & Assert
        assertFails(
                () -> imageService.saveImage(file),
                HttpStatus.BAD_REQUEST,
                "Only JPEG and PNG images are allowed");
        verify(imageRepository, never()).save(any());
    }

    @Test
    void getImage_imageExists_returnsContentTypeAndData() {
        // Arrange
        Image image = Image.builder().id("1").contentType("image/png").data(DATA).build();
        when(imageRepository.findById("1")).thenReturn(Optional.of(image));

        // Act
        ImageFile file = imageService.getImage("1");

        // Assert
        assertThat(file.getContentType()).isEqualTo("image/png");
        assertThat(file.getData()).isEqualTo(DATA);
    }

    @Test
    void getImage_imageDoesNotExist_throwsNotFound() {
        // Arrange
        when(imageRepository.findById("1")).thenReturn(Optional.empty());

        // Act & Assert
        assertFails(() -> imageService.getImage("1"), HttpStatus.NOT_FOUND, "Image not found");
    }

    private void assertFails(ThrowingCallable call, HttpStatus status, String reason) {
        assertThatThrownBy(call)
                .asInstanceOf(InstanceOfAssertFactories.type(ResponseStatusException.class))
                .satisfies(
                        exception -> {
                            assertThat(exception.getStatusCode()).isEqualTo(status);
                            assertThat(exception.getReason()).isEqualTo(reason);
                        });
    }

    private MultipartFile file(String contentType) {
        return new MockMultipartFile("file", "foto", contentType, DATA);
    }
}
