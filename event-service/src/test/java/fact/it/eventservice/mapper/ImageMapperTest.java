package fact.it.eventservice.mapper;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.model.Image;
import org.junit.jupiter.api.Test;

class ImageMapperTest {

    private final ImageMapper imageMapper = new ImageMapper();

    @Test
    void toFile_mapsContentTypeAndData() {
        // Arrange
        Image image = image();

        // Act
        ImageFile file = imageMapper.toFile(image);

        // Assert
        assertEquals("image/png", file.getContentType());
        assertArrayEquals(new byte[] {1, 2, 3}, file.getData());
    }

    @Test
    void toResponse_mapsIdToPathOnGateway() {
        // Arrange
        Image image = image();

        // Act
        ImageResponse response = imageMapper.toResponse(image);

        // Assert
        assertEquals("/images/image-id", response.getImageUrl());
    }

    private Image image() {
        return Image.builder()
                .id("image-id")
                .contentType("image/png")
                .data(new byte[] {1, 2, 3})
                .build();
    }
}
