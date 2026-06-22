package com.base.repository;

import com.base.model.SupportRefTypeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportRefTypeCategoryRepository extends JpaRepository<SupportRefTypeCategory, Long>, JpaSpecificationExecutor<SupportRefTypeCategory> {
    boolean existsByCategoryIdAndRefTypeId(Long categoryId, Long refTypeId);

    @Modifying
    int deleteByCategoryIdAndRefTypeId(Long categoryId, Long refTypeId);
}