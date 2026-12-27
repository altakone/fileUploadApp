package com.file_upload.fileApp.service.IService;
import com.file_upload.fileApp.dto.auth.AuthResponse;

public interface IAuthService {

    AuthResponse login(String username, String password);

    AuthResponse register(String username, String password);

    void logout();
}
