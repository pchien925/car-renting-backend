package com.base.model.criteria;

import com.base.model.UserIdentificationLog;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class UserIdentificationLogCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long licenseId;
    private Long changeById;
    private Integer state;
    private Integer status;

    public Specification<UserIdentificationLog> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (getLicenseId() != null) {
                predicates.add(cb.equal(root.get("userIdentification").get("id"), getLicenseId()));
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

