package com.base.dto.car;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class CarBrandDto {
    @NotEmpty(message = "name is required")
    String name;
    
    @NotNull(message = "logo is required")
    MultipartFile logo;
}
