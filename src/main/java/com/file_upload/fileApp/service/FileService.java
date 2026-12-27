package com.file_upload.fileApp.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.file_upload.fileApp.dao.FileDao;
import com.file_upload.fileApp.dto.file.FileResponse;
import com.file_upload.fileApp.entity.File;
import com.file_upload.fileApp.entity.User;
import com.file_upload.fileApp.security.AppException;
import com.file_upload.fileApp.security.SecurityUtil;
import com.file_upload.fileApp.service.IService.IFileService;
import com.file_upload.fileApp.types.FileSizeAndCount;

import jakarta.transaction.Transactional;

@Service
public class FileService  implements IFileService {
    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            // Doküman & Ofis
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx", ".txt", ".csv", ".rtf", ".odt", ".ods",

            // Görsel
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".svg", ".heic",

            // Ses & Video
            ".mp3", ".wav", ".ogg", ".m4a", ".mp4", ".mov", ".avi", ".mkv", ".webm",

            // Arşiv
            ".zip", ".rar", ".7z", ".tar", ".gz"
    );


    @Value("${file.max-size}")
    private long maxFileSize;

    @Value("${user_limit.max-files}")
    private int maxFilesPerUser;

    @Value("${user_limit.max-total-size}")
    private long maxTotalSizePerUser;

    
    // Fields a client may sort by
    private static final List<String> SORTABLE_FIELDS = List.of("id", "fileName", "createdAt", "updatedAt");

    private final FileDao fileDao;
    private final SecurityUtil securityUtil;
    private final Path uploadDir;

    public FileService(FileDao fileDao, SecurityUtil securityUtil,
                       @Value("${file.upload-dir}") String uploadDir) {
        this.fileDao = fileDao;
        this.securityUtil = securityUtil;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        // Create the folder at startup, so a bad path or missing permission shows up right away
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create upload directory: " + this.uploadDir, e);
        }
    }


    @Override
    @Transactional
    public FileResponse upload(MultipartFile file, String fileName) {
        User user = securityUtil.getCurrentUser();
        if(user == null){
            throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
        }

        FileSizeAndCount fileSizeAndCount = fileDao.getUserTotalFileSizeAndCount(user);
        long currentTotalSize = fileSizeAndCount.totalSize();
        int currentFileCount = fileSizeAndCount.totalCount();

        if(currentFileCount >= maxFilesPerUser){
            throw new AppException(HttpStatus.BAD_REQUEST, "You have reached the maximum number of files allowed: " + maxFilesPerUser);
        }

        if(currentTotalSize >= maxTotalSizePerUser){
            throw new AppException(HttpStatus.BAD_REQUEST, "You have reached your total storage limit of " + maxTotalSizePerUser + " bytes.");
        }

        if(file == null || file.isEmpty()){
            throw new AppException(HttpStatus.BAD_REQUEST, "File is empty.");
        }
        // file yükleme işlemi için dosya uzantısını kontrol et
        String originalFilename = file.getOriginalFilename();
        int dotIndex = originalFilename == null ? -1 : originalFilename.lastIndexOf(".");
        if (dotIndex < 0) {
            throw new AppException(HttpStatus.BAD_REQUEST, "File has no extension.");
        }
        String fileExtension = originalFilename.substring(dotIndex).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
            throw new AppException(HttpStatus.BAD_REQUEST, "File type not allowed.");
        }
        long fileSize = file.getSize();
        if (fileSize <= 0) {
            throw new AppException(HttpStatus.BAD_REQUEST, "File size must be greater than zero.");
        }
        if (fileSize > maxFileSize) {
            throw new AppException(HttpStatus.BAD_REQUEST, "File size exceeds the maximum limit of " + maxFileSize + " bytes.");
        }
        if (currentTotalSize + fileSize > maxTotalSizePerUser) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Uploading this file would exceed your total storage limit of " + maxTotalSizePerUser + " bytes.");
        }
        // file name to uuid + ext
        String uuid = java.util.UUID.randomUUID().toString();
        String newFileName = uuid + fileExtension;
        try {
            Path uploadPath = uploadDir.resolve(newFileName);
            Files.createDirectories(uploadPath.getParent());
            file.transferTo(uploadPath);
        } catch (Exception e) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "File upload failed.");
        }
        // file add to database
        File newFile = new File(fileName, newFileName, fileSize, LocalDateTime.now(), LocalDateTime.now());

        newFile.setOwner(user);

        File saved_file = fileDao.save(newFile);

        return new FileResponse(saved_file.getId(), saved_file.getFileName(), saved_file.getFileId(), saved_file.getSize(), saved_file.getCreatedAt(), saved_file.getUpdatedAt());

    }

    @Override
    @Transactional
    public List<FileResponse> getFiles(Pageable pageable) {
        User user = securityUtil.getCurrentUser();
        if(user == null) {
            throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
        }

        if(pageable == null){
            throw new AppException(HttpStatus.BAD_REQUEST, "Pageable is null.");
        }

        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new AppException(HttpStatus.BAD_REQUEST, "Cannot sort by: " + order.getProperty());
            }
        }
        if (pageable.getOffset() > Integer.MAX_VALUE) {
            throw new AppException(HttpStatus.BAD_REQUEST, "Page number is too large.");
        }
        List<File> files = fileDao.findByOwnerId(securityUtil.getCurrentUserId(), pageable);
        if (files == null || files.isEmpty()) {
            throw new AppException(HttpStatus.NOT_FOUND, "Files not found.");
        }

        List<FileResponse> responses = new ArrayList<>();
        for (File file : files) {
            responses.add(new FileResponse(
                file.getId(),
                file.getFileName(),
                file.getFileId(),
                file.getSize(),
                file.getCreatedAt(),
                file.getUpdatedAt()
            ));
        }
        return responses;



    }

    @Override
    public Resource getFileById(int id) {
        User user = securityUtil.getCurrentUser();
        if(user == null) {
            throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
        }
        File file = fileDao.findFileWithUserByFileId(id);
        if(file == null){
            throw new AppException(HttpStatus.NOT_FOUND, "File not found.");
        }
        if(user.getId() != file.getOwner().getId()){
            throw new AppException(HttpStatus.FORBIDDEN, "You are not allowed to access this file.");
        }
        

         try {
        Path filePath = uploadDir.resolve(file.getFileId()).normalize();
        String ext = file.getFileId().substring(file.getFileId().lastIndexOf("."));
        String name = file.getFileName();
        // İsim uzantısız kaydedildiyse uzantıyı ekle
        String downloadName = name.toLowerCase().endsWith(ext) ? name : name + ext;
        Resource resource = new UrlResource(filePath.toUri()) {
            @Override
            public String getFilename() {
                return downloadName;
            }
        };
        if (!resource.exists() || !resource.isReadable()) {
            throw new AppException(HttpStatus.NOT_FOUND, "File not found on storage.");
        }
        return resource;
    } catch (MalformedURLException e) {
        throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid file path.");
    }
    }

    @Override
    @Transactional
    public void deleteFileById(int id) {
        User user = securityUtil.getCurrentUser();
        if(user == null) {
            throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
        }
        File file = fileDao.findFileWithUserByFileId(id);
        if(file == null){
            throw new AppException(HttpStatus.NOT_FOUND, "File not found.");
        }
        if(user.getId() != file.getOwner().getId()){
            throw new AppException(HttpStatus.FORBIDDEN, "You are not allowed to delete this file.");
        }
        User owner = file.getOwner();
        owner.getFiles().remove(file); 
        file.setOwner(null); // Remove the association with the user before deletion

        // Dosyayı fiziksel olarak sil
        Path filePath = uploadDir.resolve(file.getFileId());
        try {
            Files.deleteIfExists(filePath);
            fileDao.remove(file);
        } catch (Exception e) {
            throw new AppException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete the file from storage.");
        }

        
    }


    



}
