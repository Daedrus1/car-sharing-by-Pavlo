package carsharing.mapper;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import carsharing.dto.PaymentDto;
import carsharing.model.Payment;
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
