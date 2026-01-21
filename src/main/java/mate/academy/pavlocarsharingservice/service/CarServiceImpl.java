package mate.academy.pavlocarsharingservice.service;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.exception.EntityNotFoundException;
import mate.academy.pavlocarsharingservice.mapper.CarMapper;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.repository.CarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {
    private final CarRepository carRepository;
    private final CarMapper carMapper;

    @Override
    public CarDto createCar(CarRequestDto carRequestDto) {

        Optional<Car> existingCarOpt =
                carRepository.findByBrandAndModelAndTypeAndIsDeletedFalse(
                        carRequestDto.getBrand(),
                        carRequestDto.getModel(),
                        carRequestDto.getType()
                );

        if (existingCarOpt.isPresent()) {
            Car existingCar = existingCarOpt.get();

            int newInventory =
                    existingCar.getInventory() + carRequestDto.getInventory();

            existingCar.setInventory(newInventory);

            Car savedCar = carRepository.save(existingCar);
            return carMapper.toDto(savedCar);
        }

        Car newCar = carMapper.toEntity(carRequestDto);
        Car savedCar = carRepository.save(newCar);
        return carMapper.toDto(savedCar);
    }

    @Override
    public Page<CarDto> getAllCars(Pageable pageable) {
        return carRepository.findAll(pageable)
                .map(carMapper::toDto);
    }
    @Override
    public CarDto getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Car not found with id: " + id));

        return carMapper.toDto(car);
    }

    @Override
    public CarDto updateCar(CarRequestDto carRequestDto, Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Car not found with id: " + id));

        carMapper.updateEntityFromDto(carRequestDto, car);

        Car savedCar = carRepository.save(car);
        return carMapper.toDto(savedCar);
    }

    @Override
    public void deleteCar(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Car not found with id: " + id));

        carRepository.delete(car);
    }
}
