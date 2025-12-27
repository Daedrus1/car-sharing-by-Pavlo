package mate.academy.pavlocarsharingservice.service;

import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.dto.UserRequestDto;
import mate.academy.pavlocarsharingservice.exception.RegistrationException;
import mate.academy.pavlocarsharingservice.mapper.UserMapper;
import mate.academy.pavlocarsharingservice.model.User;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    @Override
    public UserDto register(UserRequestDto dto) {
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RegistrationException("Email already in use");
        }
        if (!dto.getPassword().equals(dto.getRepeatPassword())) {
            throw new RegistrationException("Passwords do not match");
        }

        User user = userMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        User savedUser = userRepository.save(user);
        return userMapper.toUserDto(savedUser);
    }
}
