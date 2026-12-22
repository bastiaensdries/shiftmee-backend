package fact.it.eventservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.eventservice.dto.ImageFile;
import fact.it.eventservice.dto.ImageResponse;
import fact.it.eventservice.service.ImageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(ImageController.class)
class ImageControllerTest {

    private static final String HEADER = "X-User-Email";
    private static final String EMAIL = "vrijwilliger@example.com";
    private static final byte[] DATA = {1, 2, 3};
    private static final MockMultipartFile FILE =
            new MockMultipartFile("file", "foto.jpg", "image/jpeg", DATA);

    private final MockMvc mockMvc;

    @MockitoBean private ImageService imageService;

    ImageControllerTest(@Autowired MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void uploadImage_validFile_returnsCreatedWithImageUrl() throws Exception {
        // Arrange
        when(imageService.saveImage(FILE)).thenReturn(new ImageResponse("/images/image-id"));

        // Act and assert
        mockMvc.perform(multipart("/api/images").file(FILE).header(HEADER, EMAIL))
                .andExpect(status().isCreated())
                .andExpect(exactJson("{ \"imageUrl\": \"/images/image-id\" }"));
    }

    @Test
    void uploadImage_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(multipart("/api/images").file(FILE))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(imageService);
    }

    @Test
    void uploadImage_fileMissing_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(multipart("/api/images").header(HEADER, EMAIL))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("File is required"));
        verifyNoInteractions(imageService);
    }

    @Test
    void uploadImage_otherType_returnsBadRequest() throws Exception {
        // Arrange
        when(imageService.saveImage(any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST, "Only JPEG and PNG images are allowed"));

        // Act and assert
        mockMvc.perform(multipart("/api/images").file(FILE).header(HEADER, EMAIL))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Only JPEG and PNG images are allowed"));
    }

    // MockMvc bewaakt de echte grens niet, dus de nagemaakte service gooit de fout.
    @Test
    void uploadImage_fileTooLarge_returnsBadRequest() throws Exception {
        // Arrange
        when(imageService.saveImage(any()))
                .thenThrow(new MaxUploadSizeExceededException(5 * 1024 * 1024));

        // Act and assert
        mockMvc.perform(multipart("/api/images").file(FILE).header(HEADER, EMAIL))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Image can be at most 5 MB"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"image/jpeg", "image/png"})
    void getImage_withoutHeader_returnsOkWithImage(String contentType) throws Exception {
        // Arrange
        when(imageService.getImage("image-id")).thenReturn(new ImageFile(contentType, DATA));

        // Act and assert
        mockMvc.perform(get("/api/images/image-id"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(contentType))
                .andExpect(content().bytes(DATA));
    }

    @Test
    void getImage_imageDoesNotExist_returnsNotFound() throws Exception {
        // Arrange
        when(imageService.getImage("image-id"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));

        // Act and assert
        mockMvc.perform(get("/api/images/image-id"))
                .andExpect(status().isNotFound())
                .andExpect(errorMessage("Image not found"));
    }

    // STRICT: er mogen ook geen extra velden in het antwoord staan.
    private static ResultMatcher exactJson(String json) {
        return content().json(json, JsonCompareMode.STRICT);
    }

    private static ResultMatcher errorMessage(String message) {
        return exactJson("{ \"message\": \"" + message + "\" }");
    }
}
