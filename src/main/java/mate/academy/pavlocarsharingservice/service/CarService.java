package mate.academy.pavlocarsharingservice.service;

import java.util.List;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;

public interface CarService {
    CarDto createCar(CarRequestDto carRequestDto);
    List<CarDto> getAllCars();
    CarDto getCarById(Long id);
    CarDto updateCar(CarRequestDto carRequestDto, Long id);
    void deleteCar(Long id);
}
