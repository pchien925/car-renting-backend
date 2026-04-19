package com.base.repository;

import com.base.model.CarCalendarException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CarCalendarExceptionRepository extends JpaRepository<CarCalendarException, Long>, JpaSpecificationExecutor<CarCalendarException> {
}

