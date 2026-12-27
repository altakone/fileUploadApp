package com.file_upload.fileApp.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.file_upload.fileApp.dao.AuthDao;
import com.file_upload.fileApp.dto.auth.AuthResponse;
import com.file_upload.fileApp.entity.Token;
import com.file_upload.fileApp.entity.User;
import com.file_upload.fileApp.security.AppException;
import com.file_upload.fileApp.security.PasswordService;
import com.file_upload.fileApp.security.SecurityUtil;
import com.file_upload.fileApp.security.TokenGenerator;
import com.file_upload.fileApp.service.IService.IAuthService;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService implements IAuthService {

    private PasswordService passwordService;
    private TokenService tokenService;
    private TokenGenerator tokenGenerator;
    private AuthDao authDao;
    private final SecurityUtil securityUtil;

    @Override
    @Transactional
    public AuthResponse login(String username, String password) {
        User user = authDao.findUserByUsername(username);
        if(user == null){
            throw new AppException(HttpStatus.NOT_FOUND, "Account with the username of: " + username + " does not exists.");
        }
        if(!passwordService.comparePassword(password, user.getPassword())){
            throw new AppException(HttpStatus.UNAUTHORIZED, "Invalid password.");
        }
        int user_id = user.getId();
        Token token = tokenService.findTokenByUserId(user_id);

        if(token != null){
            // Drop the reference first: Hibernate rejects a flush while the user still points to a deleted token
            user.setToken(null);
            tokenService.remove(token);
        }



        // The client gets the raw token; the database only stores its hash
        String raw_token = tokenGenerator.generateSecureToken();
        Token new_token = new Token(tokenGenerator.hashToken(raw_token), LocalDateTime.now().plusMinutes(30), user);

        tokenService.add(new_token);

        return new AuthResponse(raw_token);

    }

    @Override
    @Transactional
    public AuthResponse register(String username, String password) {
        User user = authDao.findUserByUsername(username);
        if(user != null){
                        throw new AppException(HttpStatus.CONFLICT, "Account with the username of: " + username + " already exists.");

        }
        User new_user = authDao.add(new User(username, passwordService.hashPassword(password), LocalDateTime.now(), LocalDateTime.now()));




        // The client gets the raw token; the database only stores its hash
        String raw_token = tokenGenerator.generateSecureToken();
        Token new_token = new Token(tokenGenerator.hashToken(raw_token), LocalDateTime.now().plusMinutes(30), new_user);

        tokenService.add(new_token);

        return new AuthResponse(raw_token);



    }

    @Override
    @Transactional
    public void logout() {
        User user = securityUtil.getCurrentUser();
        if(user == null) {
            throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
        }
        Token token = tokenService.findTokenByUserId(user.getId());
        if(token == null){
            throw new AppException(HttpStatus.NOT_FOUND, "Token not found.");
        }
        user.setToken(null);
        tokenService.remove(token);
    }
}
