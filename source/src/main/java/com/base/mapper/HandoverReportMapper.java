package com.base.mapper;

import com.base.dto.HandoverReportDto;
import com.base.model.HandoverReport;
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
public interface HandoverReportMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "id", target = "id")
    @Mapping(source = "reportType", target = "reportType")
    @Mapping(source = "odometer", target = "odometer")
    @Mapping(source = "fuelLevel", target = "fuelLevel")
    @Mapping(source = "note", target = "note")
    @Mapping(source = "images", target = "images")
    @Mapping(source = "booking.id", target = "bookingId")
    @Mapping(source = "createdDate", target = "createdDate")
    HandoverReportDto fromEntityToDto(HandoverReport entity);

    @IterableMapping(elementTargetType = HandoverReportDto.class)
    List<HandoverReportDto> fromEntityToDtoList(List<HandoverReport> entities);
}

