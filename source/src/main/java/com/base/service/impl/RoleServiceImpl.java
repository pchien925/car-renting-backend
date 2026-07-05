package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.role.RoleDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.mapper.RoleMapper;
import com.base.model.Permission;
import com.base.model.Role;
import com.base.model.criteria.RoleCriteria;
import com.base.repository.AccountRepository;
import com.base.repository.PermissionRepository;
import com.base.repository.RoleRepository;
import com.base.request.role.CreateRoleRequest;
import com.base.request.role.UpdateRoleRequest;
import com.base.service.ABasicService;
import com.base.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ABasicService implements RoleService {
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final PermissionRepository permissionRepository;
    private final AccountRepository accountRepository;

    @Transactional
    @Override
    public RoleDto create(CreateRoleRequest request) {
        if (!isSuperAdmin()){
            throw new BadRequestException(ErrorCode.GENERAL_ERROR_NOT_HAS_PERMISSION, "You are not allowed to perform this operation");
        }

        if (roleRepository.existsByName(request.getName())){
            throw new BadRequestException(ErrorCode.ROLE_ERROR_EXIST, "Role already exists");
        }

        Role role = roleMapper.fromCreateRoleRequestToRole(request);
        role.setIsSystemRole(false);
        List<Permission> permissions = new ArrayList<>();
        for(int i=0;i< request.getPermissions().length;i++){
            permissionRepository.findById(request.getPermissions()[i]).ifPresent(permissions::add);
        }
        role.setStatus(BaseConstant.STATUS_ACTIVE);
        role.setPermissions(permissions);

        return roleMapper.fromEntityToRoleDto(roleRepository.save(role));
    }

    @Override
    public RoleDto get(Long id){
        Role role = roleRepository.findById(id).orElseThrow(
                () -> new BadRequestException(ErrorCode.ROLE_ERROR_NOT_FOUND, "Role not found")
        );

        return roleMapper.fromEntityToDetailRoleDto(role);
    }

    @Transactional
    @Override
    public RoleDto update(UpdateRoleRequest request){
        if (!isSuperAdmin()){
            throw new BadRequestException(ErrorCode.GENERAL_ERROR_NOT_HAS_PERMISSION, "You are not allowed to perform this operation");
        }

        Role role = roleRepository.findById(request.getId()).orElseThrow(
                () -> new BadRequestException(ErrorCode.ROLE_ERROR_NOT_FOUND, "Role not found")
        );

        if (!Objects.equals(role.getName(), request.getName()) && roleRepository.existsByName(request.getName())){
            throw new BadRequestException(ErrorCode.ROLE_ERROR_EXIST, "Role already exists");
        }

        roleMapper.fromUpdateRoleRequestToRole(request, role);

        List<Permission> permissions = new ArrayList<>();
        for(int i=0;i< request.getPermissions().length;i++){
            permissionRepository.findById(request.getPermissions()[i]).ifPresent(permissions::add);
        }
        role.setPermissions(permissions);

        return roleMapper.fromEntityToRoleDto(roleRepository.save(role));
    }

    @Transactional
    @Override
    public void delete(Long id) {
        if (!isSuperAdmin()){
            throw new BadRequestException(ErrorCode.GENERAL_ERROR_NOT_HAS_PERMISSION, "You are not allowed to perform this operation");
        }

        Role role = roleRepository.findById(id).orElseThrow(
                () -> new BadRequestException(ErrorCode.ROLE_ERROR_NOT_FOUND, "Role not found")
        );

        if (Boolean.TRUE.equals(role.getIsSystemRole())) {
            throw new BadRequestException(ErrorCode.ROLE_ERROR_NOT_ALLOW_DELETE_SYSTEM_ROLE, "Role is not allowed to delete ");
        }

        if (accountRepository.existsByRoleId(role.getId())) {
            throw new BadRequestException(ErrorCode.ROLE_ERROR_EXISTED_ACCOUNT, "[Role] account existed");
        }

        role.getPermissions().clear();
        roleRepository.delete(role);
    }

    @Override
    public ResponseListDto<List<RoleDto>> list(RoleCriteria criteria, Pageable pageable){
        Page<Role> roles = roleRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<RoleDto>>builder()
                .content(roleMapper.fromEntitiesToRoleDtoList(roles.getContent()))
                .totalElements(roles.getTotalElements())
                .totalPages(roles.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<RoleDto>> autoComplete(RoleCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<Role> roles = roleRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<RoleDto>>builder()
                .content(roleMapper.fromEntitiesToRoleDtoList(roles.getContent()))
                .totalElements(roles.getTotalElements())
                .totalPages(roles.getTotalPages())
                .build();
    }
}
