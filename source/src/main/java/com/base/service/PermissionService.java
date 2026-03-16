package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.permission.PermissionDto;

import java.util.List;

public interface PermissionService {
    ResponseListDto<List<PermissionDto>> list();
}
