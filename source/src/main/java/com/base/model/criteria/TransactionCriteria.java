package com.base.model.criteria;

import com.base.model.Transaction;
import jakarta.persistence.criteria.Predicate;
import lombok.Data;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

@Data
public class TransactionCriteria {

    private Long id;
    private Long bookingId;
    private Integer status;
    private Integer type;
    private Integer gateway;
    private Long renterId;

    public Specification<Transaction> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (id != null) {
                predicates.add(cb.equal(root.get("id"), id));
            }

            if (bookingId != null) {
                predicates.add(cb.equal(root.get("booking").get("id"), bookingId));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (gateway != null) {
                predicates.add(cb.equal(root.get("gateway"), gateway));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("state"), status));
            }
            if (renterId != null) {
                predicates.add(cb.equal(root.get("booking").get("renter").get("id"), renterId));
            }


            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}