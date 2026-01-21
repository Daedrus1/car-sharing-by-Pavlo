package carsharing.service;

import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import carsharing.dto.RentalDto;
import carsharing.dto.RentalRequestDto;
import carsharing.exception.RentalException;
import carsharing.mapper.RentalMapper;
import carsharing.model.Car;
import carsharing.model.Rental;
import carsharing.model.User;
import carsharing.repository.CarRepository;
import carsharing.repository.RentalRepository;
import carsharing.repository.UserRepository;
import carsharing.telegram.TelegramNotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final RentalMapper rentalMapper;
    private final CarRepository carRepository;
    private final UserRepository userRepository;
    private final TelegramNotificationService telegram;

    @Override
    @Transactional
    public RentalDto createRental(RentalRequestDto dto) {
        if (dto.getRentalDate() == null || dto.getReturnDate() == null) {
            throw new RentalException("Rental date and return date are required");
        }
        if (dto.getReturnDate().isBefore(dto.getRentalDate())) {
            throw new RentalException("Return date cannot be before rental date");
        }

        Car car = carRepository.findById(dto.getCarId())
                .orElseThrow(() -> new RentalException("Car not found with id: " + dto.getCarId()));

        if (car.getInventory() <= 0) {
            throw new RentalException("Car is out of stock");
        }
        car.setInventory(car.getInventory() - 1);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RentalException("Authenticated user not found: " + email));

        Rental rental = new Rental();
        rental.setRentalDate(dto.getRentalDate());
        rental.setReturnDate(dto.getReturnDate());
        rental.setCar(car);
        rental.setUser(user);


        Rental savedRental = rentalRepository.save(rental);
        carRepository.save(car);

        try {
            telegram.sendMessage(
                    "New rental created!\n"
                            + "rentalId: " + savedRental.getId() + "\n"
                            + "carId: " + savedRental.getCar().getId() + "\n"
                            + "userId: " + savedRental.getUser().getId() + "\n"
                            + "from: " + savedRental.getRentalDate() + "\n"
                            + "to: " + savedRental.getReturnDate()
            );
        } catch (Exception e) {
            log.warn("Failed to send Telegram notification for rentalId={}", savedRental.getId(), e);
        }
        return rentalMapper.toDto(savedRental);
    }

    @Override
    @Transactional
    public RentalDto getRentalById(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new RentalException("Rental not found with id: " + id));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RentalException("Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        if (!isManager && !rental.getUser().getId().equals(currentUser.getId())) {
            throw new RentalException("Access denied to this rental");
        }

        return rentalMapper.toDto(rental);
    }

    @Override
    @Transactional
    public RentalDto returnRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new RentalException("Rental not found with id: " + rentalId));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RentalException("Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        if (!isManager && !rental.getUser().getId().equals(currentUser.getId())) {
            throw new RentalException("Access denied to this rental");
        }

        if (rental.getActualReturnDate() != null) {
            throw new RentalException("Rental is already returned");
        }

        rental.setActualReturnDate(LocalDate.now());

        Car car = rental.getCar();
        car.setInventory(car.getInventory() + 1);

        Rental savedRental = rentalRepository.save(rental);
        carRepository.save(car);

        return rentalMapper.toDto(savedRental);
    }

    @Override
    @Transactional
    public List<RentalDto> getRentals(Long userId, Boolean isActive) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RentalException("Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        Long effectiveUserId = isManager ? userId : currentUser.getId();

        List<Rental> rentals;

        if (effectiveUserId != null) {
            if (isActive == null) {
                rentals = rentalRepository.findAllByUserId(effectiveUserId);
            } else if (isActive) {
                rentals = rentalRepository.findAllByUserIdAndActualReturnDateIsNull(effectiveUserId);
            } else {
                rentals = rentalRepository.findAllByUserIdAndActualReturnDateIsNotNull(effectiveUserId);
            }
        } else {
            if (isActive == null) {
                rentals = rentalRepository.findAll();
            } else if (isActive) {
                rentals = rentalRepository.findAllByActualReturnDateIsNull();
            } else {
                rentals = rentalRepository.findAllByActualReturnDateIsNotNull();
            }
        }

        return rentals.stream().map(rentalMapper::toDto).toList();
    }
}
