package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.account.AccountDto;
import com.base.model.criteria.AccountCriteria;
import com.base.request.account.CreateAccountRequest;
import com.base.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @GetMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ACC_L')")
    public ApiResponse<ResponseListDto<List<AccountDto>>> list(AccountCriteria accountCriteria, Pageable pageable) {
        ApiResponse<ResponseListDto<List<AccountDto>>> apiResponse = new ApiResponse<>();
        apiResponse.setData(accountService.list(accountCriteria, pageable));
        apiResponse.setMessage("Get list account success");
        return apiResponse;
    }

    @GetMapping(value = "/get/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ACC_V')")
    public ApiResponse<AccountDto> get(@PathVariable("id") Long id) {
        ApiResponse<AccountDto> apiResponse = new ApiResponse<>();
        apiResponse.setData(accountService.get(id));
        apiResponse.setMessage("Get account success");
        return apiResponse;
    }

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('ACC_C')")
    public ApiResponse<AccountDto> create(@Valid @RequestBody CreateAccountRequest createAccountRequest) {
        ApiResponse<AccountDto> apiResponse = new ApiResponse<>();
        AccountDto accountDto = accountService.create(createAccountRequest);
        apiResponse.setData(accountDto);
        apiResponse.setMessage("Create account success");
        return apiResponse;
    }
}
