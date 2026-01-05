package mate.academy.pavlocarsharingservice.config;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.model.Role;
import mate.academy.pavlocarsharingservice.model.RoleName;
import mate.academy.pavlocarsharingservice.model.User;
import mate.academy.pavlocarsharingservice.repository.RoleRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@carsharing.com";
    private static final String ADMIN_RAW_PASSWORD = "admin123"; // можешь сменить

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        User admin = userRepository.findByEmail("admin@carsharing.com")
                .orElseThrow(() -> new IllegalStateException("Admin not found"));

        admin.setPassword(passwordEncoder.encode("admin123"));
        userRepository.save(admin);
    }


}
