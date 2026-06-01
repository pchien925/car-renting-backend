package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.user.UserDto;
import com.base.model.criteria.UserCriteria;
import com.base.request.user.CreateUserRequest;
import com.base.request.user.UpdateProfileRequest;
import com.base.request.user.UpdateUserRequest;
import com.base.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController extends ABasicController {
    private final UserService userService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('US_C')")
    public ApiResponse<UserDto> create(@Valid @RequestBody CreateUserRequest request) {
        return makeSuccessResponse(userService.create(request), "Create user successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('US_V')")
    public ApiResponse<UserDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(userService.getById(id), "Get user successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('US_U')")
    public ApiResponse<UserDto> update(@Valid @RequestBody UpdateUserRequest request) {
        return makeSuccessResponse(userService.update(request), "Update user successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('US_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return makeSuccessResponse("Delete user successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('US_L')")
    public ApiResponse<ResponseListDto<List<UserDto>>> list(UserCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userService.list(criteria, pageable), "Get user list successfully");
    }

    @GetMapping(value = "/profile", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserDto> profile() {
        return makeSuccessResponse(userService.getProfile(), "Get profile success");
    }

    @PutMapping(value = "/update-profile", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return makeSuccessResponse(userService.updateProfile(request), "Update profile successfully");
    }

    @GetMapping(value = "/public-get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<UserDto> publicGet(@PathVariable("id") Long id) {
        return makeSuccessResponse(userService.publicGet(id), "Get user info successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<UserDto>>> autoComplete(UserCriteria criteria) {
        ResponseListDto<List<UserDto>> listDto = userService.autoComplete(criteria);
        return makeSuccessResponse(listDto, "Get list account successfully");
    }

    @GetMapping(value = "/test", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<String> test() {
        return makeSuccessResponse("test", "Get list account successfully");
    }
}