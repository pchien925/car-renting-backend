package com.base.request.car;

import org.springframework.web.multipart.MultipartFile;

public record CarDocumentCreateRequest(
    MultipartFile imageFront,
    MultipartFile imageBack,
    String expiredDate,
    Integer type,
    Integer state
) {
    
}
