package mate.academy.pavlocarsharingservice.service;

import java.util.List;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarService {
    CarDto createCar(CarRequestDto carRequestDto);
    Page<CarDto> getAllCars(Pageable pageable);
    CarDto getCarById(Long id);
    CarDto updateCar(CarRequestDto carRequestDto, Long id);
    void deleteCar(Long id);
}
