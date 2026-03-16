package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.user.UserDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.AccountMapper;
import com.base.mapper.UserMapper;
import com.base.model.Account;
import com.base.model.User;
import com.base.model.criteria.UserCriteria;
import com.base.repository.AccountRepository;
import com.base.repository.RoleRepository;
import com.base.repository.UserRepository;
import com.base.request.user.CreateUserRequest;
import com.base.request.user.UpdateUserRequest;
import com.base.service.ABasicService;
import com.base.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ABasicService implements UserService {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public UserDto create(CreateUserRequest request) {
        if (accountRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new BadRequestException("Username already exists", ErrorCode.ACCOUNT_ERROR_USERNAME_EXIST);
        }

        Account account = accountMapper.fromCreateUserRequestToAccount(request);
        account.setPassword(passwordEncoder.encode(request.getPassword()));

        if (request.getRoleId() != null) {
            account.setRole(roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new NotFoundException("Role not found", ErrorCode.ROLE_ERROR_NOT_FOUND)));
        }
        accountRepository.save(account);

        User user = userMapper.fromCreateUserToEntity(request);

        user.setAccount(account);
        userRepository.save(user);

        return userMapper.fromUserToDto(user);
    }

    @Transactional
    @Override
    public UserDto update(UpdateUserRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));

        userMapper.updateEntityFromRequest(request, user);

        Account account = user.getAccount();

        if (account != null) {
            if (request.getEmail() != null && !accountRepository.existsByEmail(request.getEmail())) {
                account.setEmail(request.getEmail());
            }

            if (request.getPassword() != null && !request.getPassword().isBlank()) {
                account.setPassword(passwordEncoder.encode(request.getPassword()));
            }

            if (request.getRoleId() != null) {
                account.setRole(roleRepository.findById(request.getRoleId())
                        .orElseThrow(() -> new NotFoundException("Role not found", ErrorCode.ROLE_ERROR_NOT_FOUND)));
            }
        }

        userRepository.save(user);
        return userMapper.fromUserToDto(user);
    }

    @Override
    public UserDto getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
        return userMapper.fromUserToDto(user);
    }

    @Transactional
    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
        if (user.getAccount() != null && Boolean.TRUE.equals(user.getAccount().getIsSuperAdmin())) {
            throw new BadRequestException("Cannot delete Super Admin account", ErrorCode.USER_ERROR_CANNOT_DELETE_SUPER_ADMIN);
        }
        userRepository.delete(user);
    }

    @Override
    public ResponseListDto<List<UserDto>> list(UserCriteria criteria, Pageable pageable) {
        Page<User> userPage = userRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<UserDto>>builder()
                .content(userMapper.fromEntityToUserDtoList(userPage.getContent()))
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .build();
    }

    @Override
    public UserDto getProfile(){
        User user = userRepository.findFirstByAccount_Id(getCurrentUser()).orElseThrow(
                () -> new NotFoundException(ErrorCode.USER_ERROR_NOT_FOUND, "[User] not found")
        );
        return userMapper.fromUserToDetailDto(user);
    }

    @Override
    public ResponseListDto<List<UserDto>> autoComplete(UserCriteria criteria) {
        Pageable pageable = PageRequest.of(0, 10);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<User> users = userRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<UserDto>>builder()
                .content(userMapper.fromEntityToUserDtoList(users.getContent()))
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .build();
    }
}
