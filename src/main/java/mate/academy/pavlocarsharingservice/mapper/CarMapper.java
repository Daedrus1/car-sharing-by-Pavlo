package mate.academy.pavlocarsharingservice.mapper;

import mate.academy.pavlocarsharingservice.dto.CarDto;
import mate.academy.pavlocarsharingservice.dto.CarRequestDto;
import mate.academy.pavlocarsharingservice.model.Car;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CarMapper {

    CarDto toDto(Car car);

    Car toEntity(CarRequestDto requestDto);

    void updateEntityFromDto(CarRequestDto requestDto, @MappingTarget Car car);
}
