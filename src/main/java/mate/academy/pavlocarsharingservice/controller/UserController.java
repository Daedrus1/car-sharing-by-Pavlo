package mate.academy.pavlocarsharingservice.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.mapper.UserMapper;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import mate.academy.pavlocarsharingservice.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(name = "Users", description = "Endpoints with user info")
public class UserController {
    private final UserService userService;
    private final Authentication authentication;

    @GetMapping("/me")
    public UserDto getInfo(Authentication authentication) {
        String email = authentication.getName();
        return userService.getByEmail(email);
    }

}
