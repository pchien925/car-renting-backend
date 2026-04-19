package com.base.mapper;

import com.base.dto.carImage.CarImageDto;
import com.base.model.CarImage;
import com.base.request.car.CreateCarImageRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CarImageMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "id", target = "id")
    @Mapping(source = "car.id", target = "carId")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "isThumbnail", target = "isThumbnail")
    @Named("fromEntityToDto")
    CarImageDto fromEntityToDto(CarImage entity);

    @IterableMapping(elementTargetType = CarImageDto.class, qualifiedByName = "fromEntityToDto")
    List<CarImageDto> fromEntityToDtoList(List<CarImage> entities);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "image", target = "imageUrl")
    @Mapping(source = "isThumbnail", target = "isThumbnail")
    @Named("fromCreateRequestToEntity")
    CarImage fromCreateRequestToEntity(CreateCarImageRequest request);

    @IterableMapping(elementTargetType = CarImage.class, qualifiedByName = "fromCreateRequestToEntity")
    List<CarImage> fromCreateRequestToEntityList(List<CreateCarImageRequest> requests);
}

