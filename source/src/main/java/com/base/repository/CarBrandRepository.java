package com.base.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.base.model.CarBrand;

@Repository
public interface CarBrandRepository extends JpaRepository<CarBrand, Long>, JpaSpecificationExecutor<CarBrand>{
    
}
