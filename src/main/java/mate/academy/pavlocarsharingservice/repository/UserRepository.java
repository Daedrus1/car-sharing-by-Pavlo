package mate.academy.pavlocarsharingservice.repository;

import java.util.Optional;
import mate.academy.pavlocarsharingservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
     Optional<User> findByEmail(String email);
}
