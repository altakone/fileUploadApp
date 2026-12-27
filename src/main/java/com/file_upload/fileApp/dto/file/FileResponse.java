package com.file_upload.fileApp.dto.file;

import java.time.LocalDateTime;

public record FileResponse(
        int id,
        String file_Name,
        String uuid,
        long file_Size,
        LocalDateTime created_at,
        LocalDateTime updated_at


) {
}
