package com.file_upload.fileApp.dao.IDao;

import com.file_upload.fileApp.entity.Token;

public interface ITokenDao {
    Token add(Token token);
    Token findByUserId(int id);
    void remove(Token token);
    Token findByToken(String token);
}
