package com.base.request.file;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@Builder
public class UploadFileRequest {
    @NotEmpty(message = "type is required")
    private String type;

    @NotNull(message = "file is required")
    private MultipartFile file;
}
