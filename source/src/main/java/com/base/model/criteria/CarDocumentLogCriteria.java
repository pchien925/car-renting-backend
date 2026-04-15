package com.base.model.criteria;

import com.base.model.CarDocumentLog;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CarDocumentLogCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long carDocumentId;
    private Integer state;
    private Integer status;

    public Specification<CarDocumentLog> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getCarDocumentId() != null) {
                predicates.add(cb.equal(root.get("carDocument").get("id"), getCarDocumentId()));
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

