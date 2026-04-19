package com.base.mapper;

import com.base.dto.carBrand.CarBrandDto;
import com.base.model.CarBrand;
import com.base.request.car.CreateCarBrandRequest;
import com.base.request.car.UpdateCarBrandRequest;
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
public interface CarBrandMapper {

    @Named("fromEntityToDto")
    CarBrandDto fromEntityToDto(CarBrand entity);

    @IterableMapping(elementTargetType = CarBrandDto.class, qualifiedByName = "fromEntityToDto")
    List<CarBrandDto> fromEntityToDtoList(List<CarBrand> entities);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "logoUrl", target = "logoUrl")
    @Mapping(source = "description", target = "description")
    CarBrand fromCreateRequestToEntity(CreateCarBrandRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "name", target = "name")
    @Mapping(source = "logoUrl", target = "logoUrl")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "status", target = "status")
    void fromUpdateRequestToEntity(UpdateCarBrandRequest request, @MappingTarget CarBrand entity);
}

