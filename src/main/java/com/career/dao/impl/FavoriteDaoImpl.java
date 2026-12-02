package com.career.dao.impl;

import com.career.dao.FavoriteDao;
import com.career.entity.Job;
import com.career.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoriteDaoImpl implements FavoriteDao {

    @Override
    public int add(int userId, int jobId) {
        // INSERT IGNORE：重复收藏时不报错，直接忽略
        return update("INSERT IGNORE INTO favorite(user_id, job_id) VALUES (?, ?)", userId, jobId);
    }

    @Override
    public int remove(int userId, int jobId) {
        return update("DELETE FROM favorite WHERE user_id = ? AND job_id = ?", userId, jobId);
    }

    @Override
    public boolean exists(int userId, int jobId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT 1 FROM favorite WHERE user_id = ? AND job_id = ?");
            ps.setInt(1, userId);
            ps.setInt(2, jobId);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("查询收藏失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    @Override
    public List<Job> findJobsByUser(int userId) {
        // 收藏表只存岗位编号，连接 job 表取出岗位的详细信息
        String sql = "SELECT j.* FROM favorite f JOIN job j ON f.job_id = j.id "
                + "WHERE f.user_id = ? ORDER BY f.create_time DESC";
        List<Job> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Job j = new Job();
                j.setId(rs.getInt("id"));
                j.setJobName(rs.getString("job_name"));
                j.setCompanyName(rs.getString("company_name"));
                j.setAreaName(rs.getString("area_name"));
                j.setSalaryLow(rs.getDouble("salary_low"));
                j.setSalaryHigh(rs.getDouble("salary_high"));
                j.setDegreeName(rs.getString("degree_name"));
                j.setCategory(rs.getString("category"));
                list.add(j);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询收藏列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public Set<Integer> findJobIdsByUser(int userId) {
        Set<Integer> ids = new HashSet<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT job_id FROM favorite WHERE user_id = ?");
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询收藏失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return ids;
    }

    private int update(String sql, int userId, int jobId) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, jobId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改收藏失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }
}
