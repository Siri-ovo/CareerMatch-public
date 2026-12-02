package com.career.entity;

import com.career.util.SkillDict;
import com.career.util.TextUtil;

import java.util.Date;
import java.util.Set;

/** 岗位实体，对应 job 表。薪资单位为千元/月 */
public class Job {

    private int id;
    private String jobCode;
    private String jobName;
    private String companyName;
    private String areaName;
    private double salaryLow;
    private double salaryHigh;
    private String degreeName;
    private String major;
    private String requiredSkills = "";
    private String category;
    private String companyType;
    private String companySize;
    private String description;
    private String sourceUrl;
    private Date createTime;

    /** 页面上显示的薪资文字，例如 “5-8K” */
    public String getSalaryText() {
        if (salaryLow <= 0 && salaryHigh <= 0) {
            return "面议";
        }
        return trim(salaryLow) + "-" + trim(salaryHigh) + "K";
    }

    /** 去掉采集时拼接的字段后的描述，没有实际内容时为空串 */
    public String getCleanDescription() {
        return TextUtil.cleanDescription(description);
    }

    /** 列表页只显示描述的前 70 个字 */
    public String getShortDescription() {
        String clean = getCleanDescription();
        return clean.length() > 70 ? clean.substring(0, 70) + "…" : clean;
    }

    /** 公司名称的第一个字，作为列表中的头像 */
    public String getCompanyInitial() {
        return TextUtil.firstChar(companyName);
    }

    private String trim(double value) {
        // 5.0 显示成 5，3.5 仍显示 3.5
        return value == Math.floor(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJobCode() {
        return jobCode;
    }

    public void setJobCode(String jobCode) {
        this.jobCode = jobCode;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        this.areaName = areaName;
    }

    public double getSalaryLow() {
        return salaryLow;
    }

    public void setSalaryLow(double salaryLow) {
        this.salaryLow = salaryLow;
    }

    public double getSalaryHigh() {
        return salaryHigh;
    }

    public void setSalaryHigh(double salaryHigh) {
        this.salaryHigh = salaryHigh;
    }

    public String getDegreeName() {
        return degreeName;
    }

    public void setDegreeName(String degreeName) {
        this.degreeName = degreeName;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills == null ? "" : requiredSkills;
    }

    /** 拆成列表，JSP 中循环显示成标签 */
    public Set<String> getRequiredSkillSet() {
        return SkillDict.split(requiredSkills);
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCompanyType() {
        return companyType;
    }

    public void setCompanyType(String companyType) {
        this.companyType = companyType;
    }

    public String getCompanySize() {
        return companySize;
    }

    public void setCompanySize(String companySize) {
        this.companySize = companySize;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
