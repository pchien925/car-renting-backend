package com.base.model.criteria;

import com.base.model.CarCalendarException;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CarCalendarExceptionCriteria implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long carId;
    private Date startDateFrom;
    private Date endDateTo;
    private String reason;

    public Specification<CarCalendarException> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }

            if (getStartDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), getStartDateFrom()));
            }

            if (getEndDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), getEndDateTo()));
            }

            if (StringUtils.hasText(getReason())) {
                predicates.add(cb.like(cb.lower(root.get("reason")), "%" + getReason().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

