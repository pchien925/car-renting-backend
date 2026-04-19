package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.user.UserDto;
import com.base.dto.userIdentification.UserIdentificationDto;
import com.base.dto.userIdentificationLog.UserIdentificationLogDto;
import com.base.model.criteria.UserIdentificationCriteria;
import com.base.model.criteria.UserIdentificationLogCriteria;
import com.base.model.criteria.UserVerificationCriteria;
import com.base.request.userIdentification.CreateUserIdentificationRequest;
import com.base.request.userIdentification.UpdateUserIdentificationRequest;
import com.base.request.userIdentification.VerifyUserIdentificationRequest;
import com.base.service.UserIdentificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user-identification")
@RequiredArgsConstructor
public class UserIdentificationController extends ABasicController {
    private final UserIdentificationService userIdentificationService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_C')")
    public ApiResponse<UserIdentificationDto> create(@Valid @RequestBody CreateUserIdentificationRequest request) {
        return makeSuccessResponse(userIdentificationService.create(request), "Create user identification successfully");
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_V')")
    public ApiResponse<UserIdentificationDto> get(@PathVariable("id") Long id) {
        return makeSuccessResponse(userIdentificationService.getById(id), "Get user identification successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<UserIdentificationDto>>> myList(UserIdentificationCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userIdentificationService.myList(criteria, pageable), "Get my user identification list successfully");
    }

    @PutMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_U')")
    public ApiResponse<UserIdentificationDto> update(@Valid @RequestBody UpdateUserIdentificationRequest request) {
        return makeSuccessResponse(userIdentificationService.update(request), "Update user identification successfully");
    }

    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_D')")
    public ApiResponse<String> delete(@PathVariable("id") Long id) {
        userIdentificationService.delete(id);
        return makeSuccessResponse("Delete user identification successfully");
    }

    @PutMapping(value = "/verify", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_VE')")
    public ApiResponse<UserIdentificationDto> verify(@Valid @RequestBody VerifyUserIdentificationRequest request) {
        return makeSuccessResponse(userIdentificationService.verify(request), "Update verification state successfully");
    }

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_L')")
    public ApiResponse<ResponseListDto<List<UserIdentificationDto>>> list(UserIdentificationCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userIdentificationService.list(criteria, pageable), "Get user identification list successfully");
    }

    @GetMapping(value = "/logs", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_LOG_L')")
    public ApiResponse<ResponseListDto<List<UserIdentificationLogDto>>> listLogs(UserIdentificationLogCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userIdentificationService.listLogs(criteria, pageable), "Get user identification log list successfully");
    }

    @GetMapping(value = "/auto-complete", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<UserIdentificationDto>>> autoComplete(UserIdentificationCriteria criteria) {
        return makeSuccessResponse(userIdentificationService.autoComplete(criteria), "Get user identification auto-complete successfully");
    }

    @GetMapping(value = "/users", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_U')")
    public ApiResponse<ResponseListDto<List<UserDto>>> listUsers(UserVerificationCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userIdentificationService.listUsers(criteria, pageable),
                "Get users successfully");
    }

    @GetMapping(value = "/unverified-users", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('U_ID_UN_U')")
    public ApiResponse<ResponseListDto<List<UserDto>>> getPendingUsers(UserVerificationCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userIdentificationService.listUsersForVerification(criteria, pageable),
                "Get pending users list successfully");
    }
}

