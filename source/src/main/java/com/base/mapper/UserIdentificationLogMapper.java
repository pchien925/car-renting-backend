package com.base.mapper;

import com.base.dto.userIdentificationLog.UserIdentificationLogDto;
import com.base.model.UserIdentificationLog;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class})
public interface UserIdentificationLogMapper {

    @Mapping(source = "userIdentification.id", target = "licenseId")
    @Mapping(source = "changeBy", target = "changeBy", qualifiedByName = "fromUserToSimpleDto")
    @Named("fromEntityToDto")
    UserIdentificationLogDto fromEntityToDto(UserIdentificationLog entity);

    @IterableMapping(elementTargetType = UserIdentificationLogDto.class, qualifiedByName = "fromEntityToDto")
    List<UserIdentificationLogDto> fromEntityToDtoList(List<UserIdentificationLog> entities);
}

