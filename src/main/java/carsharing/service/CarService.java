package carsharing.service;

import carsharing.dto.CarDto;
import carsharing.dto.CarRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarService {
    CarDto createCar(CarRequestDto carRequestDto);
    Page<CarDto> getAllCars(Pageable pageable);
    CarDto getCarById(Long id);
    CarDto updateCar(CarRequestDto carRequestDto, Long id);
    void deleteCar(Long id);
}
