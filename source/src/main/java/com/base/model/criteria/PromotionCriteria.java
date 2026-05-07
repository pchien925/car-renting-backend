package com.base.model.criteria;

import com.base.model.Promotion;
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
public class PromotionCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Integer discountType;
    private Integer state;
    private Integer status;
    private Date currentDate;

    public Specification<Promotion> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (getName() != null) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + getName().toLowerCase() + "%"));
            }
            if (getDiscountType() != null) {
                predicates.add(cb.equal(root.get("discountType"), getDiscountType()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            if (getCurrentDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), getCurrentDate()));
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), getCurrentDate()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

