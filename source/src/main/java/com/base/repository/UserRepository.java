package com.base.repository;

import com.base.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findFirstByPhone(String phone);
    Optional<User> findFirstByAccount_Id(Long accountId);

    @Query("SELECT COUNT(u) FROM User u WHERE u.kind IN :kinds " +
            "AND u.createdDate BETWEEN :startDate AND :endDate")
    Long countNewUsersByKinds(
            @Param("kinds") List<Integer> kinds,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
}