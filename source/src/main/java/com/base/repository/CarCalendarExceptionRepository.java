package com.base.repository;

import com.base.model.CarCalendarException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface CarCalendarExceptionRepository extends JpaRepository<CarCalendarException, Long>, JpaSpecificationExecutor<CarCalendarException> {
	@Query("""
			select case when count(c) > 0 then true else false end
			from CarCalendarException c
			where c.car.id = :carId
			  and c.status = 1
			  and c.startDate <= :endDate
			  and c.endDate >= :startDate
			""")
	boolean existsOverlap(@Param("carId") Long carId,
						  @Param("startDate") Date startDate,
						  @Param("endDate") Date endDate);

	@Query("""
			select case when count(c) > 0 then true else false end
			from CarCalendarException c
			where c.car.id = :carId
			  and c.status = 1
			  and c.id <> :excludeId
			  and c.startDate <= :endDate
			  and c.endDate >= :startDate
			""")
	boolean existsOverlapExceptId(@Param("carId") Long carId,
								 @Param("startDate") Date startDate,
								 @Param("endDate") Date endDate,
								 @Param("excludeId") Long excludeId);
}

