package mate.academy.pavlocarsharingservice.service;

import mate.academy.pavlocarsharingservice.dto.UserDto;
import mate.academy.pavlocarsharingservice.dto.UserRequestDto;
import mate.academy.pavlocarsharingservice.exception.RegistrationException;

public interface UserService {
    UserDto register(UserRequestDto userRequestDto) throws RegistrationException;
}
