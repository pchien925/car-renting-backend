package com.base.mapper;

import com.base.dto.userIdentification.UserIdentificationDto;
import com.base.model.UserIdentification;
import com.base.request.userIdentification.CreateUserIdentificationRequest;
import com.base.request.userIdentification.UpdateUserIdentificationRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserIdentificationMapper {

    @Mapping(source = "verifiedBy.id", target = "verifiedById")
    @Mapping(source = "user.id", target = "userId")
    @Named("fromEntityToDto")
    UserIdentificationDto fromEntityToDto(UserIdentification entity);

    @IterableMapping(elementTargetType = UserIdentificationDto.class, qualifiedByName = "fromEntityToDto")
    List<UserIdentificationDto> fromEntityToDtoList(List<UserIdentification> entities);

    @Mapping(target = "verifiedBy", ignore = true)
    @Mapping(target = "user", ignore = true)
    UserIdentification fromCreateRequestToEntity(CreateUserIdentificationRequest request);

    @Mapping(target = "verifiedBy", ignore = true)
    @Mapping(target = "user", ignore = true)
    void fromUpdateRequestToEntity(UpdateUserIdentificationRequest request, @MappingTarget UserIdentification entity);
}

