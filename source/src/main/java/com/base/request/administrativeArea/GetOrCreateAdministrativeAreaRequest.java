package com.base.request.administrativeArea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;

@Getter
public class GetOrCreateAdministrativeAreaRequest {
    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotNull(message = "Kind cannot be null")
    private Integer kind; // 1: Province, 2: Ward, v.v.

    private Long parentId; // Bắt buộc nếu kind là Phường/Xã
}