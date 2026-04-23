package com.ems.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ems.model.Attendance;
import com.ems.model.AttendanceStatus;
import com.ems.model.User;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByUserAndDate(User user, LocalDate date);

    List<Attendance> findByUser(User user);

    List<Attendance> findByUserAndDateBetween(
            User user,
            LocalDate start,
            LocalDate end
    );

    // HR → all attendance under HR
    List<Attendance> findByUser_Hr_Id(Long hrId);

    // HR → present today
    List<Attendance> findByUser_Hr_IdAndDateAndStatus(
            Long hrId,
            LocalDate date,
            AttendanceStatus status
    );

    // 🔥 REQUIRED FOR CORRECT OVERALL %
    long countByUser(User user);

    long countByUserAndStatus(User user, AttendanceStatus status);

    // delete safety
    void deleteByUser_Id(Long userId);
}
