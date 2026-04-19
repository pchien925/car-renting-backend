package com.base.repository;

import com.base.model.CarVerifyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CarVerifyLogRepository extends JpaRepository<CarVerifyLog, Long>, JpaSpecificationExecutor<CarVerifyLog> {
}

