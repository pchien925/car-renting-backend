package com.base.request.setting;

import com.base.validation.SettingDataType;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;

@Getter
public class CreateSettingRequest {
    @NotEmpty(message = "Group name cannot be empty")
    private String groupName;

    @NotEmpty(message = "Key name cannot be empty")
    private String keyName;

    private String valueData;

    @NotEmpty(message = "Data type cannot be empty")
    @SettingDataType
    private String dataType;
}
