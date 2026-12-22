package fact.it.userservice.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import fact.it.userservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    private static final String ORGANIZER_EMAIL = "eerste@example.com";

    @Mock private UserRepository userRepository;

    private DataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader = new DataLoader(userRepository, ORGANIZER_EMAIL);
    }

    @Test
    void run_organizerDoesNotExist_savesOrganizer() {
        // Arrange
        when(userRepository.existsByEmail(ORGANIZER_EMAIL)).thenReturn(false);

        // Act
        dataLoader.run();

        // Assert
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getEmail()).isEqualTo(ORGANIZER_EMAIL);
        assertThat(saved.getName()).isEqualTo("Organisator");
        assertThat(saved.getRole()).isEqualTo(Role.ORGANIZER);
    }

    @Test
    void run_organizerAlreadyExists_savesNothing() {
        // Arrange
        when(userRepository.existsByEmail(ORGANIZER_EMAIL)).thenReturn(true);

        // Act
        dataLoader.run();

        // Assert
        verify(userRepository, never()).save(any());
    }
}
