package com.base.model.criteria;

import com.base.model.UserIdentification;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class UserIdentificationCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String number;
    private Integer type;
    private String fullName;
    private Integer state;
    private Long userId;
    private Integer status;
    private Integer size;

    public Specification<UserIdentification> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (StringUtils.hasText(getNumber())) {
                predicates.add(cb.like(cb.lower(root.get("number")), "%" + getNumber().toLowerCase() + "%"));
            }
            if (getType() != null) {
                predicates.add(cb.equal(root.get("type"), getType()));
            }
            if (StringUtils.hasText(getFullName())) {
                predicates.add(cb.like(cb.lower(root.get("fullName")), "%" + getFullName().toLowerCase() + "%"));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getUserId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), getUserId()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));  
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

