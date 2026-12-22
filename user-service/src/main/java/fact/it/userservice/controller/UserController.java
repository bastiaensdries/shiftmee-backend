package fact.it.userservice.controller;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final String USER_EMAIL_HEADER = "X-User-Email";

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse getMe(@RequestHeader(USER_EMAIL_HEADER) String userEmail) {
        return userService.getMe(userEmail);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail,
            @Valid @RequestBody UserRequest request) {
        return userService.createUser(userEmail, request);
    }

    @PutMapping("/me")
    public UserResponse updateMe(
            @RequestHeader(USER_EMAIL_HEADER) String userEmail,
            @Valid @RequestBody UserRequest request) {
        return userService.updateMe(userEmail, request);
    }

    @GetMapping
    public List<UserResponse> getUsers(@RequestParam("email") List<String> emails) {
        return userService.getUsers(emails);
    }
}
