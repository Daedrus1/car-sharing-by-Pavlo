package mate.academy.pavlocarsharingservice.mapper;

import mate.academy.pavlocarsharingservice.dto.PaymentDto;
import mate.academy.pavlocarsharingservice.dto.PaymentRequestDto;
import mate.academy.pavlocarsharingservice.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "rentalId", source = "rental.id")
    PaymentDto toDto(Payment payment);
}
