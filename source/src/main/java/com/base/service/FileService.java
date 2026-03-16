package com.base.service;

import com.base.dto.file.UploadFileDto;
import com.base.request.file.UploadFileRequest;
import org.springframework.core.io.Resource;

public interface FileService {
    UploadFileDto storeFile(UploadFileRequest request);

    Resource downloadFile(String filePath);
}
