package com.base.repository;

import com.base.model.HandoverFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface HandoverFeeRepository extends JpaRepository<HandoverFee, Long>, JpaSpecificationExecutor<HandoverFee> {
}
