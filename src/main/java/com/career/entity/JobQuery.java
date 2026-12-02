package com.career.entity;

/**
 * 岗位查询条件。
 * 把多个查询参数封装成一个对象，DAO 根据其中不为空的字段拼接 WHERE 条件，
 * JSP 也用它回显用户输入过的条件。
 */
public class JobQuery {

    private String keyword = "";
    private String area = "";
    private String degree = "";
    private String category = "";
    private double minSalary;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword == null ? "" : keyword.trim();
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area == null ? "" : area.trim();
    }

    public String getDegree() {
        return degree;
    }

    public void setDegree(String degree) {
        this.degree = degree == null ? "" : degree.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category == null ? "" : category.trim();
    }

    public double getMinSalary() {
        return minSalary;
    }

    public void setMinSalary(double minSalary) {
        this.minSalary = minSalary;
    }
}
