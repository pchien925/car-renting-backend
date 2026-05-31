package com.base.mapper;

import com.base.dto.car.CarDto;
import com.base.model.Car;
import com.base.request.car.CreateCarRequest;
import com.base.request.car.UpdateCarRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {CarModelMapper.class, CarImageMapper.class, CarDocumentMapper.class, CarPricingMapper.class, CarFeatureMapper.class, UserMapper.class, AddressMapper.class})
public interface CarMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToListDto")
    @Mapping(source = "owner", target = "owner", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "plateNumber", target = "plateNumber")
    @Mapping(source = "color", target = "color")
    @Mapping(source = "yearProduced", target = "yearProduced")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "isDriverRent", target = "isDriverRent")
    @Mapping(source = "fuelConsumption", target = "fuelConsumption")
    @Mapping(source = "transmissionType", target = "transmissionType")
    @Mapping(source = "fuelType", target = "fuelType")
    @Mapping(source = "images", target = "images")
    @Mapping(source = "model", target = "model", qualifiedByName = "fromEntityToDetailDto")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "carPricing", target = "carPricing")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    CarDto fromEntityToListDto(Car entity);

    @IterableMapping(elementTargetType = CarDto.class, qualifiedByName = "fromEntityToListDto")
    List<CarDto> fromEntityToListDtoList(List<Car> entities);

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDetailDto")
    @Mapping(source = "model", target = "model", qualifiedByName = "fromEntityToDetailDto")
    @Mapping(source = "owner", target = "owner", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "plateNumber", target = "plateNumber")
    @Mapping(source = "color", target = "color")
    @Mapping(source = "yearProduced", target = "yearProduced")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "isDriverRent", target = "isDriverRent")
    @Mapping(source = "fuelConsumption", target = "fuelConsumption")
    @Mapping(source = "transmissionType", target = "transmissionType")
    @Mapping(source = "fuelType", target = "fuelType")
    @Mapping(source = "images", target = "images")
    @Mapping(source = "carDocuments", target = "carDocuments")
    @Mapping(source = "carPricing", target = "carPricing")
    @Mapping(source = "features", target = "features")
    @Mapping(source = "state", target = "state")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    CarDto fromEntityToDetailDto(Car entity);


     @Mapping(target = "model", ignore = true)
     @Mapping(target = "owner", ignore = true)
     @Mapping(target = "address", ignore = true)
     @Mapping(target = "carPricing", ignore = true)
     @Mapping(target = "images", ignore = true)
     @Mapping(target = "carDocuments", ignore = true)
     @Mapping(target = "features", ignore = true)
     Car fromCreateRequestToEntity(CreateCarRequest request);

     @Mapping(target = "model", ignore = true)
     @Mapping(target = "owner", ignore = true)
     @Mapping(target = "address", ignore = true)
     @Mapping(target = "carPricing", ignore = true)
     @Mapping(target = "images", ignore = true)
     @Mapping(target = "carDocuments", ignore = true)
     @Mapping(target = "features", ignore = true)
     void fromUpdateRequestToEntity(UpdateCarRequest request, @MappingTarget Car entity);
}

