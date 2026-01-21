package carsharing.service;

import jakarta.transaction.Transactional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import carsharing.dto.UpdateUserProfileRequestDto;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    @Override
    public UserDto register(UserRequestDto dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RegistrationException("User with email already exists: " + dto.getEmail());
        }

        if (!dto.getPassword().equals(dto.getRepeatPassword())) {
            throw new RegistrationException("Passwords do not match");
        }

        RoleName roleName = RoleName.CUSTOMER;
        Role customerRole = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RegistrationException("Role not found: " + roleName));

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(Set.of(customerRole));

        User savedUser = userRepository.save(user);
        return userMapper.toUserDto(savedUser);
    }


    @Override
    public UserDto getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));

        return userMapper.toUserDto(user);
    }

    @Override
    public UserDto updateUser(String email, UpdateUserProfileRequestDto updateUserProfileRequestDto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found with email: " + email));
        if (updateUserProfileRequestDto.getFirstName() != null) {
            user.setFirstName(updateUserProfileRequestDto.getFirstName());
        }
        if (updateUserProfileRequestDto.getLastName() != null) {
            user.setLastName(updateUserProfileRequestDto.getLastName());
        }
        userRepository.save(user);
        return userMapper.toUserDto(user);
    }

    @Override
    public UserDto updateRole(Long id, UpdateUserRoleRequestDto updateUserRoleRequestDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        Role role = roleRepository.findByName(updateUserRoleRequestDto.getRole())
                .orElseThrow(() -> new EntityNotFoundException("Role not found" + updateUserRoleRequestDto.getRole()));

        user.setRoles(Set.of(role));
        userRepository.save(user);

        return userMapper.toUserDto(user);
    }
}
