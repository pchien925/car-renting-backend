package com.base.request.car;

import org.springframework.web.multipart.MultipartFile;

public record CarFeatureCreateRequest (
    String name,
    String description,
    MultipartFile logo
) {}
