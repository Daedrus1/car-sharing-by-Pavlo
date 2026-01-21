package carsharing.dto;

import lombok.Data;
import carsharing.model.RoleName;

@Data
public class UpdateUserRoleRequestDto {
    private RoleName role;
}
