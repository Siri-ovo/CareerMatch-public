package com.career.entity;

import com.career.util.SkillDict;

import java.util.Date;
import java.util.Set;

/**
 * 匹配记录实体，对应 match_record 表。
 * 同时也作为匹配结果在页面上显示，job 字段保存被匹配的岗位。
 */
public class MatchRecord {

    private int id;
    private int userId;
    private int jobId;
    private String batchNo;
    private int totalScore;
    private int directionScore;
    private int skillScore;
    private int majorScore;
    private int cityScore;
    private int degreeScore;
    private int salaryScore;
    /** 岗位要求但用户画像中没有的技能，用顿号分隔 */
    private String missingSkills = "";
    /** 用户已具备且岗位也要求的技能，只用于页面显示，不入库 */
    private String matchedSkills = "";
    private Date createTime;
    private Job job;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getDirectionScore() {
        return directionScore;
    }

    public void setDirectionScore(int directionScore) {
        this.directionScore = directionScore;
    }

    public int getSkillScore() {
        return skillScore;
    }

    public void setSkillScore(int skillScore) {
        this.skillScore = skillScore;
    }

    public int getMajorScore() {
        return majorScore;
    }

    public void setMajorScore(int majorScore) {
        this.majorScore = majorScore;
    }

    public int getCityScore() {
        return cityScore;
    }

    public void setCityScore(int cityScore) {
        this.cityScore = cityScore;
    }

    public int getDegreeScore() {
        return degreeScore;
    }

    public void setDegreeScore(int degreeScore) {
        this.degreeScore = degreeScore;
    }

    public int getSalaryScore() {
        return salaryScore;
    }

    public void setSalaryScore(int salaryScore) {
        this.salaryScore = salaryScore;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(String matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    /** 拆成集合，JSP 中循环显示成红色标签 */
    public Set<String> getMissingSkillSet() {
        return SkillDict.split(missingSkills);
    }

    /** 拆成集合，JSP 中循环显示成绿色标签 */
    public Set<String> getMatchedSkillSet() {
        return SkillDict.split(matchedSkills);
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Job getJob() {
        return job;
    }

    public void setJob(Job job) {
        this.job = job;
    }
}
