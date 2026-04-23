package com.ems.controller;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.EmailRequest;
import com.ems.model.User;
import com.ems.service.impl.AdminService;
import com.ems.service.impl.EmailService;

@RestController
@RequestMapping("/api/employee")
public class EmployeeComplaintController {

    private final AdminService adminService;
    private final EmailService emailService;

    public EmployeeComplaintController(
            AdminService adminService,
            EmailService emailService
    ) {
        this.adminService = adminService;
        this.emailService = emailService;
    }

    // EMPLOYEE → SEND COMPLAINT TO HR
    @PostMapping("/complaint/hr")
    public String sendComplaintToHr(
            @RequestAttribute("userEmail") String employeeEmail,
            @RequestBody EmailRequest request
    ) {
        User employee = adminService.getUserByEmail(employeeEmail);

        if (employee.getHr() == null) {
            throw new RuntimeException("No HR assigned");
        }

        String subject =
                "Complaint from " + employee.getName();

        emailService.sendToUserIds(
                java.util.List.of(employee.getHr().getId()),
                subject,
                request.getMessage()
        );

        return "Complaint sent to HR";
    }
}
