package carsharing.service;

import java.util.List;
import carsharing.dto.RentalDto;
import carsharing.dto.RentalRequestDto;

public interface RentalService {
    RentalDto createRental (RentalRequestDto rentalRequestDto);
    RentalDto getRentalById(Long id);
    RentalDto returnRental(Long rentalId);
    List<RentalDto> getRentals(Long userId, Boolean isActive);
}
