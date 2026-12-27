package com.file_upload.fileApp.service.IService;

import com.file_upload.fileApp.entity.Token;

public interface ITokenService {
    Token add(Token token);
    Token findTokenByUserId(int id);
    void remove(Token token);
    Token findByToken(String token);
}
