package com.base.dto.setting;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettingDto {
    @JsonWebString
    private Long id;
    private String groupName;
    private String keyName;
    private String valueData;
    private String dataType;
    private Boolean isSystem;
}
