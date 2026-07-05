package com.base.model.criteria;

import com.base.model.HandoverFee;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class HandoverFeeCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long reportId;
    private Long bookingId;
    private Long categoryId;
    private Integer status;

    public Specification<HandoverFee> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getReportId() != null) {
                predicates.add(cb.equal(root.get("report").get("id"), getReportId()));
            }
            if (getBookingId() != null) {
                predicates.add(cb.equal(root.get("report").get("booking").get("id"), getBookingId()));
            }
            if (getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), getCategoryId()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            query.orderBy(cb.desc(root.get("createdDate")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
