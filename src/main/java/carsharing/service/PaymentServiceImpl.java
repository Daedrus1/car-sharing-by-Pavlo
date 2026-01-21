package carsharing.service;

import carsharing.model.Payment;
import carsharing.model.PaymentStatus;
import carsharing.model.Rental;
import carsharing.model.User;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import carsharing.dto.PaymentDto;
import carsharing.dto.PaymentRequestDto;
import carsharing.mapper.PaymentMapper;
import carsharing.repository.PaymentRepository;
import carsharing.repository.RentalRepository;
import carsharing.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;
    private final PaymentMapper paymentMapper;
    private final StripeService stripeService;

    @Override
    @Transactional
    public PaymentDto createPayment(PaymentRequestDto paymentRequestDto) {
        Authentication auth = getAuthentication();
        String email = auth.getName();

        User currentUser = getCurrentUser(email);
        Rental rental = getRental(paymentRequestDto.getRentalId());

        validateAccess(auth, rental, currentUser);
        validateNoPendingPayment(rental.getId());

        BigDecimal amount = calculateAmount(rental);

        Payment savedPayment = createPendingPayment(rental, amount);
        Payment updatedPayment = attachStripeSession(savedPayment);

        return paymentMapper.toDto(updatedPayment);
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));
    }

    private Rental getRental(Long rentalId) {
        return rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rental not found: " + rentalId));
    }

    private void validateAccess(Authentication auth, Rental rental, User currentUser) {
        boolean isManager = hasRole(auth, "ROLE_MANAGER");

        if (!isManager && !Objects.equals(rental.getUser().getId(), currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot create a payment for another user's rental");
        }
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> role.equals(a.getAuthority()));
    }

    private void validateNoPendingPayment(Long rentalId) {
        if (paymentRepository.existsByRentalIdAndStatus(rentalId, PaymentStatus.PENDING)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already pending for this rental");
        }
    }

    private BigDecimal calculateAmount(Rental rental) {
        long days = ChronoUnit.DAYS.between(rental.getRentalDate(), rental.getReturnDate());
        if (days < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "returnDate must be after rentalDate");
        }

        return rental.getCar().getDailyFee()
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Payment createPendingPayment(Rental rental, BigDecimal amount) {
        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRental(rental);
        payment.setAmount(amount);
        return paymentRepository.save(payment);
    }

    private Payment attachStripeSession(Payment savedPayment) {
        try {
            Session session = stripeService.createCheckoutSession(savedPayment.getId(), savedPayment.getAmount());
            savedPayment.setSessionId(session.getId());
            savedPayment.setSessionUrl(session.getUrl());
            return paymentRepository.save(savedPayment);
        } catch (StripeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Stripe error: " + e.getMessage());
        }
    }



    @Override
    @Transactional
    public Page<PaymentDto> getAll(Pageable pageable) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        Page<Payment> payments = isManager
                ? paymentRepository.findAll(pageable)
                : paymentRepository.findAllByRentalUserId(currentUser.getId(), pageable);

        return payments.map(paymentMapper::toDto);
    }


    @Override
    @Transactional
    public PaymentDto getById(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        Payment payment = isManager
                ? paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with id: " + id))
                : paymentRepository.findByIdAndRentalUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found for this user"));

        return paymentMapper.toDto(payment);
    }


    @Override
    @Transactional
    public PaymentDto markSuccessBySessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "session_id is required");
        }

        Payment payment = paymentRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with sessionId: " + sessionId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only PENDING payment can be marked as PAID");
        }

        payment.setStatus(PaymentStatus.PAID);
        Payment saved = paymentRepository.save(payment);
        return paymentMapper.toDto(saved);
    }

    @Override
    @Transactional
    public PaymentDto markCancelBySessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "session_id is required");
        }

        Payment payment = paymentRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with sessionId: " + sessionId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only PENDING payment can be canceled");
        }

        payment.setStatus(PaymentStatus.CANCELED);
        Payment saved = paymentRepository.save(payment);
        return paymentMapper.toDto(saved);
    }

}

