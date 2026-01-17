package mate.academy.pavlocarsharingservice.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class RentalRequestDto {
    @NotNull
    private LocalDate rentalDate;

    @NotNull
    private LocalDate returnDate;

    @NotNull
    private Long carId;
}
