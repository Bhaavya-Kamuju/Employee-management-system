package com.ems.controller;

import java.time.LocalDate;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.AttendanceSummary;
import com.ems.dto.HrDashboardSummary;
import com.ems.model.Attendance;
import com.ems.model.AttendanceStatus;
import com.ems.service.impl.AttendanceService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // EMPLOYEE / HR → MARK PRESENT
    @PostMapping("/mark-present/{userId}")
    public Attendance markPresent(@PathVariable Long userId) {
        return attendanceService.markPresent(userId);
    }

    // ADMIN / HR → UPDATE ATTENDANCE
    @PutMapping("/update")
    public Attendance updateAttendance(
            @RequestParam Long userId,
            @RequestParam String date,
            @RequestParam AttendanceStatus status) {

        return attendanceService.updateAttendance(
                userId,
                LocalDate.parse(date),
                status
        );
    }

    // USER MONTHLY %
    @GetMapping("/monthly")
    public double monthlyPercentage(
            @RequestParam Long userId,
            @RequestParam int year,
            @RequestParam int month) {

        return attendanceService.getMonthlyPercentage(userId, year, month);
    }

    // USER OVERALL %
    @GetMapping("/overall/{userId}")
    public double overallPercentage(@PathVariable Long userId) {
        return attendanceService.getOverallPercentage(userId);
    }

    // 🔥 HR SUMMARY
    @GetMapping("/hr/{hrId}/summary")
    public AttendanceSummary getHrAttendance(@PathVariable Long hrId) {
        return attendanceService.getHrAttendanceSummary(hrId);
    }
    @GetMapping("/hr/{hrId}/dashboard")
    public HrDashboardSummary getHrDashboard(@PathVariable Long hrId) {
        return attendanceService.getHrDashboard(hrId);
    }

}
