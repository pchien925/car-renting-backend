package com.base.model.criteria;

import com.base.model.CarDocument;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CarDocumentCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer type;
    private Integer state;
    private Long carId;
    private Integer status;

    public Specification<CarDocument> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getType() != null) {
                predicates.add(cb.equal(root.get("type"), getType()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

