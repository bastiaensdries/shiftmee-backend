package fact.it.userservice.repository;

import fact.it.userservice.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByEmailIn(List<String> emails);

    boolean existsByEmail(String email);
}
