package com.base.model.criteria;

import com.base.constant.BaseConstant;
import com.base.model.Coupon;
import com.base.util.DateUtils;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CouponCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private Long promotionId;
    private Long userId;
    private Boolean isUsed;
    private Boolean isValid;
    private Integer status;

    public Specification<Coupon> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (getCode() != null) {
                predicates.add(cb.like(cb.lower(root.get("code")), "%" + getCode().toLowerCase() + "%"));
            }
            if (getPromotionId() != null) {
                predicates.add(cb.equal(root.get("promotion").get("id"), getPromotionId()));
            }
            if (getUserId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), getUserId()));
            }
            if (getIsUsed() != null) {
                predicates.add(cb.equal(root.get("isUsed"), getIsUsed()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            if (getIsValid() != null && getIsValid()) {
                Date now = DateUtils.todayUTC();
                predicates.add(cb.isFalse(root.get("isUsed")));
                predicates.add(cb.equal(root.get("promotion").get("state"), BaseConstant.PROMOTION_STATE_ACTIVE));
                predicates.add(cb.lessThanOrEqualTo(root.get("promotion").get("startDate"), now));
                predicates.add(cb.greaterThanOrEqualTo(root.get("promotion").get("endDate"), now));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

