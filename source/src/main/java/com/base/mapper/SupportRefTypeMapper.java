package com.base.mapper;

import com.base.dto.supportRefType.SupportRefTypeDto;
import com.base.model.SupportRefType;
import com.base.request.supportRefType.CreateSupportRefTypeRequest;
import com.base.request.supportRefType.UpdateSupportRefTypeRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SupportRefTypeMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "displayName", target = "displayName")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToSimpleSupportRefTypeDto")
    SupportRefTypeDto fromEntityToSimpleSupportRefTypeDto(SupportRefType supportRefType);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "entityName", target = "entityName")
    @Mapping(source = "displayName", target = "displayName")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToSupportRefTypeDto")
    SupportRefTypeDto fromEntityToSupportRefTypeDto(SupportRefType supportRefType);

    @IterableMapping(elementTargetType = SupportRefTypeDto.class, qualifiedByName = "fromEntityToSupportRefTypeDto")
    List<SupportRefTypeDto> fromEntityToSupportRefTypeDtoList(List<SupportRefType> supportRefTypes);

    @Mapping(source = "entityName", target = "entityName")
    @Mapping(source = "displayName", target = "displayName")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateRequestToEntity")
    SupportRefType fromCreateRequestToEntity(CreateSupportRefTypeRequest request);

    @Mapping(source = "entityName", target = "entityName")
    @Mapping(source = "displayName", target = "displayName")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateRequestToEntity")
    void fromUpdateRequestToEntity(UpdateSupportRefTypeRequest request, @MappingTarget SupportRefType supportRefType);
}