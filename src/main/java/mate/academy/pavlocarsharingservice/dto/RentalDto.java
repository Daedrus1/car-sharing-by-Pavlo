package mate.academy.pavlocarsharingservice.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class RentalDto {
    private Long id;

    private LocalDate rentalDate;

    private LocalDate returnDate;

    private LocalDate actualReturnDate;

    private Long carId;
    private String carBrand;
    private String carModel;

    private Long userId;
    private String userEmail;
}
