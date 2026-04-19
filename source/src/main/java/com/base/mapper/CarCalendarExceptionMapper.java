package com.base.mapper;

import com.base.dto.carCalendarException.CarCalendarExceptionDto;
import com.base.model.CarCalendarException;
import com.base.request.car.CreateCarCalendarExceptionRequest;
import com.base.request.car.UpdateCarCalendarExceptionRequest;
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
public interface CarCalendarExceptionMapper {

    @Named("fromEntityToDto")
    CarCalendarExceptionDto fromEntityToDto(CarCalendarException entity);

    @IterableMapping(elementTargetType = CarCalendarExceptionDto.class, qualifiedByName = "fromEntityToDto")
    List<CarCalendarExceptionDto> fromEntityToDtoList(List<CarCalendarException> entities);

    @Mapping(target = "car", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "reason", target = "reason")
    CarCalendarException fromCreateRequestToEntity(CreateCarCalendarExceptionRequest request);

    @Mapping(target = "car", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "reason", target = "reason")
    @Mapping(source = "status", target = "status")
    void fromUpdateRequestToEntity(UpdateCarCalendarExceptionRequest request, @MappingTarget CarCalendarException entity);
}

