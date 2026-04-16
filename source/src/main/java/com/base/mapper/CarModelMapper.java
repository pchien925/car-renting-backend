package com.base.mapper;

import com.base.dto.car.CarModelDto;
import com.base.model.CarModel;
import com.base.request.car.CreateCarModelRequest;
import com.base.request.car.UpdateCarModelRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CarModelMapper {

    @Mapping(source = "brand.id", target = "brandId")
    @Named("fromEntityToDto")
    CarModelDto fromEntityToDto(CarModel entity);

    @IterableMapping(elementTargetType = CarModelDto.class, qualifiedByName = "fromEntityToDto")
    List<CarModelDto> fromEntityToDtoList(List<CarModel> entities);

    @Mapping(target = "brand", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "seatCount", target = "seatCount")
    @Mapping(source = "imageUrl", target = "imageUrl")
    CarModel fromCreateRequestToEntity(CreateCarModelRequest request);

    @Mapping(target = "brand", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "seatCount", target = "seatCount")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "status", target = "status")
    void fromUpdateRequestToEntity(UpdateCarModelRequest request, @MappingTarget CarModel entity);
}

