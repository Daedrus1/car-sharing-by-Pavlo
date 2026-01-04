package mate.academy.pavlocarsharingservice.dto;

import java.math.BigDecimal;
import lombok.Data;
import mate.academy.pavlocarsharingservice.model.CarTypeName;

@Data
public class CarDto {
    private Long id;
    private String brand;
    private String model;
    private CarTypeName type;
    private int inventory;
    private BigDecimal dailyFee;
}
