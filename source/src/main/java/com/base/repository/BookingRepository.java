package com.base.repository;

import com.base.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {

    @Query("""
            select b from Booking b
            where b.car.id = :carId
              and b.status = 1
              and b.state <> :cancelledState
              and b.startDate <= :endDate
              and b.endDate >= :startDate
            """)
    List<Booking> findOverlaps(@Param("carId") Long carId,
                               @Param("startDate") Date startDate,
                               @Param("endDate") Date endDate,
                               @Param("cancelledState") Integer cancelledState);
}

