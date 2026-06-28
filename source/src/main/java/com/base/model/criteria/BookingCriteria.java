package com.base.model.criteria;

import com.base.model.Booking;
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
public class BookingCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long carId;
    private Long renterId;
    private Long ownerId;
    private Integer state;
    private Integer paymentStatus;
    private Date startDate;
    private Date endDate;
    private Integer status;

    public Specification<Booking> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getCarId() != null) {
                predicates.add(cb.equal(root.get("car").get("id"), getCarId()));
            }
            if (getRenterId() != null) {
                predicates.add(cb.equal(root.get("renter").get("id"), getRenterId()));
            }
            if (getOwnerId() != null) {
                predicates.add(cb.equal(root.get("car").get("owner").get("id"), getOwnerId()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getPaymentStatus() != null) {
                predicates.add(cb.equal(root.get("paymentStatus"), getPaymentStatus()));
            }
            if (getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), getStartDate()));
            }
            if (getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), getEndDate()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            query.orderBy(cb.desc(root.get("createdDate")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

