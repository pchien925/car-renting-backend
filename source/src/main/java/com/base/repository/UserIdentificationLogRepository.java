package com.base.repository;

import com.base.model.UserIdentificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserIdentificationLogRepository extends JpaRepository<UserIdentificationLog, Long>, JpaSpecificationExecutor<UserIdentificationLog> {
}

