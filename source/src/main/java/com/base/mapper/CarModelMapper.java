package com.base.mapper;

import com.base.dto.carModel.CarModelDto;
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
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CarBrandMapper.class)
public interface CarModelMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToListDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "seatCount", target = "seatCount")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "status", target = "status")
    CarModelDto fromEntityToListDto(CarModel entity);

    @IterableMapping(elementTargetType = CarModelDto.class, qualifiedByName = "fromEntityToListDto")
    List<CarModelDto> fromEntityToListDtoList(List<CarModel> entities);

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDetailDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "seatCount", target = "seatCount")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Mapping(source = "brand", target = "brand", qualifiedByName = "fromEntityToDto")
    @Mapping(source = "status", target = "status")
    CarModelDto fromEntityToDetailDto(CarModel entity);

    @IterableMapping(elementTargetType = CarModelDto.class, qualifiedByName = "fromEntityToDetailDto")
    List<CarModelDto> fromEntityToDetailDtoList(List<CarModel> entities);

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

