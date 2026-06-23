package com.base.model.criteria;

import com.base.constant.BaseConstant;
import com.base.model.SupportTicket;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class SupportTicketCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private Integer state;
    private Long categoryId;
    private Long refTypeId;
    private Long creatorUserId;
    private Long assignedStaffId;
    private Date createdDateFrom;
    private Date createdDateTo;

    private Boolean isStaff;

    public Specification<SupportTicket> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (Boolean.TRUE.equals(getIsStaff()) && getAssignedStaffId() != null) {

                Predicate openAndUnassigned = cb.and(
                        cb.equal(root.get("state"), BaseConstant.SUPPORT_TICKET_STATE_OPEN),
                        cb.isNull(root.get("assignedStaff"))
                );

                Predicate assignedToMe = cb.equal(root.get("assignedStaff").get("id"), getAssignedStaffId());

                predicates.add(cb.or(openAndUnassigned, assignedToMe));
            } else if (getAssignedStaffId() != null) {
                predicates.add(cb.equal(root.get("assignedStaff").get("id"), getAssignedStaffId()));
            }

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (StringUtils.hasText(getTitle())) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + getTitle().toLowerCase() + "%"));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), getCategoryId()));
            }
            if (getRefTypeId() != null) {
                predicates.add(cb.equal(root.get("refType").get("id"), getRefTypeId()));
            }
            if (getCreatorUserId() != null) {
                predicates.add(cb.equal(root.get("creatorUser").get("id"), getCreatorUserId()));
            }
            if (getCreatedDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdDate"), getCreatedDateFrom()));
            }
            if (getCreatedDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdDate"), getCreatedDateTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}