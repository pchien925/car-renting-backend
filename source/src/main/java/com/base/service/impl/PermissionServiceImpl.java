package com.base.service.impl;

import com.base.dto.ResponseListDto;
import com.base.dto.permission.PermissionDto;
import com.base.mapper.PermissionMapper;
import com.base.model.Permission;
import com.base.repository.PermissionRepository;
import com.base.service.ABasicService;
import com.base.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ABasicService implements PermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Override
    public ResponseListDto<List<PermissionDto>> list() {
        Page<Permission> permissions = permissionRepository.findAll(PageRequest.of(0, 1000));

        return ResponseListDto.<List<PermissionDto>>builder()
                .content(permissionMapper.fromEntityToPermissionDtoList(permissions.getContent()))
                .totalElements(permissions.getTotalElements())
                .totalPages(permissions.getTotalPages())
                .build();
    }
}
