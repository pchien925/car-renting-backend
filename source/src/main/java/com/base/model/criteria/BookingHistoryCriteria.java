package com.base.model.criteria;

import com.base.model.BookingHistory;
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
public class BookingHistoryCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long bookingId;
    private Long renterId;
    private Long ownerId;
    private Long changeById;
    private Integer state;
    private Integer status;

    public Specification<BookingHistory> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            if (getBookingId() != null) {
                predicates.add(cb.equal(root.get("booking").get("id"), getBookingId()));
            }
            if (getRenterId() != null) {
                predicates.add(cb.equal(root.get("booking").get("renter").get("id"), getRenterId()));
            }
            if (getOwnerId() != null) {
                predicates.add(cb.equal(root.get("booking").get("car").get("owner").get("id"), getOwnerId()));
            }
            if (getChangeById() != null) {
                predicates.add(cb.equal(root.get("changeBy").get("id"), getChangeById()));
            }
            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }
            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            query.orderBy(cb.desc(root.get("createdDate")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

