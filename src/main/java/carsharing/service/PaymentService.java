package carsharing.service;

import carsharing.dto.PaymentDto;
import carsharing.dto.PaymentRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {
    PaymentDto createPayment(PaymentRequestDto paymentRequestDto);
    Page<PaymentDto> getAll(Pageable pageable);
    PaymentDto getById(Long id);
    PaymentDto markSuccessBySessionId(String sessionId);
    PaymentDto markCancelBySessionId(String sessionId);

}
