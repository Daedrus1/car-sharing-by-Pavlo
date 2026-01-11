package mate.academy.pavlocarsharingservice.service;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import mate.academy.pavlocarsharingservice.mapper.PaymentMapper;
import mate.academy.pavlocarsharingservice.model.*;
import mate.academy.pavlocarsharingservice.repository.PaymentRepository;
import mate.academy.pavlocarsharingservice.repository.RentalRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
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
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));

        Rental rental = rentalRepository.findById(paymentRequestDto.getRentalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rental not found: " + paymentRequestDto.getRentalId()));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        if (!isManager && !Objects.equals(rental.getUser().getId(), currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot create a payment for another user's rental");
        }

        if (paymentRepository.existsByRentalIdAndStatus(rental.getId(), PaymentStatus.PENDING)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already pending for this rental");
        }

        long days = ChronoUnit.DAYS.between(rental.getRentalDate(), rental.getReturnDate());
        if (days < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "returnDate must be after rentalDate");
        }

        BigDecimal amount = rental.getCar().getDailyFee()
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);

        Payment payment = new Payment();
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRental(rental);
        payment.setAmount(amount);

        Payment saved = paymentRepository.save(payment);

        try {
            Session session = stripeService.createCheckoutSession(saved.getId(), saved.getAmount());
            saved.setSessionId(session.getId());
            saved.setSessionUrl(session.getUrl());
            saved = paymentRepository.save(saved);
        } catch (StripeException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Stripe error: " + e.getMessage());
        }

        return paymentMapper.toDto(saved);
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
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        Payment payment = isManager
                ? paymentRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with sessionId: " + sessionId))
                : paymentRepository.findBySessionIdAndRentalUserId(sessionId, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found for this user"));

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
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user not found: " + email));

        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_MANAGER".equals(a.getAuthority()));

        Payment payment = isManager
                ? paymentRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found with sessionId: " + sessionId))
                : paymentRepository.findBySessionIdAndRentalUserId(sessionId, currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found for this user"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only PENDING payment can be canceled");
        }

        payment.setStatus(PaymentStatus.CANCELED);
        Payment saved = paymentRepository.save(payment);
        return paymentMapper.toDto(saved);
    }

}

