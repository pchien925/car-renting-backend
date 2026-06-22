package com.base.mapper;

import com.base.dto.supportRefTypeCategory.SupportRefTypeCategoryDto;
import com.base.model.SupportRefTypeCategory;
import com.base.request.supportRefTypeCategory.CreateSupportRefTypeCategoryRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SupportRefTypeCategoryMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(source = "refType.id", target = "refTypeId")
    @Mapping(source = "refType.displayName", target = "refTypeName")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToSupportRefTypeCategoryDto")
    SupportRefTypeCategoryDto fromEntityToSupportRefTypeCategoryDto(SupportRefTypeCategory supportRefTypeCategory);

    @IterableMapping(elementTargetType = SupportRefTypeCategoryDto.class, qualifiedByName = "fromEntityToSupportRefTypeCategoryDto")
    List<SupportRefTypeCategoryDto> fromEntityToSupportRefTypeCategoryDtoList(List<SupportRefTypeCategory> supportRefTypeCategories);

    @Mapping(target = "category", ignore = true)
    @Mapping(target = "refType", ignore = true)
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateRequestToEntity")
    SupportRefTypeCategory fromCreateRequestToEntity(CreateSupportRefTypeCategoryRequest request);
}