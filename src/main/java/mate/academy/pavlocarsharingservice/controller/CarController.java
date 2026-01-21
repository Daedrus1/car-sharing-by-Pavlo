package mate.academy.pavlocarsharingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.service.CarService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cars")
@Tag(name = "Cars", description = "Car management endpoints")
public class CarController {
    private final CarService carService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Create a car (MANAGER)")
    public CarDto create(@Valid @RequestBody CarRequestDto requestDto) {
        return carService.createCar(requestDto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','CUSTOMER')")
    @Operation(summary = "Get all cars (MANAGER/CUSTOMER)")
    public Page<CarDto> getAll(Pageable pageable) {
        return carService.getAllCars(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','CUSTOMER')")
    @Operation(summary = "Get car by id (MANAGER/CUSTOMER)")
    public CarDto getById(@PathVariable Long id) {
        return carService.getCarById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Update car by id (MANAGER)")
    public CarDto update(@PathVariable Long id,
                         @Valid @RequestBody CarRequestDto requestDto) {
        return carService.updateCar(requestDto, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Delete car by id (MANAGER)")
    public void delete(@PathVariable Long id) {
        carService.deleteCar(id);
    }
}
