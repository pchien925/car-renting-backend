package com.base.model.criteria;

import com.base.model.Account;
import com.base.model.User;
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

@Getter
@Setter
public class UserCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String fullName;
    private String phone;
    private Integer kind;
    private Integer gender;

    private String username;
    private String email;
    private Boolean isSuperAdmin;
    private Integer status;
    private Integer size;

    public Specification<User> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            Join<User, Account> accountJoin = root.join("account", JoinType.INNER);

            if (StringUtils.hasText(getFullName())) {
                predicates.add(cb.like(cb.lower(root.get("fullName")), "%" + getFullName().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(getPhone())) {
                predicates.add(cb.like(root.get("phone"), "%" + getPhone() + "%"));
            }
            if (getKind() != null) {
                predicates.add(cb.equal(root.get("kind"), getKind()));
            }
            if (getGender() != null) {
                predicates.add(cb.equal(root.get("gender"), getGender()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            if (StringUtils.hasText(getUsername())) {
                predicates.add(cb.like(cb.lower(accountJoin.get("username")), "%" + getUsername().toLowerCase() + "%"));
            }
            if (StringUtils.hasText(getEmail())) {
                predicates.add(cb.like(cb.lower(accountJoin.get("email")), "%" + getEmail().toLowerCase() + "%"));
            }
            if (getIsSuperAdmin() != null) {
                predicates.add(cb.equal(accountJoin.get("isSuperAdmin"), getIsSuperAdmin()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}