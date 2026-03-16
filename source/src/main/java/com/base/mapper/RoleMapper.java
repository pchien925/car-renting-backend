package com.base.mapper;

import com.base.dto.role.RoleDto;
import com.base.model.Role;
import com.base.request.role.CreateRoleRequest;
import com.base.request.role.UpdateRoleRequest;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {PermissionMapper.class})
public interface RoleMapper {
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "isSystemRole", target = "isSystemRole")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToRoleDto")
    RoleDto fromEntityToRoleDto(Role role);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "isSystemRole", target = "isSystemRole")
    @Mapping(source = "permissions", target = "permissions", qualifiedByName = "fromEntityToPermissionDto")
    @BeanMapping(ignoreByDefault = true)
    @Named("fromEntityToDetailRoleDto")
    RoleDto fromEntityToDetailRoleDto(Role role);

    @IterableMapping(elementTargetType = RoleDto.class, qualifiedByName = "fromEntityToRoleDto")
    List<RoleDto> fromEntitiesToRoleDtoList(List<Role> groups);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "kind", target = "kind")
    @Mapping(source = "description", target = "description")
    @BeanMapping(ignoreByDefault = true)
    Role fromCreateRoleRequestToRole(CreateRoleRequest createRoleRequest);

    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "status", target = "status")
    @BeanMapping(ignoreByDefault = true)
    void fromUpdateRoleRequestToRole(UpdateRoleRequest updateRoleRequest, @MappingTarget Role role);
}
