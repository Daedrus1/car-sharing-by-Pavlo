package mate.academy.pavlocarsharingservice.service;

import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentService {
    PaymentDto createPayment(PaymentRequestDto paymentRequestDto);
    Page<PaymentDto> getAll(Pageable pageable);
    PaymentDto getById(Long id);
    PaymentDto markSuccessBySessionId(String sessionId);
    PaymentDto markCancelBySessionId(String sessionId);

}
