package com.base.model.criteria;

import com.base.model.CarVerifyLog;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CarVerifyLogCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long carId;
    private Long changeById;
    private Integer state;
    private Integer status;

    public Specification<CarVerifyLog> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }
            if (getChangeById() != null) {
                predicates.add(cb.equal(root.get("changeBy").get("id"), getChangeById()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

