package com.ems.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.EmailRequest;
import com.ems.model.User;
import com.ems.service.UserService;
import com.ems.service.impl.AdminService;
import com.ems.service.impl.EmailService;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final AdminService adminService;
    private final UserService userService;
    private final EmailService emailService;

    public EmployeeController(
            AdminService adminService,
            UserService userService,
            EmailService emailService
    ) {
        this.adminService = adminService;
        this.userService = userService;
        this.emailService = emailService;
    }

    /* ================= EMPLOYEE → PROFILE ================= */
    @GetMapping("/profile")
    public User getMyProfile(
            @RequestAttribute("userEmail") String email
    ) {
        return adminService.getUserByEmail(email);
    }

    /* ================= EMPLOYEE → TEAM ================= */
    @GetMapping("/team")
    public List<User> getMyTeam(
            @RequestAttribute("userEmail") String email
    ) {
        User employee = adminService.getUserByEmail(email);

        if (employee.getHr() == null) {
            return List.of();
        }

        return userService.getEmployeesByHrId(employee.getHr().getId());
    }

    /* ================= EMPLOYEE → REPORT TO ADMIN ================= */
    @PostMapping("/report/admin")
    public String reportToAdmin(
            @RequestAttribute("userEmail") String employeeEmail,
            @RequestBody EmailRequest request
    ) {
        User employee = adminService.getUserByEmail(employeeEmail);

        String subject =
                "Report from Employee: " + employee.getName();

        // Send mail to ALL ADMINS
        emailService.sendToRole(
                "ADMIN",
                subject,
                request.getMessage()
        );

        return "Report sent to Admin";
    }
}
