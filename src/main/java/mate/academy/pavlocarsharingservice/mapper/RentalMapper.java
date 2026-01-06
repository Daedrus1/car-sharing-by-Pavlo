package mate.academy.pavlocarsharingservice.mapper;

import java.util.List;
import mate.academy.pavlocarsharingservice.dto.RentalDto;
import mate.academy.pavlocarsharingservice.model.Rental;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RentalMapper {

    @Mapping(target = "carId", source = "car.id")
    @Mapping(target = "carBrand", source = "car.brand")
    @Mapping(target = "carModel", source = "car.model")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userEmail", source = "user.email")
    RentalDto toDto(Rental rental);

    List<RentalDto> toDtoList(List<Rental> rentals);
}
