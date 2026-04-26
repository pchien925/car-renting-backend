package com.base.mapper;

import com.base.dto.carPricing.CarPricingDto;
import com.base.model.CarPricing;
import com.base.request.car.CreateCarPricingForCarRequest;
import com.base.request.car.CreateCarPricingRequest;
import com.base.request.car.UpdateCarPricingRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CarPricingMapper {

    @Named("fromEntityToDto")
    CarPricingDto fromEntityToDto(CarPricing entity);

    @IterableMapping(elementTargetType = CarPricingDto.class, qualifiedByName = "fromEntityToDto")
    List<CarPricingDto> fromEntityToDtoList(List<CarPricing> entities);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "dailyRate", target = "dailyRate")
    @Mapping(source = "weekendRate", target = "weekendRate")
    @Mapping(source = "securityDeposit", target = "securityDeposit")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "isDefault", target = "isDefault")
    @Named("fromCreateForCarRequestToEntity")
    CarPricing fromCreateForCarRequestToEntity(CreateCarPricingForCarRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "dailyRate", target = "dailyRate")
    @Mapping(source = "weekendRate", target = "weekendRate")
    @Mapping(source = "securityDeposit", target = "securityDeposit")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "isDefault", target = "isDefault")
    @Mapping(target = "car", ignore = true)
    CarPricing fromCreateApiRequestToEntity(CreateCarPricingRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "dailyRate", target = "dailyRate")
    @Mapping(source = "weekendRate", target = "weekendRate")
    @Mapping(source = "securityDeposit", target = "securityDeposit")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "isDefault", target = "isDefault")
    @Mapping(source = "status", target = "status")
    @Mapping(target = "car", ignore = true)
    void fromUpdateApiRequestToEntity(UpdateCarPricingRequest request, @MappingTarget CarPricing entity);
}

