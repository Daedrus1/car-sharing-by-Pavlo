package mate.academy.pavlocarsharingservice.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import mate.academy.pavlocarsharingservice.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    Optional<Rental> findById(Long id);
    List<Rental> findAllByUserId(Long userId);

    List<Rental> findAllByUserIdAndActualReturnDateIsNull(Long userId);

    List<Rental> findAllByUserIdAndActualReturnDateIsNotNull(Long userId);

    List<Rental> findAllByActualReturnDateIsNull();

    List<Rental> findAllByActualReturnDateIsNotNull();

    List<Rental> findAllByActualReturnDateIsNullAndReturnDateBefore(LocalDate date);

}
