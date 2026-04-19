package com.base.repository;

import com.base.model.CarPricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CarPricingRepository extends JpaRepository<CarPricing, Long>, JpaSpecificationExecutor<CarPricing> {
    Optional<CarPricing> findByCarIdAndIsDefaultTrue(Long carId);
}

