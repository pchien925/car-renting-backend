package com.base.mapper;

import com.base.dto.userFavoriteCar.UserFavoriteCarDto;
import com.base.model.UserFavoriteCar;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {UserMapper.class, CarMapper.class})
public interface UserFavoriteCarMapper {

    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDto")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "user", target = "user", qualifiedByName = "fromUserToSimpleDto")
    @Mapping(source = "car", target = "car", qualifiedByName = "fromEntityToListDto")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "createdDate", target = "createdDate")
    UserFavoriteCarDto fromEntityToDto(UserFavoriteCar entity);

    @IterableMapping(elementTargetType = UserFavoriteCarDto.class, qualifiedByName = "fromEntityToDto")
    List<UserFavoriteCarDto> fromEntityToDtoList(List<UserFavoriteCar> entities);
}
