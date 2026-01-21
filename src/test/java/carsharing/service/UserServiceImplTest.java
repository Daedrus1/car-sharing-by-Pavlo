package carsharing.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import carsharing.dto.UpdateUserRoleRequestDto;
import carsharing.dto.UserDto;
import carsharing.dto.UserRequestDto;
import carsharing.exception.EntityNotFoundException;
import carsharing.exception.RegistrationException;
import carsharing.mapper.UserMapper;
import carsharing.model.Role;
import carsharing.model.RoleName;
import carsharing.model.User;
import carsharing.repository.RoleRepository;
import carsharing.repository.UserRepository;
import java.util.Set;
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

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);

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
        savedUser.setRoles(Set.of(customerRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto expectedDto = new UserDto();
        expectedDto.setId(10L);
        expectedDto.setEmail(dto.getEmail());
        when(userMapper.toUserDto(any(User.class))).thenReturn(expectedDto);

        UserDto actual = userService.register(dto);

        assertNotNull(actual);
        assertEquals(expectedDto.getId(), actual.getId());
        assertEquals(expectedDto.getEmail(), actual.getEmail());

        verify(userRepository).existsByEmail(dto.getEmail());
        verify(roleRepository).findByName(RoleName.CUSTOMER);
        verify(userMapper).toEntity(dto);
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

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThrows(RegistrationException.class, () -> userService.register(dto));

        verify(userRepository).existsByEmail(dto.getEmail());
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(roleRepository, userMapper, passwordEncoder);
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
