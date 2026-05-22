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

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CarImageMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "id", target = "id")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "isThumbnail", target = "isThumbnail")
    @Mapping(source = "ordering", target = "ordering")
    @Named("fromEntityToDto")
    CarImageDto fromEntityToDto(CarImage entity);

    @IterableMapping(elementTargetType = CarImageDto.class, qualifiedByName = "fromEntityToDto")
    default List<CarImageDto> fromEntityToDtoList(List<CarImage> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .sorted(Comparator
                        .comparing((CarImage image) -> !Boolean.TRUE.equals(image.getIsThumbnail()))
                        .thenComparing(CarImage::getOrdering, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(CarImage::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::fromEntityToDto)
                .toList();
    }

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "isThumbnail", target = "isThumbnail")
    @Mapping(source = "ordering", target = "ordering")
    @Named("fromCreateRequestToEntity")
    CarImage fromCreateRequestToEntity(CreateCarImageRequest request);

    @IterableMapping(elementTargetType = CarImage.class, qualifiedByName = "fromCreateRequestToEntity")
    List<CarImage> fromCreateRequestToEntityList(List<CreateCarImageRequest> requests);
}

