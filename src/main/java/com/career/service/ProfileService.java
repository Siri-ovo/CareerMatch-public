package com.career.service;

import com.career.dao.JobDao;
import com.career.dao.ProfileDao;
import com.career.dao.impl.JobDaoImpl;
import com.career.dao.impl.ProfileDaoImpl;
import com.career.entity.Profile;

import java.util.Arrays;

/** 职业画像业务 */
public class ProfileService {

    public static final String[] DEGREES = {"专科", "本科", "硕士", "博士"};

    private final ProfileDao profileDao = new ProfileDaoImpl();
    private final JobDao jobDao = new JobDaoImpl();

    /** 用户还没有填写画像时返回一个空画像，页面不用再判断 null */
    public Profile get(int userId) {
        Profile p = profileDao.findByUserId(userId);
        if (p == null) {
            p = new Profile();
            p.setUserId(userId);
        }
        return p;
    }

    /**
     * 保存前逐项检查。页面上的下拉框和 maxlength 只能约束正常使用的浏览器，
     * 用工具直接发请求可以绕过，所以服务端必须再查一遍；
     * 否则超长的文字或不存在的选项会让数据库报错，页面直接显示 500。
     */
    public void save(Profile p) {
        if (p.getDirection().isBlank() && p.getSkills().isBlank()) {
            throw new IllegalArgumentException("意向方向和技能至少填写一项，否则无法匹配岗位");
        }
        if (p.getExpectSalary() < 0 || p.getExpectSalary() > 100) {
            throw new IllegalArgumentException("期望月薪请填写 0 到 100 之间的数字，单位是千元");
        }
        if (p.getSkills().length() > 255 || p.getDirection().length() > 100 || p.getMajor().length() > 50) {
            throw new IllegalArgumentException("专业、技能或意向方向填写过长");
        }
        if (!p.getDegree().isEmpty() && !Arrays.asList(DEGREES).contains(p.getDegree())) {
            throw new IllegalArgumentException("学历选项不正确");
        }
        if (!p.getCity().isEmpty() && !jobDao.findAllAreas().contains(p.getCity())) {
            throw new IllegalArgumentException("期望地区选项不正确");
        }
        profileDao.save(p);
    }
}
