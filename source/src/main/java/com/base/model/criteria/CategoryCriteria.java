package com.base.model.criteria;

import com.base.model.Category;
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
public class CategoryCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private Integer kind;
    private Integer status;
    private Integer parentId;

    public Specification<Category> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(getName())) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + getName().toLowerCase() + "%"));
            }
            if (getKind() != null) {
                predicates.add(cb.equal(root.get("kind"), getKind()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            if (getParentId() != null) {
                predicates.add(cb.equal(root.get("parent").get("id"), getParentId()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}