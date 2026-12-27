package com.file_upload.fileApp.security;

import com.file_upload.fileApp.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtil {

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "Not authenticated.");
        }
        return user;
    }

    public int getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
