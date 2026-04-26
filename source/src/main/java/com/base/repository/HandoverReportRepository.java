package com.base.repository;

import com.base.model.HandoverReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface HandoverReportRepository extends JpaRepository<HandoverReport, Long>, JpaSpecificationExecutor<HandoverReport> {
}

