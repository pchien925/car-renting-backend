package com.base.service.impl;

import com.base.dto.file.UploadFileDto;
import com.base.exception.BadRequestException;
import com.base.request.file.UploadFileRequest;
import com.base.service.ABasicService;
import com.base.service.FileService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ABasicService implements FileService {
    protected static final String[] UPLOAD_TYPES = new String[]{"LOGO", "AVATAR","IMAGE", "VIDEO", "DOCUMENT", "FEATURE", "IDENTIFICATION"};

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp",  // image
            "mp4", "mov", "avi",                   // video
            "pdf", "doc", "docx", "xls", "xlsx"   // document
    );

    @Value("${file.upload-dir}")
    private String rootDirectory;

    @Autowired
    private UserDetailServiceImpl userDetailServiceImpl;

    @Override
    public UploadFileDto storeFile(UploadFileRequest request) {
        String type = request.getType().toUpperCase();
        boolean isValidType = Arrays.asList(UPLOAD_TYPES).contains(type);
        if (!isValidType) {
            throw new BadRequestException("Invalid upload type: " + type);
        }

        MultipartFile file = request.getFile();
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Failed to store empty file.");
        }
        try {
            Long accountId = userDetailServiceImpl.getAddInfoFromToken().getAccountId();
            Path uploadPath = Paths.get(rootDirectory, type, String.valueOf(accountId))
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(request.getFile().getOriginalFilename()));
            String ext = FilenameUtils.getExtension(originalFileName);
            if (ext.isBlank()) {
                throw new BadRequestException("File must have an extension");
            }
            if (!ALLOWED_EXTENSIONS.contains(ext.toLowerCase())) {
                throw new BadRequestException("File extension not allowed: " + ext);
            }

            String fileName = RandomStringUtils.secure().nextAlphanumeric(10) + "." + ext;

            Path targetLocation = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            UploadFileDto dto = new UploadFileDto();
            // Result: AVATAR/123/uuid_name.png
            dto.setFilePath(type + "/" + accountId + "/" + fileName);
            return dto;

        } catch (IOException ex) {
            throw new BadRequestException("Could not store file. Please try again!");
        }
    }

    @Override
    public Resource downloadFile(String filePath) {
        try {
            Path root = Paths.get(rootDirectory).toAbsolutePath().normalize();
            Path targetPath = root.resolve(filePath).normalize();

            if (!targetPath.startsWith(root)) {
                throw new BadRequestException("Invalid file path access");
            }

            Resource resource = new UrlResource(targetPath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BadRequestException("File not found or not readable: " + filePath);
            }
        } catch (MalformedURLException e) {
            throw new BadRequestException("Error resolving file path");
        }
    }
}
