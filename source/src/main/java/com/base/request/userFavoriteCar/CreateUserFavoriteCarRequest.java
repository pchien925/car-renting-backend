package com.base.request.userFavoriteCar;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class CreateUserFavoriteCarRequest {
    @NotNull(message = "Car id cannot be null")
    private Long carId;
}
