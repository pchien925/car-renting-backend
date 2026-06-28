package com.base.model.criteria;

import com.base.model.Setting;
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
public class SettingCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String groupName;
    private String keyName;
    private String dataType;
    private Boolean isSystem;

    public Specification<Setting> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (StringUtils.hasText(getGroupName())) {
                predicates.add(cb.equal(root.get("groupName"), getGroupName()));
            }

            if (StringUtils.hasText(getKeyName())) {
                predicates.add(cb.like(cb.lower(root.get("keyName")), "%" + getKeyName().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(getDataType())) {
                predicates.add(cb.equal(root.get("dataType"), getDataType()));
            }

            if (getIsSystem() != null) {
                predicates.add(cb.equal(root.get("isSystem"), getIsSystem()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}