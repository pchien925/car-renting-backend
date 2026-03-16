package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.account.AccountDto;
import com.base.model.criteria.AccountCriteria;
import com.base.request.account.CreateAccountRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AccountService {
    AccountDto get(Long id);

    ResponseListDto<List<AccountDto>> list(AccountCriteria accountCriteria, Pageable pageable);

    AccountDto create(CreateAccountRequest request);
}
