package com.base.repository;

import com.base.model.UserIdentification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserIdentificationRepository extends JpaRepository<UserIdentification, Long>, JpaSpecificationExecutor<UserIdentification> {
    boolean existsByUserIdAndType(Long userId, Integer type);

    boolean existsByUserIdAndIdNot(Long userId, Long id);
}

