package fact.it.eventservice.service.impl;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.mapper.ImageMapper;
import fact.it.eventservice.model.Image;
import fact.it.eventservice.repository.ImageRepository;
import fact.it.eventservice.service.ImageService;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final ImageRepository imageRepository;
    private final ImageMapper imageMapper;

    @Override
    public ImageResponse saveImage(MultipartFile file) throws IOException {
        String contentType = file.getContentType();
        if (!MediaType.IMAGE_JPEG_VALUE.equals(contentType)
                && !MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only JPEG and PNG images are allowed");
        }
        Image image =
                Image.builder()
                        .id(UUID.randomUUID().toString())
                        .contentType(contentType)
                        .data(file.getBytes())
                        .build();
        return imageMapper.toResponse(imageRepository.save(image));
    }

    @Override
    public ImageFile getImage(String id) {
        return imageRepository
                .findById(id)
                .map(imageMapper::toFile)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
    }
}
