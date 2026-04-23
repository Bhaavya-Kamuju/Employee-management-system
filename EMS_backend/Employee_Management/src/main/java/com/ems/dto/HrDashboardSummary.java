package com.ems.dto;

public class HrDashboardSummary {

    private long totalEmployees;
    private long presentToday;
    private long absentToday;
    private double overallAttendance;

    public HrDashboardSummary(
            long totalEmployees,
            long presentToday,
            long absentToday,
            double overallAttendance
    ) {
        this.totalEmployees = totalEmployees;
        this.presentToday = presentToday;
        this.absentToday = absentToday;
        this.overallAttendance = overallAttendance;
    }

    public long getTotalEmployees() { return totalEmployees; }
    public long getPresentToday() { return presentToday; }
    public long getAbsentToday() { return absentToday; }
    public double getOverallAttendance() { return overallAttendance; }
}
