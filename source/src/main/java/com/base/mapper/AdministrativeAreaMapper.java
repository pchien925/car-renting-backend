package com.base.mapper;

import com.base.dto.administrativeArea.AdministrativeAreaDto;
import com.base.model.AdministrativeArea;
import com.base.request.administrativeArea.CreateAdministrativeAreaRequest;
import com.base.request.administrativeArea.UpdateAdministrativeAreaRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AdministrativeAreaMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "postalCode", target = "postalCode")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToAdministrativeAreaDto")
    AdministrativeAreaDto fromEntityToAdministrativeAreaDto(AdministrativeArea administrativeArea);

    @IterableMapping(elementTargetType = AdministrativeAreaDto.class, qualifiedByName = "fromEntityToAdministrativeAreaDto")
    List<AdministrativeAreaDto> fromEntityToAdministrativeAreaDtoList(List<AdministrativeArea> administrativeAreas);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "postalCode", target = "postalCode")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateAdministrativeAreaRequestToEntity")
    AdministrativeArea fromCreateAdministrativeAreaRequestToEntity(CreateAdministrativeAreaRequest request);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "postalCode", target = "postalCode")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateAdministrativeAreaRequestToEntity")
    void fromUpdateAdministrativeAreaRequestToEntity(UpdateAdministrativeAreaRequest request, @MappingTarget AdministrativeArea administrativeArea);
}
