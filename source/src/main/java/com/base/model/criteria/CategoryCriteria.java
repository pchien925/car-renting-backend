package com.base.model.criteria;

import com.base.model.Category;
import com.base.model.SupportRefTypeCategory;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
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

    private Long id;
    private String name;
    private Integer kind;
    private Integer status;
    private Integer parentId;
    private Long supportRefTypeId;
    private Long excludeSupportRefTypeId;
    private Integer size;

    public Specification<Category> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }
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
            if (getSupportRefTypeId() != null) {
                Subquery<Long> subquery = query.subquery(Long.class);
                Root<SupportRefTypeCategory> subRoot = subquery.from(SupportRefTypeCategory.class);

                subquery.select(subRoot.get("category").get("id"))
                        .where(cb.equal(subRoot.get("refType").get("id"), getSupportRefTypeId()));

                predicates.add(cb.in(root.get("id")).value(subquery));
            }
            if (getExcludeSupportRefTypeId() != null) {
                Subquery<Long> excludeSubquery = query.subquery(Long.class);
                Root<SupportRefTypeCategory> excludeSubRoot = excludeSubquery.from(SupportRefTypeCategory.class);

                excludeSubquery.select(excludeSubRoot.get("category").get("id"))
                        .where(cb.equal(excludeSubRoot.get("refType").get("id"), getExcludeSupportRefTypeId()));

                predicates.add(cb.not(root.get("id").in(excludeSubquery)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}