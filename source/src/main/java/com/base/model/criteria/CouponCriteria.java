package com.base.model.criteria;

import com.base.model.Coupon;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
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
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

