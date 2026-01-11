package mate.academy.pavlocarsharingservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Data;

@Data
public class PaymentDto {
    private Long id;
    private String status;
    private String type;
    private Long rentalId;
    private BigDecimal amount;
    private String sessionUrl;
    private String sessionId;
    private Instant createdAt;
}
