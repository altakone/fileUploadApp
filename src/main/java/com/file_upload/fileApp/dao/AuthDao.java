package com.file_upload.fileApp.dao;

import org.springframework.stereotype.Repository;

import com.file_upload.fileApp.dao.IDao.IAuthDao;
import com.file_upload.fileApp.entity.User;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;

@Repository
public class AuthDao implements IAuthDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public User findUserByUsername(String username) {
        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.username = :data", User.class)
                    .setParameter("data", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    

    @Override
    public User add(User user) {
        entityManager.persist(user);
        return user;
    }
}
