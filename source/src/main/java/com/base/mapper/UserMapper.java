package com.base.mapper;

import com.base.dto.user.UserDto;
import com.base.model.User;
import com.base.request.user.CreateUserRequest;
import com.base.request.user.UpdateProfileRequest;
import com.base.request.user.UpdateUserRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {RoleMapper.class, AddressMapper.class})
public interface UserMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "account.username", target = "username")
    @Mapping(source = "account.email", target = "email")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    @Mapping(source = "totalBooking", target = "totalBooking")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUserToPublicDto")
    UserDto fromUserToPublicDto(User user);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "account.username", target = "username")
    @Mapping(source = "account.email", target = "email")
    @Mapping(source = "account.isSuperAdmin", target = "isSuperAdmin")
    @Mapping(source = "account.status", target = "status")
    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    @Mapping(source = "totalBooking", target = "totalBooking")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUserToSimpleDto")
    UserDto fromUserToSimpleDto(User user);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "account.username", target = "username")
    @Mapping(source = "account.email", target = "email")
    @Mapping(source = "account.isSuperAdmin", target = "isSuperAdmin")
    @Mapping(source = "account.status", target = "status")
    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    @Mapping(source = "totalBooking", target = "totalBooking")
    @Mapping(source = "account.role", target = "role", qualifiedByName = "fromEntityToRoleDto")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUserToDto")
    UserDto fromUserToDto(User user);

    @IterableMapping(elementTargetType = UserDto.class, qualifiedByName = "fromUserToDto")
    List<UserDto> fromEntityToUserDtoList(List<User> users);

    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @Mapping(source = "kind", target = "kind")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromCreateUserToEntity")
    User fromCreateUserToEntity(CreateUserRequest request);

    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @BeanMapping(ignoreByDefault = true)
    @Named("updateEntityFromRequest")
    void updateEntityFromRequest(UpdateUserRequest request, @MappingTarget User user);

    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @BeanMapping(ignoreByDefault = true)
    @Named("updateProfileEntityFromRequest")
    void updateProfileEntityFromRequest(UpdateProfileRequest request, @MappingTarget User user);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "account.username", target = "username")
    @Mapping(source = "account.email", target = "email")
    @Mapping(source = "account.isSuperAdmin", target = "isSuperAdmin")
    @Mapping(source = "account.status", target = "status")
    @Mapping(source = "fullName", target = "fullName")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "bio", target = "bio")
    @Mapping(source = "birthday", target = "birthday")
    @Mapping(source = "avatarUrl", target = "avatarUrl")
    @Mapping(source = "gender", target = "gender")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "ratingAverage", target = "ratingAverage")
    @Mapping(source = "ratingCount", target = "ratingCount")
    @Mapping(source = "ratingDistribution", target = "ratingDistribution")
    @Mapping(source = "totalBooking", target = "totalBooking")
    @Mapping(source = "account.role", target = "role", qualifiedByName = "fromEntityToDetailRoleDto")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromUserToDetailDto")
    UserDto fromUserToDetailDto(User user);
}
