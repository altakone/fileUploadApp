package com.file_upload.fileApp.dao;


import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import com.file_upload.fileApp.dao.IDao.ITokenDao;
import com.file_upload.fileApp.entity.Token;

import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
public class TokenDao implements ITokenDao {

    @PersistenceContext
    private EntityManager entityManager;


    @Override
    @Transactional
    public Token add(Token token) {
        entityManager.persist(token);
        return token;
    }

    @Override
    public Token findByUserId(int id) {
        try {
            return entityManager.createQuery("SELECT t FROM Token t WHERE t.bearer.id = :userId", Token.class)
                    .setParameter("userId", id)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public Token findByToken(String token) {
        try {
            return entityManager.createQuery(
                            "SELECT t FROM Token t JOIN FETCH t.bearer WHERE t.token = :token", Token.class)
                    .setParameter("token", token)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    @Transactional
    public void remove(Token token) {
        entityManager.remove(token);
        // Hibernate runs inserts before deletes; flush so the old token is gone before a new one is added
        entityManager.flush();
    }

}
