package fact.it.eventservice.service;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public interface ImageService {

    ImageResponse saveImage(MultipartFile file) throws IOException;

    ImageFile getImage(String id);
}
