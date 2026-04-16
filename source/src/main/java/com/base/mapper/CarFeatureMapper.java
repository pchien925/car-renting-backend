package com.base.mapper;

import com.base.dto.carFeature.CarFeatureDto;
import com.base.model.CarFeature;
import com.base.request.car.CarFeatureCreateRequest;
import com.base.request.car.UpdateCarFeatureRequest;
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
public interface CarFeatureMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "logoUrl", target = "logoUrl")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdDate", target = "createdDate")
    @Mapping(source = "modifiedDate", target = "modifiedDate")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDto")
    CarFeatureDto fromEntityToDto(CarFeature entity);

    @IterableMapping(elementTargetType = CarFeatureDto.class, qualifiedByName = "fromEntityToDto")
    List<CarFeatureDto> fromEntityToDtoList(List<CarFeature> entities);

     @Mapping(source = "name", target = "name")
     @Mapping(source = "description", target = "description")
     @Mapping(source = "logoUrl", target = "logoUrl")
     @BeanMapping(ignoreByDefault = true)
     CarFeature fromCreateRequestToEntity(CarFeatureCreateRequest request);

     @Mapping(source = "name", target = "name")
     @Mapping(source = "description", target = "description")
     @Mapping(source = "logoUrl", target = "logoUrl")
     @Mapping(source = "status", target = "status")
     @BeanMapping(ignoreByDefault = true)
     void fromUpdateRequestToEntity(UpdateCarFeatureRequest request, @MappingTarget CarFeature entity);
}

