package com.base.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.base.model.CarFeature;

@Repository
public interface CarFeatureRepository extends JpaRepository<CarFeature, Long>, JpaSpecificationExecutor<CarFeature> {
    
}
