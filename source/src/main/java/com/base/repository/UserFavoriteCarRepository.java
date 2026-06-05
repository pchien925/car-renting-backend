package com.base.repository;

import com.base.model.UserFavoriteCar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserFavoriteCarRepository
        extends JpaRepository<UserFavoriteCar, Long>, JpaSpecificationExecutor<UserFavoriteCar> {

    boolean existsByUser_IdAndCar_Id(Long userId, Long carId);

    Optional<UserFavoriteCar> findByUser_IdAndCar_Id(Long userId, Long carId);
}
