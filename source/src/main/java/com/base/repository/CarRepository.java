package com.base.repository;

import com.base.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {
    boolean existsByFeatures_Id(Long featureId);

    boolean existsByModel_Id(Long modelId);

    boolean existsByPlateNumber(String plateNumber);

    boolean existsByPlateNumberAndIdNot(String plateNumber, Long id);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.state = :state AND c.status = 1")
    Long countByState(@Param("state") Integer state);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.owner.id = :ownerId AND c.status = 1")
    Long countByOwnerId(@Param("ownerId") Long ownerId);

    @Query("SELECT COUNT(c) FROM Car c WHERE c.owner.id = :ownerId AND c.state = :state AND c.status = 1")
    Long countByOwnerIdAndState(@Param("ownerId") Long ownerId, @Param("state") Integer state);

    @Query("SELECT c.id, c.model.brand.name || ' ' || c.model.name, c.plateNumber, " +
            "c.ratingAverage, c.ratingCount " +
            "FROM Car c " +
            "WHERE c.owner.id = :ownerId AND c.status = 1")
    List<Object[]> findCarBasicInfoByOwnerId(@Param("ownerId") Long ownerId);
}
