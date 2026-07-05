package com.base.model.criteria;

import com.base.constant.BaseConstant;
import com.base.model.Booking;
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
    private Long id;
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

    // ── Tọa độ & Bán kính tìm kiếm ───────────────────────────────────────────
    private BigDecimal lat;
    private BigDecimal lon;
    private Double maxDistanceKm;
    private Integer size;

    // ─────────────────────────────────────────────────────────────────────────

    private boolean needsAddressJoin() {
        return getProvinceId() != null
                || getWardId() != null
                || StringUtils.hasText(getAddress())
                || (getLat() != null && getLon() != null && getMaxDistanceKm() != null);
    }

    public Specification<Car> getCriteria() {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            assert query != null;
            query.distinct(true);

            if (getId() != null) {
                predicates.add(cb.equal(root.get("id"), getId()));
            }

            // ── Thông tin cơ bản ──────────────────────────────────────────────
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

            if (getIsDriverRent() != null) {
                predicates.add(cb.equal(root.get("isDriverRent"), getIsDriverRent()));
            }

            // ── Model: số ghế & brand ─────────────────────────────────────────
            if (getSeatCount() != null) {
                predicates.add(cb.equal(root.get("model").get("seatCount"), getSeatCount()));
            }

            if (getBrandId() != null) {
                predicates.add(cb.equal(root.get("model").get("brand").get("id"), getBrandId()));
            }

            if (needsAddressJoin()) {
                Join<Object, Object> addressJoin = root.join("address", JoinType.LEFT);

                if (getProvinceId() != null) {
                    predicates.add(cb.equal(addressJoin.get("province").get("id"), getProvinceId()));
                }

                if (getWardId() != null) {
                    predicates.add(cb.equal(addressJoin.get("ward").get("id"), getWardId()));
                }

                if (StringUtils.hasText(getAddress())) {
                    predicates.add(cb.like(cb.lower(addressJoin.get("address")),
                            "%" + getAddress().toLowerCase() + "%"));
                }

                // ── Tìm theo bán kính (Bounding Box) ──────────────────────────
                // Dùng xấp xỉ bounding box: nhanh, không cần hàm DB đặc biệt.
                // Sai số chấp nhận được ở khoảng cách < 50km.
                if (getLat() != null && getLon() != null && getMaxDistanceKm() != null && getMaxDistanceKm() > 0) {
                    double km       = getMaxDistanceKm();
                    double centerLat = getLat().doubleValue();
                    double centerLon = getLon().doubleValue();

                    double deltaLat = km / 111.0;
                    double deltaLon = km / (111.0 * Math.cos(Math.toRadians(centerLat)));

                    predicates.add(cb.between(
                            addressJoin.<BigDecimal>get("lat").as(Double.class),
                            centerLat - deltaLat,
                            centerLat + deltaLat));

                    predicates.add(cb.between(
                            addressJoin.<BigDecimal>get("lon").as(Double.class),
                            centerLon - deltaLon,
                            centerLon + deltaLon));
                }
            }

            // ── Khoảng giá ───────────────────────────────────────────────────
            // Tồn tại ít nhất 1 CarPricing ACTIVE có dailyRate nằm trong khoảng
            // [minPrice, maxPrice] VÀ overlap với khoảng ngày tìm kiếm
            // (nếu có startDate/endDate). Nếu không truyền ngày, lấy tất cả
            // pricing active của xe.
            if (getMinPrice() != null || getMaxPrice() != null) {
                Subquery<Long> pricingSub = query.subquery(Long.class);
                Root<CarPricing> pricingRoot = pricingSub.from(CarPricing.class);

                List<Predicate> pricePreds = new ArrayList<>();
                pricePreds.add(cb.equal(pricingRoot.get("car").get("id"), root.get("id")));
                pricePreds.add(cb.equal(pricingRoot.get("status"), BaseConstant.STATUS_ACTIVE));
                if (getMinPrice() != null) {
                    pricePreds.add(cb.greaterThanOrEqualTo(pricingRoot.get("dailyRate"), getMinPrice()));
                }
                if (getMaxPrice() != null) {
                    pricePreds.add(cb.lessThanOrEqualTo(pricingRoot.get("dailyRate"), getMaxPrice()));
                }

                // Nếu có khoảng ngày, pricing chỉ cần overlap với BẤT KỲ ngày nào
                // trong khoảng [startDate, endDate] là đủ (strict boundary, đồng
                // nhất với logic của BookingRepository).
                if (getStartDate() != null && getEndDate() != null) {
                    pricePreds.add(cb.lessThan(pricingRoot.get("startDate"), getEndDate()));
                    pricePreds.add(cb.greaterThan(pricingRoot.get("endDate"), getStartDate()));
                }

                pricingSub.select(pricingRoot.get("id"))
                        .where(pricePreds.toArray(new Predicate[0]));

                predicates.add(cb.exists(pricingSub));
            }

            // ── Loại trừ xe không available trong khoảng ngày ─────────────────
            if (getStartDate() != null && getEndDate() != null) {
                Subquery<Long> calSub = query.subquery(Long.class);
                Root<CarCalendarException> ex = calSub.from(CarCalendarException.class);

                calSub.select(ex.get("id"))
                        .where(
                                cb.equal(ex.get("car").get("id"), root.get("id")),
                                cb.lessThan(ex.get("startDate"), getEndDate()),
                                cb.greaterThan(ex.get("endDate"), getStartDate()));

                predicates.add(cb.not(cb.exists(calSub)));

                Subquery<Long> bookSub = query.subquery(Long.class);
                Root<Booking> b = bookSub.from(Booking.class);

                bookSub.select(b.get("id"))
                        .where(
                                cb.equal(b.get("car").get("id"), root.get("id")),
                                cb.equal(b.get("status"), BaseConstant.STATUS_ACTIVE),
                                cb.notEqual(b.get("state"), BaseConstant.BOOKING_STATE_CANCELLED),
                                cb.lessThan(b.get("startDate"), getEndDate()),
                                cb.greaterThan(b.get("endDate"), getStartDate()));

                predicates.add(cb.not(cb.exists(bookSub)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}