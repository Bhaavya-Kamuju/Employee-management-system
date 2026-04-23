package com.ems.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ems.dto.AttendanceSummary;
import com.ems.dto.HrDashboardSummary;
import com.ems.model.Attendance;
import com.ems.model.AttendanceStatus;
import com.ems.model.User;
import com.ems.repository.AttendanceRepository;
import com.ems.repository.UserRepository;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final UserRepository userRepo;

    public AttendanceService(
            AttendanceRepository attendanceRepo,
            UserRepository userRepo) {
        this.attendanceRepo = attendanceRepo;
        this.userRepo = userRepo;
    }

    /* ================= MARK PRESENT ================= */

    public Attendance markPresent(Long userId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate today = LocalDate.now();

        return attendanceRepo.findByUserAndDate(user, today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setUser(user);
                    a.setDate(today);
                    a.setStatus(AttendanceStatus.PRESENT);
                    return attendanceRepo.save(a);
                });
    }

    /* ================= UPDATE (UPSERT) ================= */

    public Attendance updateAttendance(
            Long userId,
            LocalDate date,
            AttendanceStatus status) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Attendance attendance =
                attendanceRepo.findByUserAndDate(user, date)
                        .orElseGet(() -> {
                            Attendance a = new Attendance();
                            a.setUser(user);
                            a.setDate(date);
                            return a;
                        });

        attendance.setStatus(status);
        return attendanceRepo.save(attendance);
    }

    /* ================= MONTHLY % ================= */

    public double getMonthlyPercentage(Long userId, int year, int month) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Attendance> records =
                attendanceRepo.findByUserAndDateBetween(user, start, end);

        if (records.isEmpty()) return 0.0;

        long present = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        return (present * 100.0) / records.size();
    }

    /* ================= OVERALL % ================= */

    /* ================= OVERALL % ================= */

    public double getOverallPercentage(Long userId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long totalRecords = attendanceRepo.countByUser(user);
        long presentDays = attendanceRepo.countByUserAndStatus(
                user, AttendanceStatus.PRESENT
        );

        if (totalRecords == 0) {
            return 0.0;
        }

        return (presentDays * 100.0) / totalRecords;
    }


    /* ================= HR SUMMARY ================= */

    public AttendanceSummary getHrAttendanceSummary(Long hrId) {

        List<Attendance> records =
                attendanceRepo.findByUser_Hr_Id(hrId);

        if (records.isEmpty()) {
            return new AttendanceSummary(0.0, 0.0);
        }

        long present = records.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();

        double overall = (present * 100.0) / records.size();
        return new AttendanceSummary(overall, overall);
    }
    
    public HrDashboardSummary getHrDashboard(Long hrId) {

        LocalDate today = LocalDate.now();

        // Employees under HR
        List<User> employees = userRepo.findByHr_Id(hrId);
        long totalEmployees = employees.size();

        if (totalEmployees == 0) {
            return new HrDashboardSummary(0, 0, 0, 0);
        }

        // Today's attendance
        long presentToday = attendanceRepo
                .findByUser_Hr_IdAndDateAndStatus(
                        hrId, today, AttendanceStatus.PRESENT
                )
                .size();

        long absentToday = totalEmployees - presentToday;

        // HR's own overall attendance
        double overall = getOverallPercentage(hrId);

        return new HrDashboardSummary(
                totalEmployees,
                presentToday,
                absentToday,
                overall
        );
    }

}
