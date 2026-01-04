package mate.academy.pavlocarsharingservice.controller;


import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.UpdateUserProfileRequestDto;
import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.mapper.UserMapper;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import mate.academy.pavlocarsharingservice.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "Users", description = "Endpoints with user info")
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public UserDto getInfo(Authentication authentication) {
        String email = authentication.getName();
        return userService.getByEmail(email);
    }

    @PatchMapping("/me")
    public UserDto updateInfo(Authentication authentication, @RequestBody UpdateUserProfileRequestDto updateUserProfileRequestDto) {
        String email = authentication.getName();
        return userService.updateUser(email, updateUserProfileRequestDto);
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('MANAGER')")
    public UserDto updateUserRole(
            @PathVariable Long id,
            @RequestBody UpdateUserRoleRequestDto updateUserRoleRequestDto
    ) {
        return userService.updateRole(id, updateUserRoleRequestDto);
    }

}
