package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import mate.academy.pavlocarsharingservice.dto.UpdateUserProfileRequestDto;
import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.model.Role;
import mate.academy.pavlocarsharingservice.model.RoleName;
import mate.academy.pavlocarsharingservice.model.User;
import mate.academy.pavlocarsharingservice.repository.RoleRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(scripts = "classpath:sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "classpath:sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@Sql(scripts = "classpath:sql/insert-roles.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class UserControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Given authenticated user, when GET /users/me, then return 200 and correct email")
    @WithMockUser(username = "customer1@mail.com", roles = {"CUSTOMER"})
    void getMe_whenAuthenticated_thenOk() throws Exception {
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER).orElseThrow();

        User user = new User();
        user.setEmail("customer1@mail.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setFirstName("Pavlo");
        user.setLastName("Test");
        user.setDeleted(false);
        user.setRoles(Set.of(customerRole));
        userRepository.save(user);

        String response = mockMvc.perform(get("/users/me"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var json = objectMapper.readTree(response);
        assertEquals("customer1@mail.com", json.get("email").asText());
    }

    @Test
    @DisplayName("Given authenticated user, when PATCH /users/me, then profile is updated")
    @WithMockUser(username = "user1@mail.com", roles = {"CUSTOMER"})
    void updateMe_whenAuthenticated_thenOk() throws Exception {
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER).orElseThrow();

        User user = new User();
        user.setEmail("user1@mail.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setFirstName("Old");
        user.setLastName("Name");
        user.setDeleted(false);
        user.setRoles(Set.of(customerRole));
        userRepository.save(user);

        UpdateUserProfileRequestDto req = new UpdateUserProfileRequestDto();
        req.setFirstName("NewName");
        req.setLastName("NewLast");

        mockMvc.perform(patch("/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        User updated = userRepository.findByEmail("user1@mail.com").orElseThrow();
        assertEquals("NewName", updated.getFirstName());
        assertEquals("NewLast", updated.getLastName());
    }

    @Test
    @DisplayName("Given MANAGER role, when PUT /users/{id}/role, then role is updated")
    @WithMockUser(username = "manager1@mail.com", roles = {"MANAGER"})
    void updateRole_whenManager_thenOk() throws Exception {
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER).orElseThrow();
        Role managerRole = roleRepository.findByName(RoleName.MANAGER).orElseThrow();

        User user = new User();
        user.setEmail("target1@mail.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setFirstName("Target");
        user.setLastName("User");
        user.setDeleted(false);
        user.setRoles(Set.of(customerRole));
        user = userRepository.save(user);

        UpdateUserRoleRequestDto req = new UpdateUserRoleRequestDto();
        req.setRole(RoleName.MANAGER);

        mockMvc.perform(put("/users/" + user.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        User updated = userRepository.findById(user.getId()).orElseThrow();
        Role updatedRole = updated.getRoles().iterator().next();
        assertEquals(managerRole.getName(), updatedRole.getName());
    }

    @Test
    @DisplayName("Given CUSTOMER role, when PUT /users/{id}/role, then forbidden")
    @WithMockUser(username = "customer2@mail.com", roles = {"CUSTOMER"})
    void updateRole_whenCustomer_thenForbidden() throws Exception {
        UpdateUserRoleRequestDto req = new UpdateUserRoleRequestDto();
        req.setRole(RoleName.MANAGER);

        mockMvc.perform(put("/users/1/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }
}
