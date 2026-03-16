package com.base.mapper;

import com.base.dto.location.LocationDto;
import com.base.dto.permission.PermissionDto;
import com.base.model.Location;
import com.base.model.Permission;
import com.base.request.location.CreateLocationRequest;
import com.base.request.location.UpdateLocationRequest;
import com.base.request.permission.CreatePermissionRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LocationMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "postalCode", target = "postalCode")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToLocationDto")
    LocationDto fromEntityToLocationDto(Location location);

    @IterableMapping(elementTargetType = LocationDto.class, qualifiedByName = "fromEntityToLocationDto")
    List<LocationDto> fromEntityToLocationDtoList(List<Location> locations);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "postalCode", target = "postalCode")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateLocationRequestToEntity")
    Location fromCreateLocationRequestToEntity(CreateLocationRequest request);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "postalCode", target = "postalCode")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUpdateLocationRequestToEntity")
    void fromUpdateLocationRequestToEntity(UpdateLocationRequest request, @MappingTarget Location location);
}
