package com.base.repository;

import com.base.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {

    @Query("""
            select b from Booking b
            where b.car.id = :carId
            and b.status = 1
            and b.state <> :cancelledState
            and b.startDate < :endDate
            and b.endDate > :startDate
            """)
    List<Booking> findOverlaps(@Param("carId") Long carId,
                               @Param("startDate") Date startDate,
                               @Param("endDate") Date endDate,
                               @Param("cancelledState") Integer cancelledState);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.car.id = :carId " +
            "AND b.state <> :cancelledState " +
            "AND b.startDate < :endDate " +
            "AND b.endDate > :startDate")
    boolean existsBookingOverlapExceptCancelled(
            @Param("carId") Long carId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("cancelledState") Integer cancelledState
    );

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.car.id = :carId " +
            "AND b.status = 1 " +
            "AND b.state <> :cancelledState " +
            "AND b.endDate >= :date")
    boolean existsActiveBookingAfterDate(
            @Param("carId") Long carId,
            @Param("date") Date date,
            @Param("cancelledState") Integer cancelledState
    );

    List<Booking> findByPaymentStatusAndState(Integer paymentStatus, Integer state);

    @Query("SELECT b FROM Booking b WHERE b.paymentStatus = :unpaid " +
            "AND b.state = :pending " +
            "AND b.createdDate < :threshold " +
            "AND b.status = :active")
    List<Booking> findExpiredUnpaidBookings(@Param("unpaid") Integer unpaid,
                                            @Param("pending") Integer pending,
                                            @Param("threshold") Date threshold,
                                            @Param("active") Integer active);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    java.math.BigDecimal sumRevenueByCompletedBookings(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COUNT(b) FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Long countCompletedBookings(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT DISTINCT b.car.id FROM Booking b " +
            "WHERE b.state <> :cancelledState " +
            "AND b.startDate <= :endDate AND b.endDate >= :startDate")
    List<Long> findCarIdsWithBookingsInRange(
            @Param("cancelledState") Integer cancelledState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m-%d') AS day, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m-%d') " +
            "ORDER BY day")
    List<Object[]> sumRevenueGroupByDay(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m') AS month, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m') " +
            "ORDER BY month")
    List<Object[]> sumRevenueGroupByMonth(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%x-W%v') AS week, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%x-W%v') " +
            "ORDER BY week")
    List<Object[]> sumRevenueGroupByWeek(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y') AS year, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "WHERE b.state = :completedState " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y') " +
            "ORDER BY year")
    List<Object[]> sumRevenueGroupByYear(
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT b.state, COUNT(b) FROM Booking b " +
            "WHERE b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY b.state")
    List<Object[]> countByStateGrouped(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT a.lat, a.lon, COUNT(b) FROM Booking b " +
            "JOIN b.car car " +
            "JOIN car.address a " +
            "WHERE car.state = :carState " +
            "AND car.status = 1 " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND (:startDate IS NULL OR b.createdDate >= :startDate) " +
            "AND (:endDate IS NULL OR b.createdDate <= :endDate) " +
            "GROUP BY a.lat, a.lon")
    List<Object[]> countBookingsByCarLocation(
            @Param("carState") Integer carState,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueByOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COUNT(b) FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Long countCompletedBookingsByOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COUNT(b) FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Long countAllBookingsByOwner(
            @Param("ownerId") Long ownerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m-%d') AS day, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m-%d') " +
            "ORDER BY day")
    List<Object[]> sumRevenueGroupByDayForOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m') AS month, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y-%m') " +
            "ORDER BY month")
    List<Object[]> sumRevenueGroupByMonthForOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%x-W%v') AS week, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%x-W%v') " +
            "ORDER BY week")
    List<Object[]> sumRevenueGroupByWeekForOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT FUNCTION('DATE_FORMAT', b.createdDate, '%Y') AS year, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b) " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE_FORMAT', b.createdDate, '%Y') " +
            "ORDER BY year")
    List<Object[]> sumRevenueGroupByYearForOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT b.state, COUNT(b) FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY b.state")
    List<Object[]> countByStateGroupedByOwner(
            @Param("ownerId") Long ownerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT b.state, COUNT(b) FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.id = :carId " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY b.state")
    List<Object[]> countByStateForCar(
            @Param("carId") Long carId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT car.id, car.model.brand.name || ' ' || car.model.name, car.plateNumber, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b), car.ratingAverage, car.ratingCount " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY car.id, car.model.brand.name, car.model.name, car.plateNumber, car.ratingAverage, car.ratingCount " +
            "ORDER BY SUM(b.totalAmount) DESC")
    List<Object[]> findTopCarsByRevenueForOwner(
            @Param("ownerId") Long ownerId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT car.id, car.model.brand.name || ' ' || car.model.name, car.plateNumber, " +
            "COALESCE(SUM(b.totalAmount), 0), COUNT(b), car.ratingAverage, car.ratingCount " +
            "FROM Booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate " +
            "GROUP BY car.id, car.model.brand.name, car.model.name, car.plateNumber, car.ratingAverage, car.ratingCount " +
            "ORDER BY COUNT(b) DESC")
    List<Object[]> findTopCarsByBookingsForOwner(
            @Param("ownerId") Long ownerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
            "WHERE b.car.id = :carId " +
            "AND b.state = :completedState " +
            "AND b.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    BigDecimal sumRevenueByCarId(
            @Param("carId") Long carId,
            @Param("completedState") Integer completedState,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}

