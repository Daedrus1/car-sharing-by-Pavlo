package mate.academy.pavlocarsharingservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;
import lombok.experimental.Accessors;
import mate.academy.pavlocarsharingservice.model.CarTypeName;

@Data
@Accessors(chain = true)
public class CarRequestDto {

    @NotBlank
    private String brand;

    @NotBlank
    private String model;

    @NotNull
    private CarTypeName type;

    @Min(0)
    private int inventory;

    @NotNull
    @Min(0)
    private BigDecimal dailyFee;

}
