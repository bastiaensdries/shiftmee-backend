package fact.it.eventservice.mapper;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.model.Image;
import org.springframework.stereotype.Component;

@Component
public class ImageMapper {

    public ImageFile toFile(Image image) {
        return ImageFile.builder()
                .contentType(image.getContentType())
                .data(image.getData())
                .build();
    }

    public ImageResponse toResponse(Image image) {
        return ImageResponse.builder().imageUrl("/images/" + image.getId()).build();
    }
}
