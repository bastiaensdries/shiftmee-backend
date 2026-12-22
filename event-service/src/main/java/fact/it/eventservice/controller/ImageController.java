package fact.it.eventservice.controller;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.service.ImageService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private static final String USER_EMAIL_HEADER = "X-User-Email";

    private final ImageService imageService;

    // userEmail wordt niet gebruikt, maar zonder de header krijg je zo 401.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImageResponse uploadImage(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail,
            @RequestParam("file") MultipartFile file)
            throws IOException {
        return imageService.saveImage(file);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") String id) {
        ImageFile image = imageService.getImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());
    }
}
