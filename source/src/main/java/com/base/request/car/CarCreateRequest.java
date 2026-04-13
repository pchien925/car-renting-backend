package com.base.request.car;

import java.math.BigDecimal;
import java.util.List;

public record CarCreateRequest(
    String plateNumber,
    String color,
    String yearProduced,
    String description,
    BigDecimal fuelConsumption,
    Integer transmission,
    Integer fuelType,
    Boolean isDriverRent,
    Long modelId,
    CarDocumentCreateRequest carDocument,
    List<CarImageCreateRequest> images,
    List<Long> features,
    CarPricingCreateRequest pricing
) {}
