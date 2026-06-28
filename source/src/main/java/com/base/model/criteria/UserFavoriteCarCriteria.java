package com.base.model.criteria;

import com.base.model.UserFavoriteCar;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class UserFavoriteCarCriteria implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private Long carId;
    private Integer status;
    private Date fromDate;
    private Date toDate;

    public Specification<UserFavoriteCar> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getUserId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), getUserId()));
            }
            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            if (getFromDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdDate"), getFromDate()));
            }
            if (getToDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdDate"), getToDate()));
            }

            assert query != null;
            query.orderBy(cb.desc(root.get("createdDate")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
