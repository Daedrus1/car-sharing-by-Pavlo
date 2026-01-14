package mate.academy.pavlocarsharingservice.repository;

import static org.junit.jupiter.api.Assertions.*;

import mate.academy.pavlocarsharingservice.model.Role;
import mate.academy.pavlocarsharingservice.model.RoleName;
import mate.academy.pavlocarsharingservice.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@DataJpaTest(properties = {
        "spring.liquibase.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Given user with roles, when findByEmailWithRoles called, then returns user and roles are eagerly loaded")
    void findByEmailWithRoles_returnsUserWithLoadedRoles() {
        Role role = new Role();
        role.setName(RoleName.CUSTOMER);
        role = roleRepository.save(role);

        User user = new User();
        user.setEmail("test@example.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setPassword("pass");
        user = userRepository.save(user);

        entityManager.flush();

        entityManager.getEntityManager()
                .createNativeQuery("insert into users_roles (user_id, role_id) values (?, ?)")
                .setParameter(1, user.getId())
                .setParameter(2, role.getId())
                .executeUpdate();

        entityManager.clear();

        User found = userRepository.findByEmailWithRoles("test@example.com")
                .orElseThrow(() -> new AssertionError("User not found"));

        assertEquals("test@example.com", found.getEmail());
        assertNotNull(found.getRoles());
        assertTrue(org.hibernate.Hibernate.isInitialized(found.getRoles()));
        assertEquals(1, found.getRoles().size());
        assertTrue(found.getRoles().stream().anyMatch(r -> r.getName() == RoleName.CUSTOMER));
    }

}
