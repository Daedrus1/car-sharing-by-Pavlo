package mate.academy.pavlocarsharingservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import mate.academy.pavlocarsharingservice.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
@Tag(name = "Payments", description = "Payment management endpoints")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Create payment")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto createPayment(@RequestBody @Valid PaymentRequestDto paymentRequestDto) {
        return paymentService.createPayment(paymentRequestDto);
    }

    @GetMapping
    @Operation(summary = "Get all payments")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public Page<PaymentDto> getAllPayments(Pageable pageable) {
        return paymentService.getAll(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get  payments by id")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public PaymentDto getPaymentById(@PathVariable Long id) {
        return paymentService.getById(id);
    }

    @GetMapping("/success")
    @Operation(summary = "Mark payment as successful")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public PaymentDto paymentSuccess(@RequestParam Long paymentId) {
        return paymentService.markSuccessByPaymentId(paymentId);
    }

    @GetMapping("/cancel")
    @Operation(summary = "Cancel payment")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public PaymentDto paymentCancel(@RequestParam Long paymentId) {
        return paymentService.markCancelByPaymentId(paymentId);
    }

}
