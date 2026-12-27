package com.file_upload.fileApp.service.IService;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.file_upload.fileApp.dto.file.FileResponse;

public interface IFileService {
    FileResponse upload(MultipartFile file, String fileName);
    List<FileResponse> getFiles(Pageable pageable);
    Resource getFileById(int id);
    void deleteFileById(int id);
   

}
