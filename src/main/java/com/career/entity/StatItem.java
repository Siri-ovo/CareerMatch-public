package com.career.entity;

/** 统计结果的一行，例如“广东 579 个岗位，平均月薪 8.2K” */
public class StatItem {

    private String name;
    private int count;
    private double avgSalary;
    /** 柱状图的宽度百分比，由 Service 按最大值换算 */
    private int percent;

    public StatItem(String name, int count, double avgSalary) {
        this.name = name;
        this.count = count;
        this.avgSalary = avgSalary;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public double getAvgSalary() {
        return avgSalary;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }
}
