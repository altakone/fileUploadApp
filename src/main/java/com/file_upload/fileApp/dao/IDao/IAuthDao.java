package com.file_upload.fileApp.dao.IDao;

import com.file_upload.fileApp.entity.User;

public interface IAuthDao {
    User findUserByUsername(String username);
    User add(User user);

}
