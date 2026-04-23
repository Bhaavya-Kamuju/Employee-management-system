package com.ems.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.ems.model.User;
import com.ems.service.impl.AdminService;

@RestController
@RequestMapping("/api/hr")
public class HrController {

    private final AdminService adminService;

    public HrController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 🔹 HR → Employees under logged-in HR
    @GetMapping("/employees")
    public List<User> getEmployeesUnderHR(
            @RequestAttribute("userEmail") String hrEmail
    ) {
        return adminService.getEmployeesUnderHRByEmail(hrEmail);
    }

    // 🔹 HR → View employee profile (ONLY his employees)
    @GetMapping("/employee/{id}")
    public User getEmployee(
            @PathVariable Long id,
            @RequestAttribute("userEmail") String hrEmail
    ) {
        return adminService.getEmployeeForHR(id, hrEmail);
    }

    // 🔹 HR → Update employee (NO email/password/role)
    @PutMapping("/employee/{id}")
    public User updateEmployee(
            @PathVariable Long id,
            @RequestBody User user,
            @RequestAttribute("userEmail") String hrEmail
    ) {
        return adminService.updateEmployeeByHR(id, user, hrEmail);
    }
    
    @GetMapping("/profile")
    public User getHrProfile(@RequestAttribute("userEmail") String email) {
        return adminService.getUserByEmail(email);
    }

    @PutMapping("/profile")
    public User updateHrProfile(
            @RequestBody User user,
            @RequestAttribute("userEmail") String email
    ) {
        return adminService.updateHrProfile(user, email);
    }

}
