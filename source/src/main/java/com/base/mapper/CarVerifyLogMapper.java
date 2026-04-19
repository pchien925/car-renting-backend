package com.base.mapper;

import com.base.dto.carVerifyLog.CarVerifyLogDto;
import com.base.model.CarVerifyLog;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class})
@SuppressWarnings("unused")
public interface CarVerifyLogMapper {

    @Mapping(source = "car.id", target = "carId")
    @Mapping(source = "changeBy", target = "changeBy", qualifiedByName = "fromUserToSimpleDto")
    @Named("fromEntityToDto")
    CarVerifyLogDto fromEntityToDto(CarVerifyLog entity);

    @IterableMapping(elementTargetType = CarVerifyLogDto.class, qualifiedByName = "fromEntityToDto")
    List<CarVerifyLogDto> fromEntityToDtoList(List<CarVerifyLog> entities);
}

