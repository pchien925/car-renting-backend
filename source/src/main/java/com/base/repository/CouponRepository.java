package com.base.repository;

import com.base.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long>, JpaSpecificationExecutor<Coupon> {
    @Query("SELECT c FROM Coupon c WHERE c.code = :code AND c.user.id = :userId")
    Optional<Coupon> findByCodeAndUserId(@Param("code") String code, @Param("userId") Long userId);

    boolean existsByPromotion_IdAndUser_Id(Long promotionId, Long userId);

    long countByPromotion_Id(Long promotionId);

    boolean existsByCode(String code);
}

