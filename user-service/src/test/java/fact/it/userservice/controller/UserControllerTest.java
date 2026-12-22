package fact.it.userservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.model.Role;
import fact.it.userservice.service.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(UserController.class)
class UserControllerTest {

    private static final String HEADER = "X-User-Email";
    private static final String EMAIL = "vrijwilliger@example.com";
    private static final String VALID_BODY =
            """
            { "name": "Test Vrijwilliger", "phone": "0470 00 00 00", "imageUrl": null }
            """;
    private static final String PROFILE_JSON =
            """
            {
              "id": 1,
              "email": "vrijwilliger@example.com",
              "name": "Test Vrijwilliger",
              "phone": "0470 00 00 00",
              "imageUrl": null,
              "role": "VOLUNTEER"
            }
            """;

    private final MockMvc mockMvc;

    @MockitoBean private UserService userService;

    UserControllerTest(@Autowired MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void getMe_userExists_returnsOkWithProfile() throws Exception {
        // Arrange
        when(userService.getMe(EMAIL)).thenReturn(profile());

        // Act and assert
        mockMvc.perform(get("/api/users/me").header(HEADER, EMAIL))
                .andExpect(status().isOk())
                .andExpect(exactJson(PROFILE_JSON));
    }

    @Test
    void getMe_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
    }

    @Test
    void getMe_userDoesNotExist_returnsNotFound() throws Exception {
        // Arrange
        when(userService.getMe(EMAIL))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Act and assert
        mockMvc.perform(get("/api/users/me").header(HEADER, EMAIL))
                .andExpect(status().isNotFound())
                .andExpect(errorMessage("User not found"));
    }

    @Test
    void createUser_validRequest_returnsCreatedWithProfile() throws Exception {
        // Arrange
        when(userService.createUser(EMAIL, validRequest())).thenReturn(profile());

        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(exactJson(PROFILE_JSON));
    }

    @Test
    void createUser_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(userService);
    }

    @Test
    void createUser_nameMissing_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"phone\": \"0470 00 00 00\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Name is required"));
        verifyNoInteractions(userService);
    }

    @Test
    void createUser_nameTooLong_returnsBadRequest() throws Exception {
        // Arrange
        String body = "{ \"name\": \"" + "a".repeat(101) + "\" }";

        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Name can be at most 100 characters"));
        verifyNoInteractions(userService);
    }

    @Test
    void createUser_bodyIsNotJson_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ name"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Invalid request body"));
    }

    @Test
    void createUser_userAlreadyExists_returnsConflict() throws Exception {
        // Arrange
        when(userService.createUser(any(), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "User already exists"));

        // Act and assert
        mockMvc.perform(
                        post("/api/users")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(errorMessage("User already exists"));
    }

    @Test
    void updateMe_validRequest_returnsOkWithProfile() throws Exception {
        // Arrange
        when(userService.updateMe(EMAIL, validRequest())).thenReturn(profile());

        // Act and assert
        mockMvc.perform(
                        put("/api/users/me")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(exactJson(PROFILE_JSON));
    }

    @Test
    void updateMe_headerMissing_returnsUnauthorized() throws Exception {
        // Act and assert
        mockMvc.perform(
                        put("/api/users/me")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(errorMessage("Not logged in"));
        verifyNoInteractions(userService);
    }

    @Test
    void updateMe_nameBlank_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(
                        put("/api/users/me")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ \"name\": \" \" }"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Name is required"));
        verifyNoInteractions(userService);
    }

    @Test
    void updateMe_userDoesNotExist_returnsNotFound() throws Exception {
        // Arrange
        when(userService.updateMe(any(), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Act and assert
        mockMvc.perform(
                        put("/api/users/me")
                                .header(HEADER, EMAIL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(errorMessage("User not found"));
    }

    @Test
    void getUsers_severalEmailsWithoutHeader_returnsOkWithProfiles() throws Exception {
        // Arrange
        when(userService.getUsers(List.of(EMAIL, "onbekend@example.com")))
                .thenReturn(List.of(profile()));

        // Act and assert
        mockMvc.perform(get("/api/users").queryParam("email", EMAIL, "onbekend@example.com"))
                .andExpect(status().isOk())
                .andExpect(exactJson("[" + PROFILE_JSON + "]"));
    }

    @Test
    void getUsers_emailMissing_returnsBadRequest() throws Exception {
        // Act and assert
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isBadRequest())
                .andExpect(errorMessage("Missing parameter: email"));
    }

    // STRICT: er mogen ook geen extra velden in het antwoord staan.
    private static ResultMatcher exactJson(String json) {
        return content().json(json, JsonCompareMode.STRICT);
    }

    private static ResultMatcher errorMessage(String message) {
        return exactJson("{ \"message\": \"" + message + "\" }");
    }

    private static UserRequest validRequest() {
        return UserRequest.builder().name("Test Vrijwilliger").phone("0470 00 00 00").build();
    }

    private static UserResponse profile() {
        return UserResponse.builder()
                .id(1L)
                .email(EMAIL)
                .name("Test Vrijwilliger")
                .phone("0470 00 00 00")
                .role(Role.VOLUNTEER)
                .build();
    }
}
