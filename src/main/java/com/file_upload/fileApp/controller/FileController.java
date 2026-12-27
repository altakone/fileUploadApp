package com.file_upload.fileApp.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.file_upload.fileApp.dto.file.FileRequest;
import com.file_upload.fileApp.dto.file.FileResponse;
import com.file_upload.fileApp.service.FileService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> uploadFile(@Valid @ModelAttribute FileRequest request) {
        return ResponseEntity.ok(fileService.upload(request.file(), request.filename()));
    }

   @GetMapping("")
    public ResponseEntity<List<FileResponse>> getFiles(
    @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
    
        return ResponseEntity.ok(fileService.getFiles(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> downloadFileById(@PathVariable @Positive int id) {
        Resource fileResource = fileService.getFileById(id);
        return ResponseEntity.ok()
        .header("Content-Disposition", ContentDisposition.attachment()
        .filename(fileResource.getFilename(), StandardCharsets.UTF_8).build().toString())
        .body(fileResource);


    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFileById(@PathVariable @Positive int id) {
        fileService.deleteFileById(id);
        return ResponseEntity.ok().build();
    }

}

    



