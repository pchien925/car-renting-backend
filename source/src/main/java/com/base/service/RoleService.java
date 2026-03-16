package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.role.RoleDto;
import com.base.model.criteria.RoleCriteria;
import com.base.request.role.CreateRoleRequest;
import com.base.request.role.UpdateRoleRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {
    RoleDto create(CreateRoleRequest request);

    RoleDto get(Long id);

    RoleDto update(UpdateRoleRequest request);

    void delete(Long id);

    ResponseListDto<List<RoleDto>> list(RoleCriteria criteria, Pageable pageable);

    ResponseListDto<List<RoleDto>> autoComplete(RoleCriteria criteria);
}
