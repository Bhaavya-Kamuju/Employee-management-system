package com.ems.controller;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.EmailRequest;
import com.ems.service.impl.EmailService;

@RestController
@RequestMapping("/api/admin/email-v2")
public class AdminEmailController {

    private final EmailService emailService;

    public AdminEmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // ADMIN → ALL USERS
    @PostMapping("/all")
    public String mailAll(@RequestBody EmailRequest request) {
        emailService.sendToAll(request.getSubject(), request.getMessage());
        return "Mail sent to all users";
    }

    // ADMIN → BY ROLE (HR / EMPLOYEE)
    @PostMapping("/role/{role}")
    public String mailByRole(
            @PathVariable String role,
            @RequestBody EmailRequest request
    ) {
        emailService.sendToRole(role, request.getSubject(), request.getMessage());
        return "Mail sent to role: " + role;
    }

    // ADMIN → SELECTED USERS
    @PostMapping("/selected")
    public String mailSelected(@RequestBody EmailRequest request) {
        emailService.sendToUserIds(
                request.getUserIds(),
                request.getSubject(),
                request.getMessage()
        );
        return "Mail sent to selected users";
    }
}
