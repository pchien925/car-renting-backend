package com.base.repository;

import com.base.model.UserIdentification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserIdentificationRepository extends JpaRepository<UserIdentification, Long>, JpaSpecificationExecutor<UserIdentification> {
    boolean existsByUserAccountIdAndTypeAndIdNot(Long accountId, Integer type, Long id);
    boolean existsByUserAccountIdAndType(Long accountId, Integer type);

    @Query("SELECT ui FROM UserIdentification ui JOIN FETCH ui.user WHERE ui.id = :id")
    Optional<UserIdentification> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT COUNT(ui) FROM UserIdentification ui WHERE ui.state = :state")
    Long countByState(@Param("state") Integer state);
}

