package com.base.model.criteria;

import com.base.model.CarPricing;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CarPricingCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long carId;
    private Boolean isDefault;
    private Integer status;
    private Integer size;

    public Specification<CarPricing> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }

            if (getIsDefault() != null) {
                predicates.add(cb.equal(root.get("isDefault"), getIsDefault()));
            }

            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

