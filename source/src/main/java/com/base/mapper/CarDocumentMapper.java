package com.base.mapper;

import com.base.dto.carDocument.CarDocumentDto;
import com.base.model.CarDocument;
import com.base.request.car.CreateCarDocumentRequest;
import com.base.request.car.UpdateCarDocumentRequest;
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
public interface CarDocumentMapper {

    @Mapping(source = "car.id", target = "carId")
    @Named("fromEntityToDto")
    CarDocumentDto fromEntityToDto(CarDocument entity);

    @IterableMapping(elementTargetType = CarDocumentDto.class, qualifiedByName = "fromEntityToDto")
    List<CarDocumentDto> fromEntityToDtoList(List<CarDocument> entities);

    @Mapping(target = "car", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "imageFront", target = "imageFront")
    @Mapping(source = "imageBack", target = "imageBack")
    @Mapping(source = "expiryDate", target = "expiryDate")
    @Mapping(source = "type", target = "type")
    CarDocument fromCreateRequestToEntity(CreateCarDocumentRequest request);


    @Mapping(target = "car", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "imageFront", target = "imageFront")
    @Mapping(source = "imageBack", target = "imageBack")
    @Mapping(source = "expiryDate", target = "expiryDate")
    @Mapping(source = "type", target = "type")
    void fromUpdateRequestToEntity(UpdateCarDocumentRequest request, @MappingTarget CarDocument entity);
}

