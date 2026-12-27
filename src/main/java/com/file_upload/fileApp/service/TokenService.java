package com.file_upload.fileApp.service;

import org.springframework.stereotype.Service;

import com.file_upload.fileApp.dao.TokenDao;
import com.file_upload.fileApp.entity.Token;
import com.file_upload.fileApp.service.IService.ITokenService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class TokenService implements ITokenService {

    private TokenDao tokenDao;

    @Override
    public Token add(Token token) {
        tokenDao.add(token);
        return token;
    }

    @Override
    public Token findTokenByUserId(int id) {
        return tokenDao.findByUserId(id);
    }

    @Override
    public void remove(Token token) {
        tokenDao.remove(token);
    }

    @Override
    public Token findByToken(String token) {
        return tokenDao.findByToken(token);
    }
}
