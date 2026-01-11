package mate.academy.pavlocarsharingservice.repository;

import java.util.Optional;
import mate.academy.pavlocarsharingservice.model.Payment;
import mate.academy.pavlocarsharingservice.model.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Page<Payment> findAllByRentalUserId(Long userId, Pageable pageable);
    Optional<Payment> findByIdAndRentalUserId(Long id, Long userId);
    boolean existsByRentalIdAndStatus(Long rentalId, PaymentStatus status);
    Optional<Payment> findBySessionId(String sessionId);
    Optional<Payment> findBySessionIdAndRentalUserId(String sessionId, Long userId);
}
