package mate.academy.pavlocarsharingservice.service;

import java.util.List;
import mate.academy.pavlocarsharingservice.dto.RentalDto;
import mate.academy.pavlocarsharingservice.dto.RentalRequestDto;

public interface RentalService {
    RentalDto createRental (RentalRequestDto rentalRequestDto);
    RentalDto getRentalById(Long id);
    RentalDto returnRental(Long rentalId);
    List<RentalDto> getRentals(Long userId, Boolean isActive);
}
