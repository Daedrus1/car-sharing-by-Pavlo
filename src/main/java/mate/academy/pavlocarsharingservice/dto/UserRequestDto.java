package mate.academy.pavlocarsharingservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;


@Data
@Getter
@Setter
@Accessors(chain = true)
public class UserRequestDto {

    @NotBlank
    @Size(min = 8, max = 64)
    private String password;

    @NotBlank
    private String repeatPassword;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

}
