package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.ResponseListDto;
import com.base.dto.userFavoriteCar.UserFavoriteCarDto;
import com.base.model.criteria.UserFavoriteCarCriteria;
import com.base.request.userFavoriteCar.CreateUserFavoriteCarRequest;
import com.base.service.UserFavoriteCarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user-favorite-car")
@RequiredArgsConstructor
public class UserFavoriteCarController extends ABasicController {

    private final UserFavoriteCarService userFavoriteCarService;

    @PostMapping(value = "/create", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FAV_C')")
    public ApiResponse<UserFavoriteCarDto> create(@Valid @RequestBody CreateUserFavoriteCarRequest request) {
        return makeSuccessResponse(userFavoriteCarService.create(request), "Add car to favorite list successfully");
    }

    @DeleteMapping(value = "/delete/{carId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FAV_D')")
    public ApiResponse<String> delete(@PathVariable("carId") Long carId) {
        userFavoriteCarService.delete(carId);
        return makeSuccessResponse("Remove car from favorite list successfully");
    }

    @GetMapping(value = "/my-list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<ResponseListDto<List<UserFavoriteCarDto>>> myList(
            UserFavoriteCarCriteria criteria, Pageable pageable) {
        return makeSuccessResponse(userFavoriteCarService.myList(criteria, pageable),
                "Get my favorite car list successfully");
    }
}
