package com.career.dao;

import com.career.entity.User;

import java.util.List;

public interface UserDao {

    User findByUsername(String username);

    User findById(int id);

    /** 新增用户，返回数据库生成的主键 */
    int insert(User user);

    List<User> findAll();

    int updateRole(int id, String role);

    int updatePassword(int id, String password, String salt);

    int delete(int id);

    int count();
}
