package com.file_upload.fileApp.dao;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;

import com.file_upload.fileApp.dao.IDao.IFileDao;
import com.file_upload.fileApp.entity.File;
import com.file_upload.fileApp.entity.User;
import com.file_upload.fileApp.security.AppException;
import com.file_upload.fileApp.types.FileSizeAndCount;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;


@Repository
public class FileDao implements IFileDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public File save(File file) {
        entityManager.persist(file);
        return file;
    }

    @Override
public List<File> findByOwnerId(int ownerId, Pageable pageable) {
    User user = entityManager.find(User.class, ownerId);
    if (user == null) {
        throw new AppException(HttpStatus.NOT_FOUND, "User not found.");
    }

    StringBuilder jpql = new StringBuilder("SELECT f FROM File f WHERE f.owner.id = :ownerId");

    if (pageable.getSort().isSorted()) {
        jpql.append(" ORDER BY ");
        List<String> orders = pageable.getSort().stream()
                .map(order -> "f." + order.getProperty() + " " + order.getDirection().name())
                .toList();
        jpql.append(String.join(", ", orders));
    }

    TypedQuery<File> query = entityManager.createQuery(jpql.toString(), File.class);
    query.setParameter("ownerId", ownerId);
    query.setFirstResult((int) pageable.getOffset());
    query.setMaxResults(pageable.getPageSize());

    return query.getResultList();
}


    @Override
    public FileSizeAndCount getUserTotalFileSizeAndCount(User user) {
        Query query = entityManager.createQuery(
                "SELECT COALESCE(SUM(f.size), 0), COUNT(f) FROM File f WHERE f.owner = :user");
        query.setParameter("user", user);
        Object[] result = (Object[]) query.getSingleResult();
        return new FileSizeAndCount((Long) result[0], ((Number) result[1]).intValue());
    }

    @Override
    public File findFileWithUserByFileId(int id) {
        Query query = entityManager.createQuery(
                "SELECT f FROM File f JOIN FETCH f.owner WHERE f.id = :fileId", File.class);
        query.setParameter("fileId", id);
        List<File> results = query.getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public File remove(File file) {
        entityManager.remove(file);
        return file;
    }




        

}
