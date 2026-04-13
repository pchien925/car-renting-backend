package com.base.request.car;

import java.util.List;

import com.base.dto.car.CarModelDto;

public record CarModelCreateRequest(
    List<CarModelDto> models
) {} 