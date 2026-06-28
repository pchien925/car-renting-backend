package com.base.model.criteria;

import com.base.model.Review;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ReviewCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long bookingId;
    private Long carId;
    private Long ownerId;
    private Integer carRating;
    private Integer ownerRating;
    private Integer status;
    private String comment;
    private Long renterAccountId;

    public Specification<Review> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (id != null) {
                predicates.add(cb.equal(root.get("id"), id));
            }

            if (bookingId != null) {
                predicates.add(cb.equal(root.get("booking").get("id"), bookingId));
            }
            if (carId != null) {
                predicates.add(cb.equal(root.get("booking").get("car").get("id"), carId));
            }
            if (ownerId != null) {
                predicates.add(cb.equal(root.get("booking").get("car").get("owner").get("id"), ownerId));
            }
            if (carRating != null) {
                predicates.add(cb.equal(root.get("carRating"), carRating));
            }
            if (ownerRating != null) {
                predicates.add(cb.equal(root.get("ownerRating"), ownerRating));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (StringUtils.hasText(comment)) {
                predicates.add(cb.like(cb.lower(root.get("comment")), "%" + comment.toLowerCase() + "%"));
            }
            if (renterAccountId != null) {
                predicates.add(cb.equal(root.get("booking").get("renter").get("account").get("id"), renterAccountId));
            }

            if (query != null) {
                query.orderBy(cb.desc(root.get("createdDate")));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}


