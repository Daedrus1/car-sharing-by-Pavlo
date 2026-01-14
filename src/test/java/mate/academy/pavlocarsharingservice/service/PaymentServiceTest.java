package mate.academy.pavlocarsharingservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import mate.academy.pavlocarsharingservice.mapper.PaymentMapper;
import mate.academy.pavlocarsharingservice.model.Car;
import mate.academy.pavlocarsharingservice.model.Payment;
import mate.academy.pavlocarsharingservice.model.PaymentStatus;
import mate.academy.pavlocarsharingservice.model.Rental;
import mate.academy.pavlocarsharingservice.model.User;
import mate.academy.pavlocarsharingservice.repository.PaymentRepository;
import mate.academy.pavlocarsharingservice.repository.RentalRepository;
import mate.academy.pavlocarsharingservice.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private UserRepository userRepository;
    @Mock private RentalRepository rentalRepository;
    @Mock private PaymentMapper paymentMapper;
    @Mock private StripeService stripeService;

    @InjectMocks private PaymentServiceImpl paymentService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void auth(String email, String role) {
        var auth = new UsernamePasswordAuthenticationToken(
                email, "pass", List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private static ResponseStatusException assertRse(HttpStatus status, ExecutableWithException exec) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, exec::run);
        assertEquals(status, ex.getStatusCode());
        return ex;
    }

    @FunctionalInterface
    private interface ExecutableWithException {
        void run() throws Exception;
    }

    // -------- createPayment --------

    @Test
    @DisplayName("createPayment: when authenticated user not found -> UNAUTHORIZED")
    void createPayment_whenUserNotFound_throwUnauthorized() {
        auth("missing@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        assertRse(HttpStatus.UNAUTHORIZED, () -> paymentService.createPayment(req));

        verify(userRepository).findByEmail("missing@test.com");
        verifyNoInteractions(rentalRepository, paymentRepository, stripeService, paymentMapper);
    }

    @Test
    @DisplayName("createPayment: when rental not found -> NOT_FOUND")
    void createPayment_whenRentalNotFound_throwNotFound() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(99L);

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        when(rentalRepository.findById(99L)).thenReturn(Optional.empty());

        assertRse(HttpStatus.NOT_FOUND, () -> paymentService.createPayment(req));

        verify(userRepository).findByEmail("customer@test.com");
        verify(rentalRepository).findById(99L);
        verifyNoMoreInteractions(rentalRepository);
        verifyNoInteractions(paymentRepository, stripeService, paymentMapper);
    }

    @Test
    @DisplayName("createPayment: when CUSTOMER tries to pay for чужую аренду -> FORBIDDEN")
    void createPayment_whenCustomerCreatesForAnotherUser_throwForbidden() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        User rentalOwner = new User();
        rentalOwner.setId(99L);

        Car car = new Car();
        car.setDailyFee(BigDecimal.valueOf(10));

        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(rentalOwner);
        rental.setCar(car);
        rental.setRentalDate(LocalDate.of(2026, 1, 10));
        rental.setReturnDate(LocalDate.of(2026, 1, 12));

        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        assertRse(HttpStatus.FORBIDDEN, () -> paymentService.createPayment(req));

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(stripeService, paymentMapper);
    }

    @Test
    @DisplayName("createPayment: when pending payment exists -> CONFLICT")
    void createPayment_whenPendingExists_throwConflict() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(currentUser);
        rental.setCar(new Car());
        rental.setRentalDate(LocalDate.of(2026, 1, 10));
        rental.setReturnDate(LocalDate.of(2026, 1, 12));
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        when(paymentRepository.existsByRentalIdAndStatus(1L, PaymentStatus.PENDING)).thenReturn(true);

        assertRse(HttpStatus.CONFLICT, () -> paymentService.createPayment(req));

        verify(paymentRepository).existsByRentalIdAndStatus(1L, PaymentStatus.PENDING);
        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(stripeService, paymentMapper);
    }

    @Test
    @DisplayName("createPayment: when returnDate not after rentalDate -> BAD_REQUEST")
    void createPayment_whenDaysLessThan1_throwBadRequest() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Car car = new Car();
        car.setDailyFee(BigDecimal.valueOf(10));

        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(currentUser);
        rental.setCar(car);
        rental.setRentalDate(LocalDate.of(2026, 1, 10));
        rental.setReturnDate(LocalDate.of(2026, 1, 10)); // same day => days = 0
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        when(paymentRepository.existsByRentalIdAndStatus(1L, PaymentStatus.PENDING)).thenReturn(false);

        assertRse(HttpStatus.BAD_REQUEST, () -> paymentService.createPayment(req));

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(stripeService, paymentMapper);
    }

    @Test
    @DisplayName("createPayment: success -> creates PENDING payment, creates Stripe session, saves session fields, returns dto")
    void createPayment_success_createsStripeSession_andReturnsDto() throws Exception {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Car car = new Car();
        car.setDailyFee(BigDecimal.valueOf(44));

        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(currentUser);
        rental.setCar(car);
        rental.setRentalDate(LocalDate.of(2026, 1, 10));
        rental.setReturnDate(LocalDate.of(2026, 1, 14)); // 4 days
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        when(paymentRepository.existsByRentalIdAndStatus(1L, PaymentStatus.PENDING)).thenReturn(false);

        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            if (p.getId() == null) {
                p.setId(100L);
            }
            return p;
        });

        Session session = mock(Session.class);
        when(session.getId()).thenReturn("sess_123");
        when(session.getUrl()).thenReturn("https://stripe.test/checkout");
        when(stripeService.createCheckoutSession(eq(100L), any(BigDecimal.class))).thenReturn(session);

        PaymentDto expectedDto = new PaymentDto();
        expectedDto.setId(100L);
        when(paymentMapper.toDto(any(Payment.class))).thenReturn(expectedDto);

        PaymentDto actual = paymentService.createPayment(req);

        assertNotNull(actual);
        assertEquals(100L, actual.getId());

        verify(paymentRepository, atLeastOnce()).save(argThat(p ->
                p.getStatus() == PaymentStatus.PENDING
                        && p.getRental() != null
                        && p.getRental().getId().equals(1L)
                        && p.getAmount() != null
                        && p.getAmount().compareTo(new BigDecimal("176.00")) == 0
        ));


        verify(stripeService).createCheckoutSession(eq(100L), eq(new BigDecimal("176.00")));
        verify(paymentRepository, atLeast(2)).save(any(Payment.class));
        verify(paymentMapper).toDto(any(Payment.class));
    }

    @Test
    @DisplayName("createPayment: when Stripe throws -> BAD_GATEWAY")
    void createPayment_whenStripeThrows_throwBadGateway() throws Exception {
        auth("customer@test.com", "ROLE_CUSTOMER");

        PaymentRequestDto req = new PaymentRequestDto();
        req.setRentalId(1L);

        User currentUser = new User();
        currentUser.setId(7L);
        currentUser.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(currentUser));

        Car car = new Car();
        car.setDailyFee(BigDecimal.valueOf(44));

        Rental rental = new Rental();
        rental.setId(1L);
        rental.setUser(currentUser);
        rental.setCar(car);
        rental.setRentalDate(LocalDate.of(2026, 1, 10));
        rental.setReturnDate(LocalDate.of(2026, 1, 14));
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(rental));

        when(paymentRepository.existsByRentalIdAndStatus(1L, PaymentStatus.PENDING)).thenReturn(false);

        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            if (p.getId() == null) p.setId(100L);
            return p;
        });

        StripeException stripeEx = mock(StripeException.class);
        when(stripeEx.getMessage()).thenReturn("Stripe down");
        when(stripeService.createCheckoutSession(eq(100L), any(BigDecimal.class))).thenThrow(stripeEx);

        assertRse(HttpStatus.BAD_GATEWAY, () -> paymentService.createPayment(req));

        verify(paymentMapper, never()).toDto(any(Payment.class));
    }


    @Test
    @DisplayName("getAll: manager gets all payments page")
    void getAll_whenManager_returnsAll() {
        auth("manager@test.com", "ROLE_MANAGER");

        User manager = new User();
        manager.setId(1L);
        manager.setEmail("manager@test.com");
        when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(manager));

        Payment p1 = new Payment(); p1.setId(1L);
        Payment p2 = new Payment(); p2.setId(2L);
        Pageable pageable = PageRequest.of(0, 10);

        when(paymentRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(p1, p2), pageable, 2));
        when(paymentMapper.toDto(p1)).thenReturn(new PaymentDto());
        when(paymentMapper.toDto(p2)).thenReturn(new PaymentDto());

        Page<PaymentDto> page = paymentService.getAll(pageable);

        assertEquals(2, page.getTotalElements());
        verify(paymentRepository).findAll(pageable);
        verify(paymentRepository, never()).findAllByRentalUserId(anyLong(), any(Pageable.class));
    }

    @Test
    @DisplayName("getAll: customer gets only own payments page")
    void getAll_whenCustomer_returnsOnlyOwn() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        Payment p1 = new Payment(); p1.setId(1L);
        Pageable pageable = PageRequest.of(0, 10);

        when(paymentRepository.findAllByRentalUserId(7L, pageable))
                .thenReturn(new PageImpl<>(List.of(p1), pageable, 1));
        when(paymentMapper.toDto(p1)).thenReturn(new PaymentDto());

        Page<PaymentDto> page = paymentService.getAll(pageable);

        assertEquals(1, page.getTotalElements());
        verify(paymentRepository).findAllByRentalUserId(7L, pageable);
        verify(paymentRepository, never()).findAll(any(Pageable.class));
    }


    @Test
    @DisplayName("getById: manager can get any payment by id")
    void getById_whenManager_returnsPayment() {
        auth("manager@test.com", "ROLE_MANAGER");

        User manager = new User();
        manager.setId(1L);
        manager.setEmail("manager@test.com");
        when(userRepository.findByEmail("manager@test.com")).thenReturn(Optional.of(manager));

        Payment payment = new Payment();
        payment.setId(10L);

        when(paymentRepository.findById(10L)).thenReturn(Optional.of(payment));

        PaymentDto dto = new PaymentDto();
        dto.setId(10L);
        when(paymentMapper.toDto(payment)).thenReturn(dto);

        PaymentDto actual = paymentService.getById(10L);

        assertEquals(10L, actual.getId());
        verify(paymentRepository).findById(10L);
        verify(paymentRepository, never()).findByIdAndRentalUserId(anyLong(), anyLong());
    }

    @Test
    @DisplayName("getById: customer gets payment only if belongs to them")
    void getById_whenCustomer_returnsOnlyOwnPayment() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        Payment payment = new Payment();
        payment.setId(10L);

        when(paymentRepository.findByIdAndRentalUserId(10L, 7L)).thenReturn(Optional.of(payment));

        PaymentDto dto = new PaymentDto();
        dto.setId(10L);
        when(paymentMapper.toDto(payment)).thenReturn(dto);

        PaymentDto actual = paymentService.getById(10L);

        assertEquals(10L, actual.getId());
        verify(paymentRepository).findByIdAndRentalUserId(10L, 7L);
        verify(paymentRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("getById: customer cannot get чужой payment -> NOT_FOUND")
    void getById_whenCustomerNotOwner_throwNotFound() {
        auth("customer@test.com", "ROLE_CUSTOMER");

        User user = new User();
        user.setId(7L);
        user.setEmail("customer@test.com");
        when(userRepository.findByEmail("customer@test.com")).thenReturn(Optional.of(user));

        when(paymentRepository.findByIdAndRentalUserId(10L, 7L)).thenReturn(Optional.empty());

        assertRse(HttpStatus.NOT_FOUND, () -> paymentService.getById(10L));

        verify(paymentMapper, never()).toDto(any(Payment.class));
        verify(paymentRepository, never()).findById(10L);
    }


    @Test
    @DisplayName("markSuccessBySessionId: blank sessionId -> BAD_REQUEST")
    void markSuccessBySessionId_whenBlank_throwBadRequest() {
        assertRse(HttpStatus.BAD_REQUEST, () -> paymentService.markSuccessBySessionId(" "));
        verifyNoInteractions(paymentRepository, paymentMapper);
    }

    @Test
    @DisplayName("markSuccessBySessionId: when payment not found -> NOT_FOUND")
    void markSuccessBySessionId_whenNotFound_throwNotFound() {
        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.empty());

        assertRse(HttpStatus.NOT_FOUND, () -> paymentService.markSuccessBySessionId("sess"));

        verify(paymentRepository).findBySessionId("sess");
        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(paymentMapper);
    }

    @Test
    @DisplayName("markSuccessBySessionId: when status not PENDING -> CONFLICT")
    void markSuccessBySessionId_whenNotPending_throwConflict() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus(PaymentStatus.PAID);

        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.of(payment));

        assertRse(HttpStatus.CONFLICT, () -> paymentService.markSuccessBySessionId("sess"));

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(paymentMapper);
    }

    @Test
    @DisplayName("markSuccessBySessionId: success -> status becomes PAID and dto returned")
    void markSuccessBySessionId_success_marksPaid() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentDto dto = new PaymentDto();
        dto.setId(1L);
        when(paymentMapper.toDto(payment)).thenReturn(dto);

        PaymentDto actual = paymentService.markSuccessBySessionId("sess");

        assertEquals(1L, actual.getId());
        assertEquals(PaymentStatus.PAID, payment.getStatus());
        verify(paymentRepository).save(payment);
        verify(paymentMapper).toDto(payment);
    }


    @Test
    @DisplayName("markCancelBySessionId: blank sessionId -> BAD_REQUEST")
    void markCancelBySessionId_whenBlank_throwBadRequest() {
        assertRse(HttpStatus.BAD_REQUEST, () -> paymentService.markCancelBySessionId(""));
        verifyNoInteractions(paymentRepository, paymentMapper);
    }

    @Test
    @DisplayName("markCancelBySessionId: when payment not found -> NOT_FOUND")
    void markCancelBySessionId_whenNotFound_throwNotFound() {
        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.empty());

        assertRse(HttpStatus.NOT_FOUND, () -> paymentService.markCancelBySessionId("sess"));

        verify(paymentRepository).findBySessionId("sess");
        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(paymentMapper);
    }

    @Test
    @DisplayName("markCancelBySessionId: when status not PENDING -> CONFLICT")
    void markCancelBySessionId_whenNotPending_throwConflict() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus(PaymentStatus.PAID);

        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.of(payment));

        assertRse(HttpStatus.CONFLICT, () -> paymentService.markCancelBySessionId("sess"));

        verify(paymentRepository, never()).save(any(Payment.class));
        verifyNoInteractions(paymentMapper);
    }

    @Test
    @DisplayName("markCancelBySessionId: success -> status becomes CANCELED and dto returned")
    void markCancelBySessionId_success_marksCanceled() {
        Payment payment = new Payment();
        payment.setId(1L);
        payment.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.findBySessionId("sess")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(payment)).thenReturn(payment);

        PaymentDto dto = new PaymentDto();
        dto.setId(1L);
        when(paymentMapper.toDto(payment)).thenReturn(dto);

        PaymentDto actual = paymentService.markCancelBySessionId("sess");

        assertEquals(1L, actual.getId());
        assertEquals(PaymentStatus.CANCELED, payment.getStatus());
        verify(paymentRepository).save(payment);
        verify(paymentMapper).toDto(payment);
    }
}
