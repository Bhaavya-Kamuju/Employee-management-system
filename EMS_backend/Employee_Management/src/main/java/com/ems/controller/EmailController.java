
package com.ems.controller;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.EmailRequest;
import com.ems.service.impl.EmailService;

@RestController
@RequestMapping("/api/admin/email")

public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // MAIL TO ALL USERS
    @PostMapping("/all")
    public String mailAll(@RequestBody EmailRequest request) {
        emailService.sendToAll(
                request.getSubject(),
                request.getMessage()
        );
        return "Mail sent to all users";
    }

    // MAIL TO EMPLOYEES OR HR
    @PostMapping("/role/{role}")
    public String mailByRole(
            @PathVariable String role,
            @RequestBody EmailRequest request) {

        emailService.sendToRole(
                role,
                request.getSubject(),
                request.getMessage()
        );
        return "Mail sent to " + role;
    }
}
