package com.career.entity;

import java.util.Date;

/** 职业画像实体，对应 profile 表，每个用户一条 */
public class Profile {

    private int userId;
    private String major = "";
    private String degree = "";
    private String skills = "";
    private String direction = "";
    private String city = "";
    private double expectSalary;
    private Date updateTime;

    /** 画像至少要填写意向方向或技能，否则无法匹配 */
    public boolean isReadyForMatch() {
        return !direction.isBlank() || !skills.isBlank();
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public double getExpectSalary() {
        return expectSalary;
    }

    public void setExpectSalary(double expectSalary) {
        this.expectSalary = expectSalary;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
