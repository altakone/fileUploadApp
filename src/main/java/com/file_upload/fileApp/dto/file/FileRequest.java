package com.file_upload.fileApp.dto.file;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FileRequest(
        @NotNull MultipartFile file,
        @NotBlank @Size(max = 500) String filename
) {
}
