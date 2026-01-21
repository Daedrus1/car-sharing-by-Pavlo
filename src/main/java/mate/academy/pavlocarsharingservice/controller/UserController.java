package mate.academy.pavlocarsharingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.UpdateUserProfileRequestDto;
import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.dto.UserDto;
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

    @Operation(summary = "Get current user info (CUSTOMER/MANAGER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User info returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public UserDto getInfo(Authentication authentication) {
        String email = authentication.getName();
        return userService.getByEmail(email);
    }

    @Operation(summary = "Update current user profile (CUSTOMER/MANAGER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User info updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    @PatchMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public UserDto updateInfo(Authentication authentication,
                              @RequestBody UpdateUserProfileRequestDto updateUserProfileRequestDto) {
        String email = authentication.getName();
        return userService.updateUser(email, updateUserProfileRequestDto);
    }

    @Operation(summary = "Update user role by user id (MANAGER)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User role updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "User or role not found")
    })
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('MANAGER')")
    public UserDto updateUserRole(@PathVariable Long id,
                                  @RequestBody UpdateUserRoleRequestDto updateUserRoleRequestDto) {
        return userService.updateRole(id, updateUserRoleRequestDto);
    }
}
