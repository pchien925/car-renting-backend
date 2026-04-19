package com.base.model.criteria;

import com.base.model.Car;
import jakarta.persistence.criteria.Predicate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CarCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String plateNumber;
    private String color;
    private Integer fuelType;
    private Integer transmissionType;
    private Long modelId;
    private Long ownerId;
    private Integer state;
    private Integer status;

    public Specification<Car> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(getPlateNumber())) {
                predicates.add(cb.like(cb.lower(root.get("plateNumber")), "%" + getPlateNumber().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(getColor())) {
                predicates.add(cb.like(cb.lower(root.get("color")), "%" + getColor().toLowerCase() + "%"));
            }

            if (getFuelType() != null) {
                predicates.add(cb.equal(root.get("fuelType"), getFuelType()));
            }

            if (getTransmissionType() != null) {
                predicates.add(cb.equal(root.get("transmissionType"), getTransmissionType()));
            }

            if (getModelId() != null) {
                predicates.add(cb.equal(root.get("model").get("id"), getModelId()));
            }

            if (getOwnerId() != null) {
                predicates.add(cb.equal(root.get("owner").get("id"), getOwnerId()));
            }

            if (getState() != null) {
                predicates.add(cb.equal(root.get("state"), getState()));
            }

            if (getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), getStatus()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

