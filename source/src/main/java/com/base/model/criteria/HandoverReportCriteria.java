package com.base.model.criteria;

import com.base.model.HandoverReport;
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
public class HandoverReportCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long bookingId;
    private Integer reportType;  // 1: PICK_UP, 2: RETURN
    private Integer status;
    private Integer state;  // 0: PENDING, 1: CONFIRMED
    private Long ownerId;
    private Long renterId;

    public Specification<HandoverReport> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getBookingId() != null) {
                predicates.add(cb.equal(root.get("booking").get("id"), getBookingId()));
            }
            if (getReportType() != null) {
                predicates.add(cb.equal(root.get("reportType"), getReportType()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getOwnerId() != null) {
                predicates.add(cb.equal(root.get("booking").get("car").get("owner").get("id"), getOwnerId()));
            }
            if (getRenterId() != null) {
                predicates.add(cb.equal(root.get("booking").get("renter").get("id"), getRenterId()));
            }

            query.orderBy(cb.desc(root.get("createdDate")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

