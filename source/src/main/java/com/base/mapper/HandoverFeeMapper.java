package com.base.mapper;

import com.base.dto.HandoverFeeDto;
import com.base.model.HandoverFee;
import com.base.request.handoverReport.CreateHandoverFeeRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE, uses = CategoryMapper.class)
public interface HandoverFeeMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "id", target = "id")
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "category", target = "category", qualifiedByName = "fromEntityToCategoryDto")
    @Mapping(source = "createdDate", target = "createdDate")
    @Named("fromEntityToDto")
    HandoverFeeDto fromEntityToDto(HandoverFee entity);

    @IterableMapping(elementTargetType = HandoverFeeDto.class, qualifiedByName = "fromEntityToDto")
    @Named("fromEntityToDtoList")
    List<HandoverFeeDto> fromEntityToDtoList(List<HandoverFee> entities);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "description", target = "description")
    @Named("fromCreateRequestToEntity")
    HandoverFee fromCreateRequestToEntity(CreateHandoverFeeRequest request);
}
