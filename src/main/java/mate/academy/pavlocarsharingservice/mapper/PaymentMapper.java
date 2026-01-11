package mate.academy.pavlocarsharingservice.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "rentalId", source = "rental.id")
    PaymentDto toDto(Payment payment);

    default Instant map(LocalDateTime value) {
        return value == null
                ? null
                : value.atZone(ZoneId.systemDefault()).toInstant();
    }
}
