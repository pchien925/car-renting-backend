package com.base.mapper;

import com.base.dto.HandoverImageDto;
import com.base.model.HandoverImage;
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
public interface HandoverImageMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(source = "description", target = "description")
    @Mapping(source = "imageUrl", target = "imageUrl")
    @Named("fromEntityToDto")
    HandoverImageDto fromEntityToDto(HandoverImage entity);

    @IterableMapping(elementTargetType = HandoverImageDto.class, qualifiedByName = "fromEntityToDto")
    @Named("fromEntityToDtoList")
    List<HandoverImageDto> fromEntityToDtoList(List<HandoverImage> entities);
}