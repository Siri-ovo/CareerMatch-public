package com.career.dao.impl;

import com.career.dao.MatchRecordDao;
import com.career.entity.Job;
import com.career.entity.MatchRecord;
import com.career.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MatchRecordDaoImpl implements MatchRecordDao {

    @Override
    public void insertBatch(List<MatchRecord> records) {
        String sql = "INSERT INTO match_record(user_id, job_id, batch_no, total_score, direction_score, skill_score, "
                + "major_score, city_score, degree_score, salary_score, missing_skills) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            // 同一次匹配的多条记录放在一个事务里，要么全部保存，要么全部不保存
            conn.setAutoCommit(false);
            ps = conn.prepareStatement(sql);
            for (MatchRecord r : records) {
                ps.setInt(1, r.getUserId());
                ps.setInt(2, r.getJobId());
                ps.setString(3, r.getBatchNo());
                ps.setInt(4, r.getTotalScore());
                ps.setInt(5, r.getDirectionScore());
                ps.setInt(6, r.getSkillScore());
                ps.setInt(7, r.getMajorScore());
                ps.setInt(8, r.getCityScore());
                ps.setInt(9, r.getDegreeScore());
                ps.setInt(10, r.getSalaryScore());
                ps.setString(11, r.getMissingSkills());
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new RuntimeException("保存匹配记录失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }

    @Override
    public List<String> findBatchNos(int userId) {
        List<String> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("SELECT batch_no FROM match_record WHERE user_id = ? "
                    + "GROUP BY batch_no ORDER BY batch_no DESC");
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询匹配历史失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<MatchRecord> findByBatch(int userId, String batchNo) {
        String sql = "SELECT m.*, j.job_name, j.company_name, j.area_name, j.salary_low, j.salary_high, "
                + "j.degree_name FROM match_record m JOIN job j ON m.job_id = j.id "
                + "WHERE m.user_id = ? AND m.batch_no = ? ORDER BY m.total_score DESC";
        List<MatchRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, batchNo);
            rs = ps.executeQuery();
            while (rs.next()) {
                MatchRecord r = new MatchRecord();
                r.setId(rs.getInt("id"));
                r.setUserId(rs.getInt("user_id"));
                r.setJobId(rs.getInt("job_id"));
                r.setBatchNo(rs.getString("batch_no"));
                r.setTotalScore(rs.getInt("total_score"));
                r.setDirectionScore(rs.getInt("direction_score"));
                r.setSkillScore(rs.getInt("skill_score"));
                r.setMajorScore(rs.getInt("major_score"));
                r.setCityScore(rs.getInt("city_score"));
                r.setDegreeScore(rs.getInt("degree_score"));
                r.setSalaryScore(rs.getInt("salary_score"));
                r.setMissingSkills(rs.getString("missing_skills"));
                r.setCreateTime(rs.getTimestamp("create_time"));

                Job j = new Job();
                j.setId(r.getJobId());
                j.setJobName(rs.getString("job_name"));
                j.setCompanyName(rs.getString("company_name"));
                j.setAreaName(rs.getString("area_name"));
                j.setSalaryLow(rs.getDouble("salary_low"));
                j.setSalaryHigh(rs.getDouble("salary_high"));
                j.setDegreeName(rs.getString("degree_name"));
                r.setJob(j);
                list.add(r);
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询匹配记录失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    @Override
    public int deleteBatch(int userId, String batchNo) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM match_record WHERE user_id = ? AND batch_no = ?");
            ps.setInt(1, userId);
            ps.setString(2, batchNo);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除匹配记录失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }
}
