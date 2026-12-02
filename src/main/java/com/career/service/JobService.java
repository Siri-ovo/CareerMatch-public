package com.career.service;

import com.career.dao.JobDao;
import com.career.dao.impl.JobDaoImpl;
import com.career.entity.Job;
import com.career.entity.JobQuery;
import com.career.entity.PageBean;
import com.career.entity.StatItem;
import com.career.util.SkillDict;

import java.util.Arrays;
import java.util.List;

/** 岗位业务：分页查询、详情、管理员增删改、统计 */
public class JobService {

    public static final int PAGE_SIZE = 10;

    /** 学历要求的固定选项，和数据库中的取值一致 */
    public static final String[] DEGREES = {"不限", "专科及以上", "本科及以上", "硕士及以上", "博士及以上"};

    private final JobDao jobDao = new JobDaoImpl();

    public PageBean<Job> findPage(JobQuery query, int page) {
        int total = jobDao.count(query);
        int totalPages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        // 页码超出范围时自动修正，防止地址栏手动输入 page=-1 或 page=9999
        page = Math.max(1, Math.min(page, totalPages));
        List<Job> list = jobDao.findPage(query, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        return new PageBean<>(list, page, PAGE_SIZE, total);
    }

    public Job findById(int id) {
        return jobDao.findById(id);
    }

    /** 新增或修改岗位：id 为 0 时新增，否则修改 */
    public void save(Job job) {
        if (job.getJobName() == null || job.getJobName().isBlank()) {
            throw new IllegalArgumentException("岗位名称不能为空");
        }
        if (job.getCompanyName() == null || job.getCompanyName().isBlank()) {
            throw new IllegalArgumentException("公司名称不能为空");
        }
        if (job.getSalaryLow() < 0 || job.getSalaryHigh() < job.getSalaryLow()) {
            throw new IllegalArgumentException("薪资范围不正确：最高薪资不能低于最低薪资");
        }
        // 数据库中薪资是 DECIMAL(5,1)，超过 9999.9 会报错；实际月薪也不会超过 500K
        if (job.getSalaryHigh() > 500) {
            throw new IllegalArgumentException("月薪不能超过 500K");
        }
        if (job.getAreaName() == null || job.getAreaName().isBlank() || job.getAreaName().length() > 20) {
            throw new IllegalArgumentException("地区不能为空，且不超过 20 个字");
        }
        if (!Arrays.asList(DEGREES).contains(job.getDegreeName())) {
            throw new IllegalArgumentException("学历要求选项不正确");
        }
        // 长度上限与 job 表的字段长度一致；岗位描述是 TEXT 类型，最多约 2 万个汉字
        checkLength(job.getJobName(), 100, "岗位名称");
        checkLength(job.getCompanyName(), 100, "公司名称");
        checkLength(job.getMajor(), 255, "专业要求");
        checkLength(job.getCategory(), 30, "岗位类别");
        checkLength(job.getCompanyType(), 30, "公司类型");
        checkLength(job.getCompanySize(), 20, "公司规模");
        checkLength(job.getDescription(), 20000, "岗位描述");
        // 管理员修改了岗位描述后，岗位要求的技能也要重新提取
        job.setRequiredSkills(SkillDict.extractForJob(job.getJobName(), job.getDescription()));
        if (job.getId() == 0) {
            jobDao.insert(job);
        } else {
            jobDao.update(job);
        }
    }

    private void checkLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new IllegalArgumentException(fieldName + "不能超过 " + max + " 个字");
        }
    }

    public void delete(int id) {
        jobDao.delete(id);
    }

    public List<String> findAllAreas() {
        return jobDao.findAllAreas();
    }

    public List<String> findTopCategories(int limit) {
        return jobDao.findTopCategories(limit);
    }

    public int countAll() {
        return jobDao.count(new JobQuery());
    }

    /** 统计并换算柱状图宽度：数量最多的一项占 100% */
    public List<StatItem> stat(String column, int limit) {
        List<StatItem> list = jobDao.countBy(column, limit);
        int max = 1;
        for (StatItem item : list) {
            max = Math.max(max, item.getCount());
        }
        for (StatItem item : list) {
            item.setPercent(item.getCount() * 100 / max);
        }
        return list;
    }
}
