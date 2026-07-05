package com.base.repository;

import com.base.model.HandoverFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface HandoverFeeRepository extends JpaRepository<HandoverFee, Long>, JpaSpecificationExecutor<HandoverFee> {

    @Query("SELECT COALESCE(SUM(hf.amount), 0) FROM HandoverFee hf JOIN hf.report hr WHERE hr.booking.id = :bookingId AND hr.reportType = :reportType")
    BigDecimal sumFeesByBookingIdAndReportType(@Param("bookingId") Long bookingId, @Param("reportType") Integer reportType);
}
