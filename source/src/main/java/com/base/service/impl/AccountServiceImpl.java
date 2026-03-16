package com.base.service.impl;

import com.base.dto.ResponseListDto;
import com.base.dto.account.AccountDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.exception.UnauthorizationException;
import com.base.mapper.AccountMapper;
import com.base.model.Account;
import com.base.model.criteria.AccountCriteria;
import com.base.repository.AccountRepository;
import com.base.request.account.CreateAccountRequest;
import com.base.service.ABasicService;
import com.base.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl extends ABasicService implements AccountService {
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AccountDto get(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("account not found", ErrorCode.ACCOUNT_ERROR_NOT_FOUND));
        return accountMapper.fromAccountToDto(account);
    }

    @Override
    public ResponseListDto<List<AccountDto>> list(AccountCriteria accountCriteria, Pageable pageable) {
        if (!isSuperAdmin()) {
            throw new UnauthorizationException("Not allowed to list.");
        }
        Page<Account> accountList = accountRepository.findAll(accountCriteria.getSpecification(), pageable);
        return ResponseListDto.<List<AccountDto>>builder()
                .content(accountMapper.fromEntityToAccountDtoList(accountList.getContent()))
                .totalElements(accountList.getTotalElements())
                .totalPages(accountList.getTotalPages())
                .build();
    }

    @Override
    public AccountDto create(CreateAccountRequest request) {
        if (accountRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new BadRequestException("Username already exists", ErrorCode.ACCOUNT_ERROR_USERNAME_EXIST);
        }
        Account account = accountMapper.fromCreateRequestToEntity(request);
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        accountRepository.save(account);
        return accountMapper.fromAccountToDto(account);
    }
}
