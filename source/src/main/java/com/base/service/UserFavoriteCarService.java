package com.base.service;

import com.base.dto.ResponseListDto;
import com.base.dto.userFavoriteCar.UserFavoriteCarDto;
import com.base.model.criteria.UserFavoriteCarCriteria;
import com.base.request.userFavoriteCar.CreateUserFavoriteCarRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserFavoriteCarService {
    UserFavoriteCarDto create(CreateUserFavoriteCarRequest request);

    void delete(Long carId);

    ResponseListDto<List<UserFavoriteCarDto>> myList(UserFavoriteCarCriteria criteria, Pageable pageable);
}
