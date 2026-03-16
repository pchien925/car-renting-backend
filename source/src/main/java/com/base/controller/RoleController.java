package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.role.RoleDto;
import com.base.model.criteria.RoleCriteria;
import com.base.request.role.CreateRoleRequest;
import com.base.request.role.UpdateRoleRequest;
import com.base.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/role")
public class RoleController extends ABasicController {
    private final RoleService roleService;

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ROL_V')")
    public ApiResponse<RoleDto> list(@PathVariable("id") Long id) {
        RoleDto roleDto = roleService.get(id);
        return makeSuccessResponse(roleDto, "Get detail role successfully");
    }
    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ROL_L')")
    public ApiResponse<ResponseListDto<List<RoleDto>>> list(RoleCriteria criteria, Pageable pageable) {
        ResponseListDto<List<RoleDto>> listDto = roleService.list(criteria, pageable);
        return makeSuccessResponse(listDto, "Get list role successfully");
    }

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ROL_C')")
    public ApiResponse<RoleDto> create(@Valid @RequestBody CreateRoleRequest request) {
        RoleDto roleDto = roleService.create(request);
        return makeSuccessResponse(roleDto, "Create role successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ROL_U')")
    public ApiResponse<RoleDto> update(@Valid @RequestBody UpdateRoleRequest request) {
        RoleDto roleDto = roleService.update(request);
        return makeSuccessResponse(roleDto, "Update role successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ROL_D')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        roleService.delete(id);
        return makeSuccessResponse("Delete role successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<RoleDto>>> autoComplete(RoleCriteria criteria) {
        ResponseListDto<List<RoleDto>> listDto = roleService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list role successfully");
    }
}
