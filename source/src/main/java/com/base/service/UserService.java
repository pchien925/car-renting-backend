package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.user.UserDto;
import com.base.model.criteria.UserCriteria;
import com.base.request.user.CreateUserRequest;
import com.base.request.user.UpdateProfileRequest;
import com.base.request.user.UpdateUserRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    UserDto publicGet(Long id);

    UserDto create(CreateUserRequest request);

    UserDto update(UpdateUserRequest request);

    UserDto getById(Long id);

    void delete(Long id);

    ResponseListDto<List<UserDto>> list(UserCriteria criteria, Pageable pageable);

    UserDto getProfile();

    UserDto updateProfile(UpdateProfileRequest request);

    ResponseListDto<List<UserDto>> autoComplete(UserCriteria criteria);
}
