package com.base.request.setting;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UpdateSettingRequest {
    @NotNull(message = "Id cannot be null")
    private Long id;
    private String valueData;
}
