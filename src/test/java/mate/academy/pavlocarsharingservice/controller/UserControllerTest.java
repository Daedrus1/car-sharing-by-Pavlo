package mate.academy.pavlocarsharingservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.config.TestcontainersConfig;
import mate.academy.pavlocarsharingservice.dto.UpdateUserProfileRequestDto;
import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.model.RoleName;
import mate.academy.pavlocarsharingservice.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@RequiredArgsConstructor
@ActiveProfiles("test")
@SuppressWarnings("removal")
public class UserControllerTest extends TestcontainersConfig {

    private static final String BASE_URL = "/users";

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /users/me - should return current user info")
    void getInfo_validUser_returnsUserDto() throws Exception {

        String email = "test@test.com";
        UserDto userDto = new UserDto()
                .setId(1L)
                .setEmail(email)
                .setFirstName("Pavlo")
                .setLastName("Test");

        when(userService.getByEmail(email)).thenReturn(userDto);

        mockMvc.perform(get(BASE_URL + "/me")
                        .with(user(email).roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Pavlo"))
                .andExpect(jsonPath("$.lastName").value("Test"));

    }

    @Test
    void updateInfo_validRequest_returnsUpdatedUserDto() throws Exception {
        String email = "test@test.com";

        UpdateUserProfileRequestDto updateDto = new UpdateUserProfileRequestDto()
                .setFirstName("NewPavlo")
                .setLastName("NewTest");

        UserDto updatedUserDto = new UserDto()
                .setId(1L)
                .setEmail(email)
                .setFirstName("NewPavlo")
                .setLastName("NewTest");

        when(userService.updateUser(eq(email), any(UpdateUserProfileRequestDto.class)))
                .thenReturn(updatedUserDto);

        mockMvc.perform(patch(BASE_URL + "/me")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto))
                .with(user(email).roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("NewPavlo"))
                .andExpect(jsonPath("$.lastName").value("NewTest"));

        verify(userService).updateUser(eq(email), any(UpdateUserProfileRequestDto.class));
        verifyNoMoreInteractions(userService);

    }
    @Test
    @DisplayName("PUT /users/{id}/role - MANAGER can update user role")
    void updateUserRole_managerRole_returnsUpdatedUser() throws Exception {
        Long userId = 10L;

        UpdateUserRoleRequestDto requestDto = new UpdateUserRoleRequestDto();
        requestDto.setRole(RoleName.MANAGER);

        UserDto responseDto = new UserDto();
        responseDto.setId(userId);
        responseDto.setEmail("user@test.com");
        responseDto.setFirstName("Test");
        responseDto.setLastName("User");

        when(userService.updateRole(eq(userId), any(UpdateUserRoleRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(put(BASE_URL + "/" + userId + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(user("manager@test.com").roles("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value("user@test.com"));

        verify(userService).updateRole(eq(userId), any(UpdateUserRoleRequestDto.class));
        verifyNoMoreInteractions(userService);
    }
    @Test
    @DisplayName("PUT /users/{id}/role - CUSTOMER forbidden")
    void updateUserRole_customerRole_returnsForbidden() throws Exception {
        Long userId = 10L;

        UpdateUserRoleRequestDto requestDto = new UpdateUserRoleRequestDto();
        requestDto.setRole(RoleName.MANAGER);

        mockMvc.perform(put(BASE_URL + "/" + userId + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto))
                        .with(user("customer@test.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        verifyNoMoreInteractions(userService);
    }

}
