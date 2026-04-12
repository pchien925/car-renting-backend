package com.base.mapper;

import com.base.dto.userIdentificationLog.UserIdentificationLogDto;
import com.base.model.UserIdentificationLog;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserIdentificationLogMapper {

    @Mapping(source = "userIdentification.id", target = "licenseId")
    @Mapping(source = "changeBy.id", target = "changeById")
    @Named("fromEntityToDto")
    UserIdentificationLogDto fromEntityToDto(UserIdentificationLog entity);

    @IterableMapping(elementTargetType = UserIdentificationLogDto.class, qualifiedByName = "fromEntityToDto")
    List<UserIdentificationLogDto> fromEntityToDtoList(List<UserIdentificationLog> entities);
}

