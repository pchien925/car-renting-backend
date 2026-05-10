package com.base.model.criteria;

import com.base.model.Car;
import com.base.model.CarCalendarException;
import com.base.model.CarPricing;
import jakarta.persistence.criteria.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CarCriteria implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // ── Existing ──────────────────────────────────────────────────────────────
    private String plateNumber;
    private String color;
    private Integer fuelType;
    private Integer transmissionType;
    private Long modelId;
    private Long ownerId;
    private Integer state;
    private Integer status;

    // ── Địa chỉ ───────────────────────────────────────────────────────────────
    private Long provinceId;
    private Long districtId;
    private Long wardId;
    private String address;

    // ── Khoảng giá ────────────────────────────────────────────────────────────
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    // ── Số ghế ────────────────────────────────────────────────────────────────
    private Integer seatCount;

    // ── Brand ─────────────────────────────────────────────────────────────────
    private Long brandId;

    // ── Có tài xế ─────────────────────────────────────────────────────────────
    private Boolean isDriverRent;

    // ── Khoảng ngày không available ───────────────────────────────────────────
    private Date startDate;
    private Date endDate;

    public Specification<Car> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            assert query != null;
            query.distinct(true);

            // ── Existing ──────────────────────────────────────────────────────
            if (StringUtils.hasText(getPlateNumber())) {
                predicates.add(cb.like(cb.lower(root.get("plateNumber")),
                        "%" + getPlateNumber().toLowerCase() + "%"));
            }

            if (StringUtils.hasText(getColor())) {
                predicates.add(cb.like(cb.lower(root.get("color")),
                        "%" + getColor().toLowerCase() + "%"));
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

            // ── Có tài xế ─────────────────────────────────────────────────────
            if (getIsDriverRent() != null) {
                predicates.add(cb.equal(root.get("isDriverRent"), getIsDriverRent()));
            }

            // ── Số ghế ────────────────────────────────────────────────────────
            // car → model → seatCount
            if (getSeatCount() != null) {
                predicates.add(cb.equal(root.get("model").get("seatCount"), getSeatCount()));
            }

            // ── Brand ─────────────────────────────────────────────────────────
            // car → model → brand → id
            if (getBrandId() != null) {
                predicates.add(cb.equal(root.get("model").get("brand").get("id"), getBrandId()));
            }

            // ── Địa chỉ ───────────────────────────────────────────────────────
            // car → address → province / district / ward
            if (getProvinceId() != null || getDistrictId() != null || getWardId() != null || StringUtils.hasText(getAddress())) {
                Join<Object, Object> address = root.join("address", JoinType.LEFT);

                if (getProvinceId() != null) {
                    predicates.add(cb.equal(address.get("province").get("id"), getProvinceId()));
                }
                if (getDistrictId() != null) {
                    predicates.add(cb.equal(address.get("district").get("id"), getDistrictId()));
                }
                if (getWardId() != null) {
                    predicates.add(cb.equal(address.get("ward").get("id"), getWardId()));
                }
                if (StringUtils.hasText(getAddress())) {
                    predicates.add(cb.like(cb.lower(address.get("address")),
                            "%" + getAddress().toLowerCase() + "%"));
                }
            }

            // ── Khoảng giá ────────────────────────────────────────────────────────────
            // Ưu tiên: pricing có startDate <= startDate AND endDate >= endDate
            // Fallback: isDefault = true nếu không có pricing theo ngày
            if (getMinPrice() != null || getMaxPrice() != null) {
                Subquery<Long> pricingSub = query.subquery(Long.class);
                Root<CarPricing> pricingRoot = pricingSub.from(CarPricing.class);

                // Điều kiện giá (dùng chung cho cả 2 nhánh)
                List<Predicate> priceRange = new ArrayList<>();
                priceRange.add(cb.equal(pricingRoot.get("car").get("id"), root.get("id")));
                if (getMinPrice() != null) {
                    priceRange.add(cb.greaterThanOrEqualTo(pricingRoot.get("dailyRate"), getMinPrice()));
                }
                if (getMaxPrice() != null) {
                    priceRange.add(cb.lessThanOrEqualTo(pricingRoot.get("dailyRate"), getMaxPrice()));
                }

                Predicate byDateRange;
                Predicate byDefault;

                if (getStartDate() != null && getEndDate() != null) {
                    // Có ngày → lấy pricing giao với khoảng [startDate, endDate]
                    byDateRange = cb.and(
                            cb.lessThanOrEqualTo(pricingRoot.get("startDate"), getStartDate()),
                            cb.greaterThanOrEqualTo(pricingRoot.get("endDate"), getEndDate())
                    );
                } else {
                    // Không có ngày → bỏ điều kiện date, chỉ xét isDefault
                    byDateRange = cb.disjunction(); // false — không match nhánh này
                }

                // Fallback: isDefault = true AND không có pricing theo ngày nào tồn tại
                Subquery<Long> hasDatePricingSub = query.subquery(Long.class);
                Root<CarPricing> hasDatePricingRoot = hasDatePricingSub.from(CarPricing.class);
                hasDatePricingSub.select(hasDatePricingRoot.get("id"))
                        .where(
                                cb.equal(hasDatePricingRoot.get("car").get("id"), root.get("id")),
                                getStartDate() != null && getEndDate() != null
                                        ? cb.and(
                                        cb.lessThanOrEqualTo(hasDatePricingRoot.get("startDate"), getStartDate()),
                                        cb.greaterThanOrEqualTo(hasDatePricingRoot.get("endDate"), getEndDate())
                                )
                                        : cb.disjunction()
                        );

                byDefault = cb.and(
                        cb.equal(pricingRoot.get("isDefault"), true),
                        cb.not(cb.exists(hasDatePricingSub))
                );

                pricingSub.select(pricingRoot.get("id"))
                        .where(
                                cb.and(
                                        cb.and(priceRange.toArray(new Predicate[0])),
                                        cb.or(byDateRange, byDefault)
                                )
                        );

                predicates.add(cb.exists(pricingSub));
            }

            // ── Khoảng ngày không available ───────────────────────────────────
            // Loại trừ xe có CarCalendarException giao với [startDate, endDate]:
            //   exception.startDate <= endDate AND exception.endDate >= startDate
            if (getStartDate() != null && getEndDate() != null) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<CarCalendarException> ex = sub.from(CarCalendarException.class);

                sub.select(ex.get("id"))
                        .where(
                                cb.equal(ex.get("car").get("id"), root.get("id")),
                                cb.lessThanOrEqualTo(ex.get("startDate"), getEndDate()),
                                cb.greaterThanOrEqualTo(ex.get("endDate"), getStartDate())
                        );

                predicates.add(cb.not(cb.exists(sub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}