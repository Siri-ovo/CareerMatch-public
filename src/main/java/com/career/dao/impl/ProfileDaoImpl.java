package com.career.dao.impl;

import com.career.dao.ProfileDao;
import com.career.entity.Profile;
import com.career.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfileDaoImpl implements ProfileDao {

    @Override
    public Profile findByUserId(int userId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT * FROM profile WHERE user_id = ?");
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            Profile p = new Profile();
            p.setUserId(rs.getInt("user_id"));
            p.setMajor(rs.getString("major"));
            p.setDegree(rs.getString("degree"));
            p.setSkills(rs.getString("skills"));
            p.setDirection(rs.getString("direction"));
            p.setCity(rs.getString("city"));
            p.setExpectSalary(rs.getDouble("expect_salary"));
            p.setUpdateTime(rs.getTimestamp("update_time"));
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("查询职业画像失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    @Override
    public int save(Profile p) {
        // 主键冲突（该用户已有画像）时改为更新，一条 SQL 同时完成新增和修改
        String sql = "INSERT INTO profile(user_id, major, degree, skills, direction, city, expect_salary) "
                + "VALUES (?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE major = VALUES(major), degree = VALUES(degree), "
                + "skills = VALUES(skills), direction = VALUES(direction), city = VALUES(city), "
                + "expect_salary = VALUES(expect_salary), update_time = NOW()";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, p.getUserId());
            ps.setString(2, p.getMajor());
            ps.setString(3, p.getDegree());
            ps.setString(4, p.getSkills());
            ps.setString(5, p.getDirection());
            ps.setString(6, p.getCity());
            ps.setDouble(7, p.getExpectSalary());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存职业画像失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }
}
