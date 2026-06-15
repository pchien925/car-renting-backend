// repository/TransactionRepository.java
package com.base.repository;

import com.base.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long>,
        JpaSpecificationExecutor<Transaction> {

    Optional<Transaction> findByGatewayTxnRef(String gatewayTxnRef);

    List<Transaction> findByBooking_IdAndState(Long bookingId, Integer state);

    Optional<Transaction> findByBooking_IdAndTypeAndState(Long bookingId, Integer type, Integer state);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.booking.id = :bookingId
          AND t.state = :state
          AND t.direction = :direction
    """)
    java.math.BigDecimal sumAmountByBookingAndStateAndDirection(
            @Param("bookingId") Long bookingId,
            @Param("state") Integer state,
            @Param("direction") Integer direction);

    boolean existsByBooking_IdAndTypeAndState(Long bookingId, Integer type, Integer state);

    List<Transaction> findByBooking_IdAndType(Long bookingId, Integer type);

    Optional<Transaction> findFirstByBooking_IdAndTypeOrderByCreatedDateDesc(Long bookingId, Integer type);

    @EntityGraph(attributePaths = {"booking"})
    @Query("""
        SELECT t FROM Transaction t
        JOIN t.booking b
        WHERE t.type = :refundType
          AND b.paymentStatus = :paymentStatus
          AND b.state = :bookingState
        ORDER BY t.createdDate DESC
    """)
    Page<Transaction> findRefundRequests(
            @Param("refundType") Integer refundType,
            @Param("paymentStatus") Integer paymentStatus,
            @Param("bookingState") Integer bookingState,
            Pageable pageable);
}
