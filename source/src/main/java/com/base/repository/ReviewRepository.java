package com.base.repository;

import com.base.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    @Query("SELECT COALESCE(AVG(r.ownerRating), 0.0) FROM Review r " +
            "JOIN r.booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.status = 1 " +
            "AND r.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Double avgOwnerRatingByOwner(
            @Param("ownerId") Long ownerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COUNT(r) FROM Review r " +
            "JOIN r.booking b " +
            "JOIN b.car car " +
            "WHERE car.owner.id = :ownerId " +
            "AND b.status = 1 " +
            "AND r.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Long countReviewsByOwner(
            @Param("ownerId") Long ownerId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COALESCE(AVG(r.carRating), 0.0) FROM Review r " +
            "JOIN r.booking b " +
            "JOIN b.car car " +
            "WHERE car.id = :carId " +
            "AND b.status = 1 " +
            "AND r.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Double avgCarRatingByCarId(
            @Param("carId") Long carId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT COUNT(r) FROM Review r " +
            "JOIN r.booking b " +
            "JOIN b.car car " +
            "WHERE car.id = :carId " +
            "AND b.status = 1 " +
            "AND r.status = 1 " +
            "AND b.createdDate BETWEEN :startDate AND :endDate")
    Long countReviewsByCarId(
            @Param("carId") Long carId,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}

