package com.base.request.car;

import java.util.List;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;

public record CarModelCreateRequest(
    @NotEmpty(message = "models is required")
    List<CarModelItemRequest> models
) {
    @AssertTrue(message = "each model must have name and seat count")
    public boolean isModelsValid() {
        if (models == null) {
            return true;
        }

        for (CarModelItemRequest item : models) {
            if (item.name() == null || item.name().isBlank()) {
                return false;
            }

            if (item.seatCount() == null) {
                return false;
            }
        }

        return true;
    }
}
