package com.file_upload.fileApp.dao.IDao;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.file_upload.fileApp.entity.File;
import com.file_upload.fileApp.entity.User;
import com.file_upload.fileApp.types.FileSizeAndCount;

public interface IFileDao {
    File save(File file);

    List<File> findByOwnerId(int ownerId, Pageable pageable);

    File findFileWithUserByFileId(int id);

    File remove(File file);

    FileSizeAndCount getUserTotalFileSizeAndCount(User user);
}
