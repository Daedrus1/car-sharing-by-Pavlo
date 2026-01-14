package mate.academy.pavlocarsharingservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import mate.academy.pavlocarsharingservice.dto.RentalDto;
import mate.academy.pavlocarsharingservice.dto.RentalRequestDto;
import mate.academy.pavlocarsharingservice.exception.RentalException;
import mate.academy.pavlocarsharingservice.mapper.RentalMapper;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.model.Rental;
import mate.academy.pavlocarsharingservice.model.User;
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

    private void auth(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                email,
                "pass",
                List.of(new SimpleGrantedAuthority(role))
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

    @Test
    @DisplayName("Given valid request and authenticated user, when createRental called, then rental saved, car inventory decreased and dto returned")
    void createRental_success_savesRental_decreasesInventory_returnsDto() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        RentalRequestDto dto = new RentalRequestDto();
        dto.setCarId(1L);
        dto.setRentalDate(LocalDate.of(2026, 1, 10));
        dto.setReturnDate(LocalDate.of(2026, 1, 14));

        Car car = new Car();
        car.setId(1L);
        car.setInventory(2);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");

        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalDto expectedDto = new RentalDto();
        expectedDto.setId(100L);
        when(rentalMapper.toDto(any(Rental.class))).thenReturn(expectedDto);

        RentalDto actual = rentalService.createRental(dto);

        assertNotNull(actual);
        assertEquals(100L, actual.getId());
        assertEquals(1, car.getInventory());

        verify(carRepository).findById(1L);
        verify(userRepository).findByEmail("customer@test.com");
        verify(rentalRepository).save(any(Rental.class));
        verify(carRepository).save(car);
        verify(telegram).sendMessage(anyString());
        verify(rentalMapper).toDto(any(Rental.class));
    }

    @Test
    @DisplayName("Given telegram throws exception, when createRental called, then rental still created and dto returned")
    void createRental_whenTelegramFails_stillReturnsDto() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        RentalRequestDto dto = new RentalRequestDto();
        dto.setCarId(1L);
        dto.setRentalDate(LocalDate.of(2026, 1, 10));
        dto.setReturnDate(LocalDate.of(2026, 1, 14));

        Car car = new Car();
        car.setId(1L);
        car.setInventory(1);

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");

        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(200L);
            return r;
        });

        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        doThrow(new RuntimeException("boom")).when(telegram).sendMessage(anyString());

        RentalDto expectedDto = new RentalDto();
        expectedDto.setId(200L);
        when(rentalMapper.toDto(any(Rental.class))).thenReturn(expectedDto);

        RentalDto actual = rentalService.createRental(dto);

        assertNotNull(actual);
        assertEquals(200L, actual.getId());
        assertEquals(0, car.getInventory());

        verify(telegram).sendMessage(anyString());
    }

    @Test
    @DisplayName("Given customer is not owner, when getRentalById called, then throw RentalException")
    void getRentalById_whenCustomerNotOwner_throwRentalException() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        Rental rental = new Rental();
        rental.setId(1L);

        User rentalOwner = new User();
        rentalOwner.setId(99L);
        rental.setUser(rentalOwner);

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");

        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        assertThrows(RentalException.class, () -> rentalService.getRentalById(1L));

        verify(rentalMapper, never()).toDto(any(Rental.class));
    }
    @Test
    @DisplayName("Given owner returns active rental, when returnRental called, then sets actualReturnDate, increases inventory and returns dto")
    void returnRental_ownerSuccess_updatesAndReturnsDto() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        Car car = new Car();
        car.setId(1L);
        car.setInventory(0);

        User owner = new User();
        owner.setId(7L);
        owner.setEmail("customer@test.com");

        Rental rental = new Rental();
        rental.setId(10L);
        rental.setUser(owner);
        rental.setCar(car);
        rental.setActualReturnDate(null);

        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(owner));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));
        when(carRepository.save(any(Car.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalDto dto = new RentalDto();
        dto.setId(10L);
        when(rentalMapper.toDto(any(Rental.class))).thenReturn(dto);

        RentalDto actual = rentalService.returnRental(10L);

        assertNotNull(actual);
        assertEquals(10L, actual.getId());
        assertNotNull(rental.getActualReturnDate());
        assertEquals(1, car.getInventory());

        verify(rentalRepository).save(rental);
        verify(carRepository).save(car);
    }
    @Test
    @DisplayName("Given rental already returned, when returnRental called, then throw RentalException")
    void returnRental_whenAlreadyReturned_throwRentalException() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        Car car = new Car();
        car.setId(1L);
        car.setInventory(1);

        User owner = new User();
        owner.setId(7L);
        owner.setEmail("customer@test.com");

        Rental rental = new Rental();
        rental.setId(10L);
        rental.setUser(owner);
        rental.setCar(car);
        rental.setActualReturnDate(LocalDate.of(2026, 1, 1));

        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(owner));

        assertThrows(RentalException.class, () -> rentalService.returnRental(10L));

        verify(rentalRepository, never()).save(any(Rental.class));
        verify(carRepository, never()).save(any(Car.class));
    }
    @Test
    @DisplayName("Given CUSTOMER and foreign userId, when getRentals called with isActive=null, then returns only current user's rentals")
    void getRentals_customerIgnoresUserId_isActiveNull_returnsOnlyOwn() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Rental r1 = new Rental(); r1.setId(1L);
        Rental r2 = new Rental(); r2.setId(2L);
        when(rentalRepository.findAllByUserId(7L)).thenReturn(List.of(r1, r2));

        when(rentalMapper.toDto(r1)).thenReturn(new RentalDto());
        when(rentalMapper.toDto(r2)).thenReturn(new RentalDto());

        List<RentalDto> actual = rentalService.getRentals(999L, null);

        assertEquals(2, actual.size());
        verify(rentalRepository).findAllByUserId(7L);
        verify(rentalRepository, never()).findAllByUserId(999L);
        verify(rentalRepository, never()).findAll();
    }
    @Test
    @DisplayName("Given CUSTOMER, when getRentals called with isActive=true, then returns only active rentals of current user")
    void getRentals_customer_isActiveTrue_returnsOnlyOwnActive() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Rental r1 = new Rental(); r1.setId(1L);
        when(rentalRepository.findAllByUserIdAndActualReturnDateIsNull(7L)).thenReturn(List.of(r1));
        when(rentalMapper.toDto(r1)).thenReturn(new RentalDto());

        List<RentalDto> actual = rentalService.getRentals(123L, true);

        assertEquals(1, actual.size());
        verify(rentalRepository).findAllByUserIdAndActualReturnDateIsNull(7L);
        verify(rentalRepository, never()).findAllByUserIdAndActualReturnDateIsNull(123L);
    }
    @Test
    @DisplayName("Given MANAGER and userId provided, when getRentals called with isActive=true, then returns active rentals for that userId")
    void getRentals_manager_userIdProvided_isActiveTrue_returnsUsersActive() {
        auth("manager@test.com", "ROLE_MANAGER");

        User manager = new User();
        manager.setId(10L);
        manager.setEmail("manager@test.com");
        when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(manager));

        Rental r1 = new Rental(); r1.setId(5L);
        when(rentalRepository.findAllByUserIdAndActualReturnDateIsNull(5L)).thenReturn(List.of(r1));
        when(rentalMapper.toDto(r1)).thenReturn(new RentalDto());

        List<RentalDto> actual = rentalService.getRentals(5L, true);

        assertEquals(1, actual.size());
        verify(rentalRepository).findAllByUserIdAndActualReturnDateIsNull(5L);
        verify(rentalRepository, never()).findAllByActualReturnDateIsNull();
    }
    @Test
    @DisplayName("Given MANAGER and userId=null, when getRentals called with isActive=false, then returns all returned rentals")
    void getRentals_manager_userIdNull_isActiveFalse_returnsAllReturned() {
        auth("manager@test.com", "ROLE_MANAGER");

        User manager = new User();
        manager.setId(10L);
        manager.setEmail("manager@test.com");
        when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(manager));

        Rental r1 = new Rental(); r1.setId(1L);
        Rental r2 = new Rental(); r2.setId(2L);
        when(rentalRepository.findAllByActualReturnDateIsNotNull()).thenReturn(List.of(r1, r2));

        when(rentalMapper.toDto(r1)).thenReturn(new RentalDto());
        when(rentalMapper.toDto(r2)).thenReturn(new RentalDto());

        List<RentalDto> actual = rentalService.getRentals(null, false);

        assertEquals(2, actual.size());
        verify(rentalRepository).findAllByActualReturnDateIsNotNull();
        verify(rentalRepository, never()).findAllByUserId(anyLong());
        verify(rentalRepository, never()).findAll();
    }

}