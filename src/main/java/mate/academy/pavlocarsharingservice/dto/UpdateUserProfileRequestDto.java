package mate.academy.pavlocarsharingservice.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UpdateUserProfileRequestDto {
    private String firstName;
    private String lastName;
}
