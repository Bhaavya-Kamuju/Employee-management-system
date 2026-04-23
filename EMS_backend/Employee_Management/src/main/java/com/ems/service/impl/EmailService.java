package com.ems.service.impl;

import java.util.List;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.ems.model.User;
import com.ems.repository.UserRepository;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final UserRepository userRepo;

    public EmailService(JavaMailSender mailSender, UserRepository userRepo) {
        this.mailSender = mailSender;
        this.userRepo = userRepo;
    }

    /* ================= EXISTING METHODS (UNCHANGED) ================= */

    public void sendToAll(String subject, String body) {
        List<User> users = userRepo.findAll();
        sendMail(users, subject, body);
    }

    public void sendToRole(String role, String subject, String body) {
        List<User> users = userRepo.findByRole_Name(role);
        sendMail(users, subject, body);
    }

    /* ================= NEW METHODS (SAFE ADDITIONS) ================= */

    // ADMIN → Selected users (any role)
    public void sendToUserIds(List<Long> userIds, String subject, String body) {
        List<User> users = userRepo.findAllById(userIds);
        sendMail(users, subject, body);
    }

    // HR → All employees under logged-in HR
    public void sendToEmployeesUnderHr(String hrEmail, String subject, String body) {
        List<User> users = userRepo.findEmployeesUnderHrByEmail(hrEmail);
        sendMail(users, subject, body);
    }

    // HR → Selected employees under logged-in HR
    public void sendToSelectedEmployeesUnderHr(
            String hrEmail,
            List<Long> employeeIds,
            String subject,
            String body
    ) {
        List<User> users =
                userRepo.findEmployeesUnderHrByEmailAndIds(hrEmail, employeeIds);
        sendMail(users, subject, body);
    }

    /* ================= COMMON PRIVATE METHOD ================= */

    private void sendMail(List<User> users, String subject, String body) {
        for (User user : users) {
            if (user.getEmail() == null) continue;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        }
    }
}
