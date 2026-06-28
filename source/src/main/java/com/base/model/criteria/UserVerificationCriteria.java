package com.base.model.criteria;

import com.base.constant.BaseConstant;
import com.base.model.User;
import com.base.model.UserIdentification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
public class UserVerificationCriteria implements Serializable {
    private Long id;
    private String fullName;
    private String phone;
    private Integer state;
    private Integer type;

    public Specification<User> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (id != null) {
                predicates.add(cb.equal(root.get("id"), id));
            }

            Join<User, UserIdentification> uiJoin = root.join("identifications", JoinType.INNER);

//            predicates.add(cb.equal(uiJoin.get("state"), BaseConstant.USER_IDENTIFICATION_STATE_PENDING));
            if (state != null) {
                predicates.add(cb.equal(uiJoin.get("state"), state));
            }
            if (StringUtils.hasText(fullName)) {
                predicates.add(cb.like(cb.lower(root.get("fullName")), "%" + fullName.toLowerCase() + "%"));
            }
            if (StringUtils.hasText(phone)) {
                predicates.add(cb.like(root.get("phone"), "%" + phone + "%"));
            }
            if (type != null) {
                predicates.add(cb.equal(uiJoin.get("type"), type));
            }

            Objects.requireNonNull(query).distinct(true);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}