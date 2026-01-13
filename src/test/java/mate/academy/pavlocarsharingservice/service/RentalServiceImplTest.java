package mate.academy.pavlocarsharingservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import mate.academy.pavlocarsharingservice.dto.RentalRequestDto;
import mate.academy.pavlocarsharingservice.exception.RentalException;
import mate.academy.pavlocarsharingservice.mapper.RentalMapper;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.repository.CarRepository;
import mate.academy.pavlocarsharingservice.repository.RentalRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import mate.academy.pavlocarsharingservice.telegram.TelegramNotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private RentalMapper rentalMapper;
    @Mock
    private CarRepository carRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TelegramNotificationService telegram;

    @InjectMocks
    private RentalServiceImpl rentalService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authAsCustomer(String email) {
        var auth = new UsernamePasswordAuthenticationToken(
                email,
                "pass",
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private void authAsManager(String email) {
        var auth = new UsernamePasswordAuthenticationToken(
                email,
                "pass",
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("Given rentalDate or returnDate is null, when createRental called, then throw RentalException")
    void createRental_whenDatesAreNull_throwRentalException() {
        RentalRequestDto dto = new RentalRequestDto();
        dto.setCarId(1L);
        dto.setRentalDate(null);
        dto.setReturnDate(null);

        assertThrows(RentalException.class, () -> rentalService.createRental(dto));

        verifyNoInteractions(carRepository, userRepository, rentalRepository, rentalMapper, telegram);

    }

    @Test
    @DisplayName("Given returnDate is before rentalDate, when createRental called, then throw RentalException")
    void createRental_whenReturnDateBeforeRentalDate_throwRentalException() {
        RentalRequestDto dto = new RentalRequestDto();
        dto.setCarId(1L);
        dto.setRentalDate(LocalDate.of(2026, 1, 10));
        dto.setReturnDate(LocalDate.of(2026, 1, 9));

        assertThrows(RentalException.class, () -> rentalService.createRental(dto));
    }

    @Test
    @DisplayName("Given car is not found, when createRental called, then throw RentalException")
    void createRental_whenCarNotFound_throwRentalException() {


        RentalRequestDto dto = new RentalRequestDto();
        dto.setRentalDate(LocalDate.of(2026, 1, 10));
        dto.setReturnDate(LocalDate.of(2026, 1, 14));
        dto.setCarId(999L);

        when(carRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RentalException.class, () -> rentalService.createRental(dto));

        verify(userRepository, never()).findByEmail(anyString());
        verify(rentalRepository, never()).save(any());
        verify(carRepository, never()).save(any(Car.class));

    }

    @Test
    @DisplayName("Given car inventory is 0, when createRental called, then throw RentalException")
    void createRental_whenCarOutOfStock_throwRentalException() {
        RentalRequestDto dto = new RentalRequestDto();
        dto.setRentalDate(LocalDate.of(2026, 1, 10));
        dto.setReturnDate(LocalDate.of(2026, 1, 14));
        dto.setCarId(1L);

        Car car = new Car();
        car.setId(1L);
        car.setInventory(0);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        assertThrows(RentalException.class, () -> rentalService.createRental(dto));

        verify(userRepository, never()).findByEmail(anyString());
        verify(rentalRepository, never()).save(any());
        verify(carRepository, never()).save(any(Car.class));
    }

}