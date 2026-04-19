package com.base.service;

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
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserIdentificationService {
    UserIdentificationDto create(CreateUserIdentificationRequest request);

    UserIdentificationDto update(UpdateUserIdentificationRequest request);

    UserIdentificationDto getById(Long id);

    ResponseListDto<List<UserIdentificationDto>> myList(UserIdentificationCriteria criteria, Pageable pageable);

    void delete(Long id);

    ResponseListDto<List<UserIdentificationDto>> list(UserIdentificationCriteria criteria, Pageable pageable);

    ResponseListDto<List<UserIdentificationDto>> autoComplete(UserIdentificationCriteria criteria);

    ResponseListDto<List<UserDto>> listUsers(UserVerificationCriteria criteria, Pageable pageable);

    ResponseListDto<List<UserDto>> listUsersForVerification(UserVerificationCriteria criteria, Pageable pageable);

    UserIdentificationDto verify(VerifyUserIdentificationRequest request);

    ResponseListDto<List<UserIdentificationLogDto>> listLogs(UserIdentificationLogCriteria criteria, Pageable pageable);
}
