package mate.academy.pavlocarsharingservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.exception.EntityNotFoundException;
import mate.academy.pavlocarsharingservice.mapper.CarMapper;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.repository.CarRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static mate.academy.pavlocarsharingservice.model.CarTypeName.SEDAN;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private CarMapper carMapper;

    @InjectMocks
    private CarServiceImpl carService;

    @Test
    void createCar_whenCarExists_increasesInventory() {

        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setInventory(3);

        Car existingCar = new Car();
        existingCar.setId(1L);
        existingCar.setBrand("Toyota");
        existingCar.setModel("Camry");
        existingCar.setType(request.getType());
        existingCar.setInventory(5);

        when(carRepository.findByBrandAndModelAndTypeAndIsDeletedFalse(
                request.getBrand(),
                request.getModel(),
                request.getType()
        )).thenReturn(Optional.of(existingCar));

        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        CarDto expectedDto = new CarDto();
        expectedDto.setId(1L);
        when(carMapper.toDto(any(Car.class))).thenReturn(expectedDto);

        CarDto result = carService.createCar(request);


        assertEquals(8, existingCar.getInventory());

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(carRepository).findByBrandAndModelAndTypeAndIsDeletedFalse(
                "Toyota", "Camry", request.getType()
        );
        verify(carRepository).save(existingCar);
        verify(carMapper).toDto(existingCar);

        verify(carMapper, never()).toEntity(any(CarRequestDto.class));
    }

    @Test
    @DisplayName("Given car does not exist, when createCar called, then new car is saved and dto returned")
    void createCar_whenCarDoesNotExist_createsNewCar() {
        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setDailyFee(BigDecimal.valueOf(44));
        request.setInventory(3);

        when(carRepository.findByBrandAndModelAndTypeAndIsDeletedFalse(
                request.getBrand(),
                request.getModel(),
                request.getType()
        )).thenReturn(Optional.empty());

        Car car = new Car();
        car.setId(10L);
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setType(request.getType());
        car.setDailyFee(BigDecimal.valueOf(44));
        car.setInventory(3);

        when(carMapper.toEntity(request)).thenReturn(car);

        when(carRepository.save(any(Car.class))).thenReturn(car);

        CarDto expectedDto = new CarDto();
        expectedDto.setId(10L);
        when(carMapper.toDto(car)).thenReturn(expectedDto);

        CarDto actual = carService.createCar(request);

        assertNotNull(actual);
        assertEquals(10L, actual.getId());

        verify(carRepository).findByBrandAndModelAndTypeAndIsDeletedFalse(
                "Toyota", "Camry", SEDAN
        );
        verify(carMapper).toEntity(request);
        verify(carRepository).save(any(Car.class));
        verify(carMapper).toDto(car);
    }


    @Test
    void getCarById_whenCarNotFound_throwEntityNotFoundException() {
        Long id = 999L;
        when(carRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> carService.getCarById(id));

        verify(carRepository).findById(id);
        verify(carMapper, never()).toDto(any(Car.class));
    }

    @Test
    void deleteCar_whenCarExists_deletesCar() {
        Long id = 5L;

        Car car = new Car();
        car.setId(id);

        when(carRepository.findById(id)).thenReturn(Optional.of(car));

        carService.deleteCar(id);

        verify(carRepository).findById(id);
        verify(carRepository).delete(car);

        verifyNoInteractions(carMapper);
    }

    @Test
    void updateCar_whenCarExists_updatesAndReturnsDto() {
        Long id = 7L;

        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setInventory(10);
        request.setDailyFee(BigDecimal.valueOf(99));

        Car carFromDb = new Car();
        carFromDb.setId(id);

        when(carRepository.findById(id)).thenReturn(Optional.of(carFromDb));

        when(carRepository.save(carFromDb)).thenReturn(carFromDb);

        CarDto expectedDto = new CarDto();
        expectedDto.setId(id);
        when(carMapper.toDto(carFromDb)).thenReturn(expectedDto);

        CarDto actual = carService.updateCar(request, id);

        assertNotNull(actual);
        assertEquals(id, actual.getId());

        verify(carRepository).findById(id);
        verify(carMapper).updateEntityFromDto(request, carFromDb);
        verify(carRepository).save(carFromDb);
        verify(carMapper).toDto(carFromDb);
    }

    @Test
    @DisplayName("Given existing car found by brand/model/type, when createCar called, then inventory is increased and existing car is saved")
    void createCar_whenCarExists_increasesInventory_andReturnsDto() {
        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setInventory(3);
        request.setDailyFee(BigDecimal.valueOf(44));

        Car existingCar = new Car();
        existingCar.setId(1L);
        existingCar.setBrand("Toyota");
        existingCar.setModel("Camry");
        existingCar.setType(SEDAN);
        existingCar.setInventory(5);
        existingCar.setDailyFee(BigDecimal.valueOf(44));

        when(carRepository.findByBrandAndModelAndTypeAndIsDeletedFalse("Toyota", "Camry", SEDAN))
                .thenReturn(Optional.of(existingCar));
        when(carRepository.save(existingCar)).thenReturn(existingCar);

        CarDto expectedDto = new CarDto();
        expectedDto.setId(1L);
        when(carMapper.toDto(existingCar)).thenReturn(expectedDto);

        CarDto actual = carService.createCar(request);

        assertEquals(8, existingCar.getInventory());
        assertNotNull(actual);
        assertEquals(1L, actual.getId());
        verify(carRepository).findByBrandAndModelAndTypeAndIsDeletedFalse("Toyota", "Camry", SEDAN);
        verify(carRepository).save(existingCar);
        verify(carMapper).toDto(existingCar);
        verify(carMapper, never()).toEntity(any(CarRequestDto.class));
    }

    @Test
    @DisplayName("Given no existing car found by brand/model/type, when createCar called, then new car is created, saved and dto returned")
    void createCar_whenCarDoesNotExist_createsNewCar_andReturnsDto() {
        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setInventory(3);
        request.setDailyFee(BigDecimal.valueOf(44));

        when(carRepository.findByBrandAndModelAndTypeAndIsDeletedFalse("Toyota", "Camry", SEDAN))
                .thenReturn(Optional.empty());

        Car newCar = new Car();
        newCar.setBrand("Toyota");
        newCar.setModel("Camry");
        newCar.setType(SEDAN);
        newCar.setInventory(3);
        newCar.setDailyFee(BigDecimal.valueOf(44));

        Car savedCar = new Car();
        savedCar.setId(10L);
        savedCar.setBrand("Toyota");
        savedCar.setModel("Camry");
        savedCar.setType(SEDAN);
        savedCar.setInventory(3);
        savedCar.setDailyFee(BigDecimal.valueOf(44));

        when(carMapper.toEntity(request)).thenReturn(newCar);
        when(carRepository.save(newCar)).thenReturn(savedCar);

        CarDto expectedDto = new CarDto();
        expectedDto.setId(10L);
        when(carMapper.toDto(savedCar)).thenReturn(expectedDto);

        CarDto actual = carService.createCar(request);

        assertNotNull(actual);
        assertEquals(10L, actual.getId());
        verify(carRepository).findByBrandAndModelAndTypeAndIsDeletedFalse("Toyota", "Camry", SEDAN);
        verify(carMapper).toEntity(request);
        verify(carRepository).save(newCar);
        verify(carMapper).toDto(savedCar);
    }

    @Test
    @DisplayName("Given repository returns cars page, when getAllCars called, then returns mapped dto page")
    void getAllCars_returnsMappedDtos() {
        Car car1 = new Car();
        car1.setId(1L);
        Car car2 = new Car();
        car2.setId(2L);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Car> carPage = new PageImpl<>(List.of(car1, car2), pageable, 2);

        when(carRepository.findAll(pageable)).thenReturn(carPage);

        CarDto dto1 = new CarDto();
        dto1.setId(1L);
        CarDto dto2 = new CarDto();
        dto2.setId(2L);

        when(carMapper.toDto(car1)).thenReturn(dto1);
        when(carMapper.toDto(car2)).thenReturn(dto2);

        Page<CarDto> actual = carService.getAllCars(pageable);

        assertNotNull(actual);
        assertEquals(2, actual.getTotalElements());
        assertEquals(2, actual.getContent().size());
        assertEquals(1L, actual.getContent().get(0).getId());
        assertEquals(2L, actual.getContent().get(1).getId());

        verify(carRepository).findAll(pageable);
        verify(carMapper).toDto(car1);
        verify(carMapper).toDto(car2);
    }


    @Test
    @DisplayName("Given car exists, when getCarById called, then returns mapped dto")
    void getCarById_whenExists_returnsDto() {
        Long id = 5L;

        Car car = new Car();
        car.setId(id);

        when(carRepository.findById(id)).thenReturn(Optional.of(car));

        CarDto dto = new CarDto();
        dto.setId(id);
        when(carMapper.toDto(car)).thenReturn(dto);

        CarDto actual = carService.getCarById(id);

        assertNotNull(actual);
        assertEquals(id, actual.getId());
        verify(carRepository).findById(id);
        verify(carMapper).toDto(car);
    }

    @Test
    @DisplayName("Given car does not exist, when getCarById called, then throws EntityNotFoundException")
    void getCarById_whenNotFound_throwsEntityNotFoundException() {
        Long id = 999L;

        when(carRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> carService.getCarById(id));
        verify(carRepository).findById(id);
        verify(carMapper, never()).toDto(any(Car.class));
    }

    @Test
    @DisplayName("Given car exists, when updateCar called, then mapper updates entity, car is saved and dto returned")
    void updateCar_whenExists_updatesAndReturnsDto() {
        Long id = 7L;

        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);
        request.setInventory(10);
        request.setDailyFee(BigDecimal.valueOf(99));

        Car carFromDb = new Car();
        carFromDb.setId(id);

        when(carRepository.findById(id)).thenReturn(Optional.of(carFromDb));
        when(carRepository.save(carFromDb)).thenReturn(carFromDb);

        CarDto dto = new CarDto();
        dto.setId(id);
        when(carMapper.toDto(carFromDb)).thenReturn(dto);

        CarDto actual = carService.updateCar(request, id);

        assertNotNull(actual);
        assertEquals(id, actual.getId());
        verify(carRepository).findById(id);
        verify(carMapper).updateEntityFromDto(request, carFromDb);
        verify(carRepository).save(carFromDb);
        verify(carMapper).toDto(carFromDb);
    }

    @Test
    @DisplayName("Given car does not exist, when updateCar called, then throws EntityNotFoundException")
    void updateCar_whenNotFound_throwsEntityNotFoundException() {
        Long id = 404L;

        CarRequestDto request = new CarRequestDto();
        request.setBrand("Toyota");
        request.setModel("Camry");
        request.setType(SEDAN);

        when(carRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> carService.updateCar(request, id));
        verify(carRepository).findById(id);
        verify(carRepository, never()).save(any(Car.class));
        verify(carMapper, never()).updateEntityFromDto(any(CarRequestDto.class), any(Car.class));
        verify(carMapper, never()).toDto(any(Car.class));
    }

    @Test
    @DisplayName("Given car exists, when deleteCar called, then repository deletes car")
    void deleteCar_whenExists_deletesCar() {
        Long id = 11L;

        Car car = new Car();
        car.setId(id);

        when(carRepository.findById(id)).thenReturn(Optional.of(car));

        carService.deleteCar(id);

        verify(carRepository).findById(id);
        verify(carRepository).delete(car);
        verifyNoInteractions(carMapper);
    }

    @Test
    @DisplayName("Given car does not exist, when deleteCar called, then throws EntityNotFoundException and delete is not called")
    void deleteCar_whenNotFound_throwsEntityNotFoundException() {
        Long id = 12L;

        when(carRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> carService.deleteCar(id));
        verify(carRepository).findById(id);
        verify(carRepository, never()).delete(any(Car.class));
        verifyNoInteractions(carMapper);
    }

}
