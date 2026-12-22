package fact.it.userservice.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.mapper.UserMapper;
import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import fact.it.userservice.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final String EMAIL = "vrijwilliger@example.com";

    @Mock private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, new UserMapper());
    }

    @Test
    void getMe_userExists_returnsProfile() {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(existingUser()));

        // Act
        UserResponse response = userService.getMe(EMAIL);

        // Assert
        assertThat(response)
                .isEqualTo(
                        UserResponse.builder()
                                .id(1L)
                                .email(EMAIL)
                                .name("Oude Naam")
                                .phone("0470 00 00 00")
                                .imageUrl("/images/old")
                                .role(Role.ORGANIZER)
                                .build());
    }

    @Test
    void getMe_userDoesNotExist_throwsNotFound() {
        // Arrange
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act and assert
        assertFailsWith(() -> userService.getMe(EMAIL), HttpStatus.NOT_FOUND, "User not found");
    }

    @Test
    void createUser_newUser_savesVolunteerWithEmailFromHeader() {
        // Arrange
        UserRequest request =
                UserRequest.builder()
                        .name("Nieuwe Naam")
                        .phone("0471 11 11 11")
                        .imageUrl("/images/new")
                        .build();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> withId(call.getArgument(0)));

        // Act
        UserResponse response = userService.createUser(EMAIL, request);

        // Assert
        User saved = captureSavedUser();
        assertThat(saved.getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getName()).isEqualTo("Nieuwe Naam");
        assertThat(saved.getPhone()).isEqualTo("0471 11 11 11");
        assertThat(saved.getImageUrl()).isEqualTo("/images/new");
        assertThat(saved.getRole()).isEqualTo(Role.VOLUNTEER);
        assertThat(response.getId()).isEqualTo(5L);
        assertThat(response.getEmail()).isEqualTo(EMAIL);
        assertThat(response.getRole()).isEqualTo(Role.VOLUNTEER);
    }

    @Test
    void createUser_userAlreadyExists_throwsConflictAndSavesNothing() {
        // Arrange
        UserRequest request = UserRequest.builder().name("Nieuwe Naam").build();
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        // Act and assert
        assertFailsWith(
                () -> userService.createUser(EMAIL, request),
                HttpStatus.CONFLICT,
                "User already exists");
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateMe_userExists_savesNewValuesAndKeepsIdEmailAndRole() {
        // Arrange
        UserRequest request = UserRequest.builder().name("Nieuwe Naam").build();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(existingUser()));
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        // Act
        UserResponse response = userService.updateMe(EMAIL, request);

        // Assert
        User saved = captureSavedUser();
        assertThat(saved.getId()).isEqualTo(1L);
        assertThat(saved.getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getName()).isEqualTo("Nieuwe Naam");
        assertThat(saved.getPhone()).isNull();
        assertThat(saved.getImageUrl()).isNull();
        assertThat(saved.getRole()).isEqualTo(Role.ORGANIZER);
        assertThat(response.getName()).isEqualTo("Nieuwe Naam");
    }

    @Test
    void updateMe_userDoesNotExist_throwsNotFoundAndSavesNothing() {
        // Arrange
        UserRequest request = UserRequest.builder().name("Nieuwe Naam").build();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act and assert
        assertFailsWith(
                () -> userService.updateMe(EMAIL, request), HttpStatus.NOT_FOUND, "User not found");
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUsers_oneEmailUnknown_returnsOnlyExistingProfiles() {
        // Arrange
        List<String> emails = List.of(EMAIL, "onbekend@example.com");
        when(userRepository.findByEmailIn(emails)).thenReturn(List.of(existingUser()));

        // Act
        List<UserResponse> responses = userService.getUsers(emails);

        // Assert
        assertThat(responses).extracting(UserResponse::getEmail).containsExactly(EMAIL);
    }

    private User captureSavedUser() {
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        return captor.getValue();
    }

    private static void assertFailsWith(ThrowingCallable call, HttpStatus status, String reason) {
        assertThatThrownBy(call)
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> {
                            assertThat(exception.getStatusCode()).isEqualTo(status);
                            assertThat(exception.getReason()).isEqualTo(reason);
                        });
    }

    private static User withId(User user) {
        user.setId(5L);
        return user;
    }

    private static User existingUser() {
        return User.builder()
                .id(1L)
                .email(EMAIL)
                .name("Oude Naam")
                .phone("0470 00 00 00")
                .imageUrl("/images/old")
                .role(Role.ORGANIZER)
                .build();
    }
}
