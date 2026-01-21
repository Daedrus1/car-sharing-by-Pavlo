package carsharing.mapper;

import carsharing.dto.CarDto;
import carsharing.dto.CarRequestDto;
import carsharing.model.Car;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CarMapper {

    CarDto toDto(Car car);

    Car toEntity(CarRequestDto requestDto);

    void updateEntityFromDto(CarRequestDto requestDto, @MappingTarget Car car);
}
