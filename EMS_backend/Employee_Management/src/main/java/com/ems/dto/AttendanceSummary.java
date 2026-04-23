package com.ems.dto;

public class AttendanceSummary {

    private double monthlyPercentage;
    private double overallPercentage;

    public AttendanceSummary(double monthlyPercentage, double overallPercentage) {
        this.monthlyPercentage = monthlyPercentage;
        this.overallPercentage = overallPercentage;
    }

    public double getMonthlyPercentage() {
        return monthlyPercentage;
    }

    public double getOverallPercentage() {
        return overallPercentage;
    }
}
