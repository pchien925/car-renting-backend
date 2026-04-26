package com.base.mapper;

import com.base.dto.address.AddressDto;
import com.base.model.Address;
import com.base.request.address.CreateAddressRequest;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {AdministrativeAreaMapper.class})
public interface AddressMapper {

    @Mapping(source = "ward", target = "ward")
    @Mapping(source = "district", target = "district")
    @Mapping(source = "province", target = "province")
    AddressDto fromEntityToDto(Address entity);

    @Mapping(target = "ward", ignore = true)
    @Mapping(target = "district", ignore = true)
    @Mapping(target = "province", ignore = true)
    Address fromCreateRequestToEntity(CreateAddressRequest request);

    @Mapping(target = "ward", ignore = true)
    @Mapping(target = "district", ignore = true)
    @Mapping(target = "province", ignore = true)
    void updateEntityFromCreateRequest(CreateAddressRequest request, @MappingTarget Address entity);
}

