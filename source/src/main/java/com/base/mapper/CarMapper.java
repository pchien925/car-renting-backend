package com.base.mapper;

import com.base.dto.car.CarDto;
import com.base.model.Car;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CarMapper {

    @Mapping(source = "model.id", target = "modelId")
    @Mapping(source = "owner.id", target = "ownerId")
    @Named("fromEntityToDto")
    CarDto fromEntityToDto(Car entity);

    @IterableMapping(elementTargetType = CarDto.class, qualifiedByName = "fromEntityToDto")
    List<CarDto> fromEntityToDtoList(List<Car> entities);
}

