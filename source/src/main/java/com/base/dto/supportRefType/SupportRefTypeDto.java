package com.base.dto.supportRefType;

import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupportRefTypeDto {
    @JsonWebString
    private Long id;
    private String entityName;
    private String displayName;
}