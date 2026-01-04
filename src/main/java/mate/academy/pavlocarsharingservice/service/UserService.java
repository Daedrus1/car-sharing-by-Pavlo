package mate.academy.pavlocarsharingservice.service;

import mate.academy.pavlocarsharingservice.dto.UpdateUserProfileRequestDto;
import mate.academy.pavlocarsharingservice.dto.UpdateUserRoleRequestDto;
import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.dto.UserRequestDto;
import mate.academy.pavlocarsharingservice.exception.RegistrationException;

public interface UserService {
    UserDto register(UserRequestDto userRequestDto) throws RegistrationException;
    UserDto getByEmail(String email);
    UserDto updateUser(String email, UpdateUserProfileRequestDto updateUserProfileRequestDto);
    UserDto updateRole(Long id, UpdateUserRoleRequestDto updateUserRoleRequestDto);
}
