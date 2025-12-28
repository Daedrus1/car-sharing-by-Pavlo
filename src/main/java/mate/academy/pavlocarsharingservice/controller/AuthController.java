package mate.academy.pavlocarsharingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.dto.UserRequestDto;
import mate.academy.pavlocarsharingservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Endpoints for user registration and login")
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)

    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account and returns basic user information."
    )
    public UserDto registerUser(@Valid @RequestBody UserRequestDto userRequestDto) {
        return userService.register(userRequestDto);
    }
}
