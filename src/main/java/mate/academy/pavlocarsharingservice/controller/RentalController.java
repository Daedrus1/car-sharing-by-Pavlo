package mate.academy.pavlocarsharingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.RentalDto;
import mate.academy.pavlocarsharingservice.dto.RentalRequestDto;
import mate.academy.pavlocarsharingservice.service.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequiredArgsConstructor
@RequestMapping("/rentals")
@Tag(name = "Rentals", description = "Rental management endpoints")
public class RentalController {

    private final RentalService rentalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    @Operation(summary = "Create rental (CUSTOMER/MANAGER)")
    public RentalDto create(@Valid @RequestBody RentalRequestDto rentalRequestDto) {
        return rentalService.createRental(rentalRequestDto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    @Operation(summary = "Get rental by id (CUSTOMER/MANAGER)")
    public RentalDto getById(@PathVariable Long id) {
        return rentalService.getRentalById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    @Operation(summary = "Get rentals with filters (CUSTOMER/MANAGER)")
    public List<RentalDto> getAll(
            @RequestParam(value = "user_id", required = false) Long userId,
            @RequestParam(value = "is_active", required = false) Boolean isActive
    ) {
        return rentalService.getRentals(userId, isActive);
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    @Operation(summary = "Return rental (CUSTOMER/MANAGER)")
    public RentalDto returnRental(@PathVariable Long id) {
        return rentalService.returnRental(id);
    }
}
