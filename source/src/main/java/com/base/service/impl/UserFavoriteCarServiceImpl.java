package com.base.service.impl;

import com.base.constant.BaseConstant;
import com.base.dto.ResponseListDto;
import com.base.dto.userFavoriteCar.UserFavoriteCarDto;
import com.base.exception.BadRequestException;
import com.base.exception.ErrorCode;
import com.base.exception.NotFoundException;
import com.base.mapper.UserFavoriteCarMapper;
import com.base.model.Car;
import com.base.model.User;
import com.base.model.UserFavoriteCar;
import com.base.model.criteria.UserFavoriteCarCriteria;
import com.base.repository.CarRepository;
import com.base.repository.UserFavoriteCarRepository;
import com.base.repository.UserRepository;
import com.base.request.userFavoriteCar.CreateUserFavoriteCarRequest;
import com.base.service.ABasicService;
import com.base.service.UserFavoriteCarService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserFavoriteCarServiceImpl extends ABasicService implements UserFavoriteCarService {

    private final UserFavoriteCarRepository userFavoriteCarRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final UserFavoriteCarMapper userFavoriteCarMapper;

    @Override
    @Transactional
    public UserFavoriteCarDto create(CreateUserFavoriteCarRequest request) {
        User currentUser = getCurrentSessionUser();

        if (!BaseConstant.USER_KIND_RENTER.equals(currentUser.getKind())) {
            throw new BadRequestException("Only renters can add cars to favorite list",
                    ErrorCode.USER_FAVORITE_CAR_ERROR_ONLY_RENTER);
        }

        Car car = carRepository.findById(request.getCarId())
                .orElseThrow(() -> new NotFoundException("Car not found", ErrorCode.CAR_NOT_FOUND));

        if (userFavoriteCarRepository.existsByUser_IdAndCar_Id(currentUser.getId(), request.getCarId())) {
            throw new BadRequestException("Car is already in your favorite list",
                    ErrorCode.USER_FAVORITE_CAR_ERROR_ALREADY_FAVORITED);
        }

        UserFavoriteCar favorite = new UserFavoriteCar();
        favorite.setUser(currentUser);
        favorite.setCar(car);
        favorite.setStatus(BaseConstant.STATUS_ACTIVE);

        UserFavoriteCar saved = userFavoriteCarRepository.save(favorite);
        return userFavoriteCarMapper.fromEntityToDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long carId) {
        User currentUser = getCurrentSessionUser();

        UserFavoriteCar favorite = userFavoriteCarRepository
                .findByUser_IdAndCar_Id(currentUser.getId(), carId)
                .orElseThrow(() -> new NotFoundException("Favorite car not found",
                        ErrorCode.USER_FAVORITE_CAR_ERROR_NOT_FOUND));

        userFavoriteCarRepository.delete(favorite);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseListDto<List<UserFavoriteCarDto>> myList(UserFavoriteCarCriteria criteria, Pageable pageable) {
        criteria.setUserId(getCurrentSessionUser().getId());

        Page<UserFavoriteCar> page = userFavoriteCarRepository.findAll(criteria.getCriteria(), pageable);
        return ResponseListDto.<List<UserFavoriteCarDto>>builder()
                .content(userFavoriteCarMapper.fromEntityToDtoList(page.getContent()))
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();
    }

    private User getCurrentSessionUser() {
        Long accountId = getCurrentUser();
        return userRepository.findFirstByAccount_Id(accountId)
                .orElseThrow(() -> new NotFoundException("User not found", ErrorCode.USER_ERROR_NOT_FOUND));
    }
}
