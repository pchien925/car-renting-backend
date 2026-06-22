package com.base.repository;

import com.base.model.SupportRefType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SupportRefTypeRepository extends JpaRepository<SupportRefType, Long>, JpaSpecificationExecutor<SupportRefType> {
    boolean existsByEntityName(String entityName);
}