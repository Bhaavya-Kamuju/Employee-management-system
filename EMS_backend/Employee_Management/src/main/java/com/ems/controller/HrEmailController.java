package com.ems.controller;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.EmailRequest;
import com.ems.service.impl.EmailService;

@RestController
@RequestMapping("/api/hr/email")
public class HrEmailController {

    private final EmailService emailService;

    public HrEmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // HR → ALL EMPLOYEES UNDER HIM
    @PostMapping("/all")
    public String mailAllEmployees(
            @RequestAttribute("userEmail") String hrEmail,
            @RequestBody EmailRequest request
    ) {
        emailService.sendToEmployeesUnderHr(
                hrEmail,
                request.getSubject(),
                request.getMessage()
        );
        return "Mail sent to all your employees";
    }

    // HR → SELECTED EMPLOYEES UNDER HIM
    @PostMapping("/selected")
    public String mailSelectedEmployees(
            @RequestAttribute("userEmail") String hrEmail,
            @RequestBody EmailRequest request
    ) {
        emailService.sendToSelectedEmployeesUnderHr(
                hrEmail,
                request.getUserIds(),
                request.getSubject(),
                request.getMessage()
        );
        return "Mail sent to selected employees";
    }
}
