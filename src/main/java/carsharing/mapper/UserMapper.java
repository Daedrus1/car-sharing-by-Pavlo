package carsharing.mapper;

import carsharing.dto.UserDto;
import carsharing.dto.UserRequestDto;
import carsharing.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toUserDto(User user);

    User toEntity(UserRequestDto userRequestDto);
}
