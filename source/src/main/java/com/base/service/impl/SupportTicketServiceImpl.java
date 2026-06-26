package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.supportTicket.SupportTicketDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.SupportTicketMapper;
import com.base.model.Category;
import com.base.model.SupportRefType;
import com.base.model.SupportTicket;
import com.base.model.User;
import com.base.model.criteria.SupportTicketCriteria;
import com.base.repository.CategoryRepository;
import com.base.repository.SupportRefTypeCategoryRepository;
import com.base.repository.SupportRefTypeRepository;
import com.base.repository.SupportTicketRepository;
import com.base.repository.UserRepository;
import com.base.request.supportTicket.AssignSupportTicketRequest;
import com.base.request.supportTicket.CreateSupportTicketRequest;
import com.base.request.supportTicket.UpdateSupportTicketRequest;
import com.base.service.ABasicService;
import com.base.service.SupportTicketService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportTicketServiceImpl extends ABasicService implements SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final SupportTicketMapper supportTicketMapper;
    private final CategoryRepository categoryRepository;
    private final SupportRefTypeRepository supportRefTypeRepository;
    private final SupportRefTypeCategoryRepository supportRefTypeCategoryRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public SupportTicketDto create(CreateSupportTicketRequest request) {
        User creatorUser = getCurrentUserEntity();

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new NotFoundException("Category not found", ErrorCode.CATEGORY_ERROR_NOT_FOUND));

            if (!BaseConstant.CATEGORY_KIND_SUPPORT_TICKET.equals(category.getKind())) {
                throw new BadRequestException("Category kind must be SUPPORT_TICKET",
                        ErrorCode.SUPPORT_REF_TYPE_CATEGORY_ERROR_INVALID_CATEGORY_KIND);
            }
        }

        SupportRefType refType = null;
        if (request.getRefTypeId() != null) {
            refType = supportRefTypeRepository.findById(request.getRefTypeId())
                    .orElseThrow(() -> new NotFoundException("Support ref type not found",
                            ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND));

            if (request.getCategoryId() == null) {
                throw new BadRequestException("Category ID is required when Reference Type is specified",
                        ErrorCode.SUPPORT_TICKET_ERROR_INVALID_CATEGORY_REF_TYPE);
            }

            boolean pairExists = supportRefTypeCategoryRepository.existsByCategoryIdAndRefTypeId(
                    request.getCategoryId(), request.getRefTypeId());
            if (!pairExists) {
                throw new BadRequestException("Invalid category and ref type combination",
                        ErrorCode.SUPPORT_TICKET_ERROR_INVALID_CATEGORY_REF_TYPE);
            }

            if (request.getRefId() != null) {
                validateRefIdExists(refType.getEntityName(), request.getRefId());
            }
        }

        SupportTicket supportTicket = supportTicketMapper.fromCreateRequestToEntity(request);
        supportTicket.setState(BaseConstant.SUPPORT_TICKET_STATE_OPEN);
        supportTicket.setCategory(category);
        supportTicket.setRefType(refType);
        supportTicket.setRefId(request.getRefId());
        supportTicket.setCreatorUser(creatorUser);
        // assigned_staff_id is null by default for OPEN state

        return supportTicketMapper.fromEntityToSupportTicketDto(
                supportTicketRepository.save(supportTicket));
    }

    @Override
    @Transactional
    public SupportTicketDto update(UpdateSupportTicketRequest request) {
        SupportTicket ticket = supportTicketRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Support ticket not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_NOT_FOUND));

        if (BaseConstant.SUPPORT_TICKET_STATE_CLOSED.equals(ticket.getState())) {
            throw new BadRequestException("Cannot update a closed ticket",
                    ErrorCode.SUPPORT_TICKET_ERROR_ALREADY_CLOSED);
        }

        if (!BaseConstant.SUPPORT_TICKET_STATE_OPEN.equals(ticket.getState())) {
            throw new BadRequestException("Only tickets with OPEN state can be updated",
                    ErrorCode.SUPPORT_TICKET_ERROR_NOT_OPEN);
        }

        User currentUser = getCurrentUserEntity();
        if (!ticket.getCreatorUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only update your own tickets",
                    ErrorCode.SUPPORT_TICKET_ERROR_PERMISSION_DENIED);
        }

        supportTicketMapper.fromUpdateRequestToEntity(request, ticket);
        return supportTicketMapper.fromEntityToSupportTicketDto(
                supportTicketRepository.save(ticket));
    }

    @Override
    @Transactional
    public SupportTicketDto assign(AssignSupportTicketRequest request) {
        SupportTicket ticket = supportTicketRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Support ticket not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_NOT_FOUND));

        if (BaseConstant.SUPPORT_TICKET_STATE_CLOSED.equals(ticket.getState())) {
            throw new BadRequestException("Cannot assign a closed ticket",
                    ErrorCode.SUPPORT_TICKET_ERROR_ALREADY_CLOSED);
        }

        if (!BaseConstant.SUPPORT_TICKET_STATE_OPEN.equals(ticket.getState())) {
            throw new BadRequestException("Only tickets with OPEN state can be assigned",
                    ErrorCode.SUPPORT_TICKET_ERROR_NOT_OPEN);
        }

        // Current user must be Staff or Admin to assign
        User currentUser = getCurrentUserEntity();
        if (!isStaff() && !isAdmin() && !isSuperAdmin()) {
            throw new BadRequestException("Only staff or admin can assign tickets",
                    ErrorCode.SUPPORT_TICKET_ERROR_PERMISSION_DENIED);
        }

        User assignedStaff;
        if (isAdmin() || isSuperAdmin()) {
            // Admin/SuperAdmin: assign to the specified staff
            assignedStaff = userRepository.findById(request.getAssignedStaffId())
                    .orElseThrow(() -> new NotFoundException("Assigned staff not found",
                            ErrorCode.USER_ERROR_NOT_FOUND));

            if (!BaseConstant.USER_KIND_STAFF.equals(assignedStaff.getKind())) {
                throw new BadRequestException("Assigned user is not a staff member",
                        ErrorCode.SUPPORT_TICKET_ERROR_PERMISSION_DENIED);
            }
        } else {
            // Staff: self-assign
            assignedStaff = currentUser;
        }

        ticket.setAssignedStaff(assignedStaff);
        ticket.setState(BaseConstant.SUPPORT_TICKET_STATE_IN_PROGRESS);

        return supportTicketMapper.fromEntityToSupportTicketDto(
                supportTicketRepository.save(ticket));
    }

    @Override
    @Transactional
    public SupportTicketDto close(Long id) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Support ticket not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_NOT_FOUND));

        // Only IN_PROGRESS tickets can be closed
        if (!BaseConstant.SUPPORT_TICKET_STATE_IN_PROGRESS.equals(ticket.getState())) {
            throw new BadRequestException("Only IN_PROGRESS tickets can be closed",
                    ErrorCode.SUPPORT_TICKET_ERROR_INVALID_STATE);
        }

        // Current user must be the assigned staff
        User currentUser = getCurrentUserEntity();
        if (ticket.getAssignedStaff() == null ||
                !ticket.getAssignedStaff().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only the assigned staff can close this ticket",
                    ErrorCode.SUPPORT_TICKET_ERROR_PERMISSION_DENIED);
        }

        ticket.setState(BaseConstant.SUPPORT_TICKET_STATE_CLOSED);

        return supportTicketMapper.fromEntityToSupportTicketDto(
                supportTicketRepository.save(ticket));
    }

    @Override
    public SupportTicketDto getById(Long id) {
        return supportTicketRepository.findById(id)
                .map(supportTicketMapper::fromEntityToSupportTicketDto)
                .orElseThrow(() -> new NotFoundException("Support ticket not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_NOT_FOUND));
    }

    @Override
    public ResponseListDto<List<SupportTicketDto>> list(SupportTicketCriteria criteria, Pageable pageable) {
        if (isStaff() && !isAdmin() && !isSuperAdmin()) {
            User currentUser = getCurrentUserEntity();
            criteria.setIsStaff(true);
            criteria.setAssignedStaffId(currentUser.getId());
        }

        Page<SupportTicket> page = supportTicketRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SupportTicketDto>>builder()
                .content(supportTicketMapper.fromEntityToSupportTicketDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    public ResponseListDto<List<SupportTicketDto>> myList(SupportTicketCriteria criteria, Pageable pageable) {
        User currentUser = getCurrentUserEntity();
        criteria.setCreatorUserId(currentUser.getId());

        Page<SupportTicket> page = supportTicketRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<SupportTicketDto>>builder()
                .content(supportTicketMapper.fromEntityToSupportTicketDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SupportTicket ticket = supportTicketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Support ticket not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_NOT_FOUND));

        if (isAdmin() || isSuperAdmin()) {
            supportTicketRepository.delete(ticket);
            return;
        }

        if (!BaseConstant.SUPPORT_TICKET_STATE_OPEN.equals(ticket.getState())) {
            throw new BadRequestException("Only tickets with OPEN state can be deleted",
                    ErrorCode.SUPPORT_TICKET_ERROR_NOT_OPEN);
        }

        User currentUser = getCurrentUserEntity();
        if (!ticket.getCreatorUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only delete your own tickets",
                    ErrorCode.SUPPORT_TICKET_ERROR_PERMISSION_DENIED);
        }

        supportTicketRepository.delete(ticket);
    }

    private User getCurrentUserEntity() {
        long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found",
                        ErrorCode.USER_ERROR_NOT_FOUND));
    }

    private void validateRefIdExists(String entityName, Long refId) {
        try {
            String formattedEntityName = entityName.substring(0, 1).toUpperCase() + entityName.substring(1);
            String className = "com.base.model." + formattedEntityName;
            Class<?> entityClass = Class.forName(className);

            Object entity = entityManager.find(entityClass, refId);
            if (entity == null) {
                throw new BadRequestException(
                        entityName + " with id " + refId + " not found",
                        ErrorCode.SUPPORT_TICKET_ERROR_REF_ID_NOT_FOUND);
            }
        } catch (ClassNotFoundException e) {
            log.error("Entity class not found: com.base.model.{}", entityName);
            throw new BadRequestException("Invalid ref type entity: " + entityName,
                    ErrorCode.SUPPORT_REF_TYPE_ERROR_NOT_FOUND);
        }
    }
}