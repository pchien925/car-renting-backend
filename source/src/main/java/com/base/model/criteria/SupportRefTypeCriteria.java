package com.base.model.criteria;

import com.base.model.SupportRefType;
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
public class SupportRefTypeCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String entityName;
    private String displayName;
    private Integer status;
    private Integer size;

    public Specification<SupportRefType> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
            if (StringUtils.hasText(getEntityName())) {
                predicates.add(cb.like(cb.lower(root.get("entityName")), "%" + getEntityName().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(getDisplayName())) {
                predicates.add(cb.like(cb.lower(root.get("displayName")), "%" + getDisplayName().toLowerCase() + "%"));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}