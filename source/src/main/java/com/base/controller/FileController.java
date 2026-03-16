package com.base.controller;

import com.base.dto.ApiResponse;
import com.base.dto.file.UploadFileDto;
import com.base.request.file.UploadFileRequest;
import com.base.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/file")
public class FileController extends ABasicController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FILE_U')")
    public ApiResponse<UploadFileDto> upload(@Valid UploadFileRequest request) {
        UploadFileDto dto = fileService.storeFile(request);
        return makeSuccessResponse(dto, "File uploaded successfully");
    }

    /**
     * /api/v1/file/download?path=AVATAR/1/uuid_name.png
     */
    @GetMapping("/download/{*filePath}")
    public ResponseEntity<Resource> download(@PathVariable String filePath) {
        String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        Resource resource = fileService.downloadFile(cleanPath);

        String contentType = "application/octet-stream";
        try {
            contentType = Files.probeContentType(Paths.get(resource.getURI()));
        } catch (IOException e) {
            // Fallback to binary stream
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}