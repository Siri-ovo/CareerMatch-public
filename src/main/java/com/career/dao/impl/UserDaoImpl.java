package com.career.dao.impl;

import com.career.dao.UserDao;
import com.career.entity.User;
import com.career.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {

    @Override
    public User findByUsername(String username) {
        return findOne("SELECT * FROM user WHERE username = ?", username);
    }

    @Override
    public User findById(int id) {
        return findOne("SELECT * FROM user WHERE id = ?", id);
    }

    @Override
    public int insert(User user) {
        String sql = "INSERT INTO user(username, password, salt, role) VALUES (?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            // RETURN_GENERATED_KEYS：插入后取回自增主键
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getSalt());
            ps.setString(4, user.getRole());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("新增用户失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT * FROM user ORDER BY id");
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(toUser(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询用户列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public int updateRole(int id, String role) {
        return update("UPDATE user SET role = ? WHERE id = ?", role, id);
    }

    @Override
    public int updatePassword(int id, String password, String salt) {
        return update("UPDATE user SET password = ?, salt = ? WHERE id = ?", password, salt, id);
    }

    @Override
    public int delete(int id) {
        return update("DELETE FROM user WHERE id = ?", id);
    }

    @Override
    public int count() {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT COUNT(*) FROM user");
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计用户数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 执行只返回一个用户的查询，参数按顺序填入 ? */
    private User findOne(String sql, Object param) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setObject(1, param);
            rs = ps.executeQuery();
            return rs.next() ? toUser(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    private int update(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改用户失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }

    private User toUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setSalt(rs.getString("salt"));
        u.setRole(rs.getString("role"));
        u.setCreateTime(rs.getTimestamp("create_time"));
        return u;
    }
}
