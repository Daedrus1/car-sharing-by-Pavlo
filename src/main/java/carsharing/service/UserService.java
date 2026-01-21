package carsharing.service;

import carsharing.dto.UpdateUserProfileRequestDto;
import carsharing.dto.UpdateUserRoleRequestDto;
import carsharing.dto.UserDto;
import carsharing.dto.UserRequestDto;
import carsharing.exception.RegistrationException;

public interface UserService {
    UserDto register(UserRequestDto userRequestDto) throws RegistrationException;
    UserDto getByEmail(String email);
    UserDto updateUser(String email, UpdateUserProfileRequestDto updateUserProfileRequestDto);
    UserDto updateRole(Long id, UpdateUserRoleRequestDto updateUserRoleRequestDto);
}
