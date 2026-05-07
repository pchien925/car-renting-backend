package com.base.repository;

import com.base.model.CarPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Optional;

@Repository
public interface CarPricingRepository extends JpaRepository<CarPricing, Long>, JpaSpecificationExecutor<CarPricing> {
    Optional<CarPricing> findByCarIdAndIsDefaultTrue(Long carId);

    Optional<CarPricing> findByCarIdAndIsDefaultTrueAndStatus(Long carId, Integer status);

    Optional<CarPricing> findFirstByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatusOrderByIsDefaultAscStartDateDescEndDateDesc(
            Long carId,
            Date bookingDateStart,
            Date bookingDateEnd,
            Integer status
    );
}

