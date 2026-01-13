package mate.academy.pavlocarsharingservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.dto.UserRequestDto;
import mate.academy.pavlocarsharingservice.exception.EntityNotFoundException;
import mate.academy.pavlocarsharingservice.exception.RegistrationException;
import mate.academy.pavlocarsharingservice.mapper.UserMapper;
import mate.academy.pavlocarsharingservice.model.Role;
import mate.academy.pavlocarsharingservice.model.RoleName;
import mate.academy.pavlocarsharingservice.model.User;
import mate.academy.pavlocarsharingservice.repository.RoleRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {


    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void register_validRequest_returnsUserDto() {

        UserRequestDto dto = new UserRequestDto();
        dto.setEmail("test@example.com");
        dto.setPassword("12345678");
        dto.setRepeatPassword("12345678");

        when(userRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());

        Role customerRole = new Role();
        customerRole.setId(1L);
        customerRole.setName(RoleName.CUSTOMER);
        when(roleRepository.findByName(RoleName.CUSTOMER)).thenReturn(Optional.of(customerRole));

        User userEntity = new User();
        userEntity.setEmail(dto.getEmail());
        when(userMapper.toEntity(dto)).thenReturn(userEntity);

        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPassword");

        User savedUser = new User();
        savedUser.setId(10L);
        savedUser.setEmail(dto.getEmail());
        savedUser.setPassword("encodedPassword");
        savedUser.setRoles(userEntity.getRoles());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto expectedDto = new UserDto();
        expectedDto.setId(10L);
        expectedDto.setEmail(dto.getEmail());
        when(userMapper.toUserDto(any(User.class))).thenReturn(expectedDto);

        UserDto actual = userService.register(dto);

        assertNotNull(actual);
        assertEquals(expectedDto.getId(), actual.getId());
        assertEquals(expectedDto.getEmail(), actual.getEmail());

        verify(userRepository).findByEmail(dto.getEmail());
        verify(roleRepository).findByName(RoleName.CUSTOMER);
        verify(passwordEncoder).encode("12345678");
        verify(userRepository).save(any(User.class));
        verify(userMapper).toUserDto(any(User.class));
    }

    @Test
    void register_whenEmailExists_throwRegistrationException() {
        UserRequestDto dto = new UserRequestDto();
        dto.setEmail("test@example.com");
        dto.setPassword("12345678");
        dto.setRepeatPassword("12345678");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(RegistrationException.class, () -> userService.register(dto));
    }

    @Test
    void getByEmail_whenNotFound_throwEntityNotFoundException() {
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> userService.getByEmail("missing@example.com"));
    }

    @Test
    void updateRole_whenRoleNotFound_throwEntityNotFoundException() {
        User user = new User();
        user.setId(10L);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleName.MANAGER)).thenReturn(Optional.empty());

        UpdateUserRoleRequestDto req = new UpdateUserRoleRequestDto();
        req.setRole(RoleName.MANAGER);

        assertThrows(EntityNotFoundException.class,
                () -> userService.updateRole(10L, req));
    }
}
