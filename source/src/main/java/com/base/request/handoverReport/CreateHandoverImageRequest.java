package com.base.request.handoverReport;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateHandoverImageRequest {
    private String description;

    @NotBlank(message = "Image url cannot be blank")
    private String imageUrl;
}

