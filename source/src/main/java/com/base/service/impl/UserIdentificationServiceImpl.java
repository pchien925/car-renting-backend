package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.user.UserDto;
import com.base.dto.userIdentification.UserIdentificationDto;
import com.base.dto.userIdentificationLog.UserIdentificationLogDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.UserIdentificationLogMapper;
import com.base.mapper.UserIdentificationMapper;
import com.base.mapper.UserMapper;
import com.base.model.User;
import com.base.model.UserIdentification;
import com.base.model.UserIdentificationLog;
import com.base.model.criteria.UserIdentificationCriteria;
import com.base.model.criteria.UserIdentificationLogCriteria;
import com.base.model.criteria.UserVerificationCriteria;
import com.base.repository.UserIdentificationLogRepository;
import com.base.repository.UserIdentificationRepository;
import com.base.repository.UserRepository;
import com.base.request.userIdentification.CreateUserIdentificationRequest;
import com.base.request.userIdentification.UpdateUserIdentificationRequest;
import com.base.request.userIdentification.VerifyUserIdentificationRequest;
import com.base.service.ABasicService;
import com.base.service.UserIdentificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserIdentificationServiceImpl extends ABasicService implements UserIdentificationService {
    private final UserIdentificationRepository userIdentificationRepository;
    private final UserIdentificationMapper userIdentificationMapper;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserIdentificationLogRepository userIdentificationLogRepository;
    private final UserIdentificationLogMapper userIdentificationLogMapper;

    @Override
    @Transactional
    public UserIdentificationDto create(CreateUserIdentificationRequest request) {
        if (userIdentificationRepository.existsByUserAccountIdAndType(getCurrentUser(), request.getType())) {
            throw new BadRequestException("User already has this type of identification", ErrorCode.USER_IDENTIFICATION_ERROR_ALREADY_EXISTS);
        }

        UserIdentification entity = userIdentificationMapper.fromCreateRequestToEntity(request);
        User currentUser = getCurrentSessionUser();
        entity.setUser(currentUser);

        entity.setState(BaseConstant.USER_IDENTIFICATION_STATE_PENDING);

        UserIdentification saved = userIdentificationRepository.save(entity);

        createLog(saved, currentUser, "Khởi tạo yêu cầu định danh mới", saved.getState());

        return userIdentificationMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional
    public UserIdentificationDto update(UpdateUserIdentificationRequest request) {
        UserIdentification entity = userIdentificationRepository.findByIdWithUser(request.getId())
                .orElseThrow(() -> new NotFoundException("User identification not found", ErrorCode.USER_IDENTIFICATION_ERROR_NOT_FOUND));

        Long currentAccountId = getCurrentUser();
        User currentUser = getCurrentSessionUser();

        if (entity.getUser() == null || entity.getUser().getAccount() == null ||
                !entity.getUser().getAccount().getId().equals(currentAccountId)) {
            throw new BadRequestException("You don't have permission to update this identification",
                    ErrorCode.USER_IDENTIFICATION_ERROR_PERMISSION_DENIED);
        }

        if (userIdentificationRepository.existsByUserAccountIdAndTypeAndIdNot(currentAccountId, request.getType(), request.getId())) {
            throw new BadRequestException("User already has another identification of this type",
                    ErrorCode.USER_IDENTIFICATION_ERROR_USER_ALREADY_LINKED);
        }

        userIdentificationMapper.fromUpdateRequestToEntity(request, entity);
        entity.setState(BaseConstant.USER_IDENTIFICATION_STATE_PENDING);

        UserIdentification saved = userIdentificationRepository.save(entity);
        createLog(saved, currentUser, "Cập nhật thông tin định danh", saved.getState());

        return userIdentificationMapper.fromEntityToDto(saved);
    }

    @Override
    public UserIdentificationDto getById(Long id) {
        return userIdentificationRepository.findById(id)
                .map(userIdentificationMapper::fromEntityToDto)
                .orElseThrow(() -> new NotFoundException("User identification not found", ErrorCode.USER_IDENTIFICATION_ERROR_NOT_FOUND));
    }

    @Override
    public ResponseListDto<List<UserIdentificationDto>>  myList(UserIdentificationCriteria criteria, Pageable pageable) {
        criteria.setUserId(getCurrentSessionUser().getId());

        Page<UserIdentification> page = userIdentificationRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<UserIdentificationDto>>builder()
                .content(userIdentificationMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        UserIdentification entity = userIdentificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User identification not found", ErrorCode.USER_IDENTIFICATION_ERROR_NOT_FOUND));
        userIdentificationRepository.delete(entity);
    }

    @Override
    public ResponseListDto<List<UserIdentificationDto>> list(UserIdentificationCriteria criteria, Pageable pageable) {
        Page<UserIdentification> page = userIdentificationRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<UserIdentificationDto>>builder()
                .content(userIdentificationMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<UserIdentificationDto>> autoComplete(UserIdentificationCriteria criteria) {
        Integer size = criteria.getSize() != null ? criteria.getSize() : 10;
        Pageable pageable = PageRequest.of(0, size);
        criteria.setStatus(BaseConstant.STATUS_ACTIVE);
        Page<UserIdentification> page = userIdentificationRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<UserIdentificationDto>>builder()
                .content(userIdentificationMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<UserDto>> listUsers(UserVerificationCriteria criteria, Pageable pageable) {
        Page<User> page = userRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<UserDto>>builder()
                .content(userMapper.fromEntityToUserDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<UserDto>> listUsersForVerification(UserVerificationCriteria criteria, Pageable pageable) {
        criteria.setState(BaseConstant.USER_IDENTIFICATION_STATE_PENDING);
        Page<User> page = userRepository.findAll(criteria.getCriteria(), pageable);

        return ResponseListDto.<List<UserDto>>builder()
                .content(userMapper.fromEntityToUserDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public UserIdentificationDto verify(VerifyUserIdentificationRequest request) {
        UserIdentification entity = userIdentificationRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("User identification not found", ErrorCode.USER_IDENTIFICATION_ERROR_NOT_FOUND));

        if (!BaseConstant.USER_IDENTIFICATION_STATE_PENDING.equals(entity.getState())) {
            throw new BadRequestException("Only pending identification can be verified or rejected", ErrorCode.USER_IDENTIFICATION_ERROR_INVALID_STATE );
        }

        User currentUser = getCurrentSessionUser();
        entity.setState(request.getState());
        entity.setVerifiedBy(currentUser);
        UserIdentification saved = userIdentificationRepository.save(entity);

        String reason = request.getReason();
        if (BaseConstant.USER_IDENTIFICATION_STATE_VERIFIED.equals(request.getState())) {
            if (reason == null || reason.trim().isEmpty()) {
                reason = "Xác thực định danh thành công";
            }
        }
        createLog(saved, currentUser, reason, request.getState());
        return userIdentificationMapper.fromEntityToDto(saved);
    }

    @Override
    public ResponseListDto<List<UserIdentificationLogDto>> listLogs(UserIdentificationLogCriteria criteria, Pageable pageable) {
        Page<UserIdentificationLog> page = userIdentificationLogRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<UserIdentificationLogDto>>builder()
                .content(userIdentificationLogMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }


    private void createLog(UserIdentification identification, User changeBy, String reason, Integer state) {
        UserIdentificationLog log = new UserIdentificationLog();
        log.setUserIdentification(identification);
        log.setChangeBy(changeBy);
        log.setReason(reason);
        log.setState(state);
        userIdentificationLogRepository.save(log);
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }
}

