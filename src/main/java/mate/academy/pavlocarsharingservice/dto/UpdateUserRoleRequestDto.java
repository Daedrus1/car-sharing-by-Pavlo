package mate.academy.pavlocarsharingservice.dto;

import lombok.Data;
import mate.academy.pavlocarsharingservice.model.RoleName;

@Data
public class UpdateUserRoleRequestDto {
    private RoleName role;
}
