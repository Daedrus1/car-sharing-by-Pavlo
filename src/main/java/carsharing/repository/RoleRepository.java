package carsharing.repository;

import java.util.Optional;
import carsharing.model.Role;
import carsharing.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
