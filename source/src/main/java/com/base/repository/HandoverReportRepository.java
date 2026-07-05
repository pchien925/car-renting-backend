package com.base.repository;

import com.base.model.HandoverReport;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HandoverReportRepository extends JpaRepository<HandoverReport, Long>, JpaSpecificationExecutor<HandoverReport> {
    @EntityGraph(attributePaths = {"booking", "booking.renter", "booking.car", "booking.car.owner"})
    Optional<HandoverReport> findWithDetailsById(Long id);

    @Query("SELECT COUNT(hr) FROM HandoverReport hr WHERE hr.booking.id = :bookingId AND hr.reportType = :reportType")
    long countByBookingIdAndReportType(@Param("bookingId") Long bookingId, @Param("reportType") Integer reportType);

    @Query("SELECT hr FROM HandoverReport hr LEFT JOIN FETCH hr.fees WHERE hr.booking.id = :bookingId")
    List<HandoverReport> findByBookingIdWithFees(@Param("bookingId") Long bookingId);
}
