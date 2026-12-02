package com.career.dao.impl;

import com.career.dao.JobDao;
import com.career.entity.Job;
import com.career.entity.JobQuery;
import com.career.entity.StatItem;
import com.career.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class JobDaoImpl implements JobDao {

    /** 统计时允许分组的列。列名不能用 ? 占位，只能拼进 SQL，所以先用白名单检查，防止 SQL 注入 */
    private static final Set<String> STAT_COLUMNS = Set.of("area_name", "degree_name", "category");

    @Override
    public List<Job> findPage(JobQuery query, int offset, int size) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT * FROM job" + buildWhere(query, params) + " ORDER BY id DESC LIMIT ?, ?";
        params.add(offset);
        params.add(size);
        return queryList(sql, params.toArray());
    }

    @Override
    public int count(JobQuery query) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM job" + buildWhere(query, params);
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, params.toArray());
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计岗位数失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /**
     * 根据查询条件拼接 WHERE 子句。
     * 条件值不直接拼进 SQL，而是用 ? 占位，值放进 params，最后交给 PreparedStatement 设置。
     */
    private String buildWhere(JobQuery q, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (!q.getKeyword().isEmpty()) {
            where.append(" AND (job_name LIKE ? OR company_name LIKE ? OR description LIKE ?)");
            String like = "%" + q.getKeyword() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (!q.getArea().isEmpty()) {
            where.append(" AND area_name = ?");
            params.add(q.getArea());
        }
        if (!q.getDegree().isEmpty()) {
            where.append(" AND degree_name = ?");
            params.add(q.getDegree());
        }
        if (!q.getCategory().isEmpty()) {
            where.append(" AND category = ?");
            params.add(q.getCategory());
        }
        if (q.getMinSalary() > 0) {
            where.append(" AND salary_high >= ?");
            params.add(q.getMinSalary());
        }
        return where.toString();
    }

    @Override
    public Job findById(int id) {
        List<Job> list = queryList("SELECT * FROM job WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Job> findCandidates(String city) {
        if (city == null || city.isEmpty()) {
            return queryList("SELECT * FROM job");
        }
        return queryList("SELECT * FROM job WHERE area_name = ? OR area_name = '全国'", city);
    }

    @Override
    public int insert(Job job) {
        String sql = "INSERT INTO job(job_name, company_name, area_name, salary_low, salary_high, degree_name, "
                + "major, required_skills, category, company_type, company_size, description) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        return update(sql, job.getJobName(), job.getCompanyName(), job.getAreaName(), job.getSalaryLow(),
                job.getSalaryHigh(), job.getDegreeName(), job.getMajor(), job.getRequiredSkills(),
                job.getCategory(), job.getCompanyType(), job.getCompanySize(), job.getDescription());
    }

    @Override
    public int update(Job job) {
        String sql = "UPDATE job SET job_name = ?, company_name = ?, area_name = ?, salary_low = ?, salary_high = ?, "
                + "degree_name = ?, major = ?, required_skills = ?, category = ?, company_type = ?, "
                + "company_size = ?, description = ? WHERE id = ?";
        return update(sql, job.getJobName(), job.getCompanyName(), job.getAreaName(), job.getSalaryLow(),
                job.getSalaryHigh(), job.getDegreeName(), job.getMajor(), job.getRequiredSkills(),
                job.getCategory(), job.getCompanyType(), job.getCompanySize(), job.getDescription(), job.getId());
    }

    @Override
    public int delete(int id) {
        return update("DELETE FROM job WHERE id = ?", id);
    }

    @Override
    public List<String> findAllAreas() {
        return queryStrings("SELECT area_name FROM job GROUP BY area_name ORDER BY COUNT(*) DESC");
    }

    @Override
    public List<String> findTopCategories(int limit) {
        return queryStrings("SELECT category FROM job WHERE category <> '' "
                + "GROUP BY category ORDER BY COUNT(*) DESC LIMIT " + limit);
    }

    @Override
    public List<StatItem> countBy(String column, int limit) {
        if (!STAT_COLUMNS.contains(column)) {
            throw new IllegalArgumentException("不支持按 " + column + " 统计");
        }
        String sql = "SELECT " + column + " AS name, COUNT(*) AS cnt, "
                + "AVG((salary_low + salary_high) / 2) AS avg_salary FROM job "
                + "WHERE " + column + " <> '' GROUP BY " + column + " ORDER BY cnt DESC LIMIT ?";
        List<StatItem> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);
            rs = ps.executeQuery();
            while (rs.next()) {
                double avg = Math.round(rs.getDouble("avg_salary") * 10) / 10.0;
                list.add(new StatItem(rs.getString("name"), rs.getInt("cnt"), avg));
            }
        } catch (SQLException e) {
            throw new RuntimeException("统计岗位失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    // ---------- 以下是本类内部复用的方法 ----------

    private List<Job> queryList(String sql, Object... params) {
        List<Job> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, params);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(toJob(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询岗位失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    private List<String> queryStrings(String sql) {
        List<String> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("查询失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
        return list;
    }

    private int update(String sql, Object... params) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("修改岗位失败", e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }

    private void setParams(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private Job toJob(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setId(rs.getInt("id"));
        j.setJobCode(rs.getString("job_code"));
        j.setJobName(rs.getString("job_name"));
        j.setCompanyName(rs.getString("company_name"));
        j.setAreaName(rs.getString("area_name"));
        j.setSalaryLow(rs.getDouble("salary_low"));
        j.setSalaryHigh(rs.getDouble("salary_high"));
        j.setDegreeName(rs.getString("degree_name"));
        j.setMajor(rs.getString("major"));
        j.setRequiredSkills(rs.getString("required_skills"));
        j.setCategory(rs.getString("category"));
        j.setCompanyType(rs.getString("company_type"));
        j.setCompanySize(rs.getString("company_size"));
        j.setDescription(rs.getString("description"));
        j.setSourceUrl(rs.getString("source_url"));
        j.setCreateTime(rs.getTimestamp("create_time"));
        return j;
    }
}
