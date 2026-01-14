package mate.academy.pavlocarsharingservice.dto;

import java.math.BigDecimal;
import lombok.Data;
import lombok.experimental.Accessors;
import mate.academy.pavlocarsharingservice.model.CarTypeName;

@Data
@Accessors(chain = true)
public class CarDto {
    private Long id;
    private String brand;
    private String model;
    private CarTypeName type;
    private int inventory;
    private BigDecimal dailyFee;
}
