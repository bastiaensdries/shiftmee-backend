package fact.it.userservice.config;

import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import fact.it.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final String organizerEmail;

    // Zelf uitgeschreven: @RequiredArgsConstructor neemt @Value niet over.
    public DataLoader(
            UserRepository userRepository, @Value("${organizer.email}") String organizerEmail) {
        this.userRepository = userRepository;
        this.organizerEmail = organizerEmail;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(organizerEmail)) {
            return;
        }
        userRepository.save(
                User.builder()
                        .email(organizerEmail)
                        .name("Organisator")
                        .role(Role.ORGANIZER)
                        .build());
    }
}
