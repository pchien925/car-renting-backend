package com.base.service;

import com.base.request.car.CarModelCreateRequest;

public interface CarModelService {
    void createCarModel(String brandId, CarModelCreateRequest request);
}
