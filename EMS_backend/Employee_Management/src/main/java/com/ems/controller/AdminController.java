package com.ems.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.ems.dto.UserRequest;
import com.ems.model.User;
import com.ems.service.UserService;
import com.ems.service.impl.AdminService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;

    // ✅ SINGLE constructor with ALL dependencies
    public AdminController(AdminService adminService, UserService userService) {
        this.adminService = adminService;
        this.userService = userService;
    }

    /* ================= ADD ================= */

    @PostMapping("/add-employee")
    public User addEmployee(@RequestBody UserRequest request) {
        return adminService.addUser(request, "EMPLOYEE");
    }

    @PostMapping("/add-hr")
    public User addHR(@RequestBody UserRequest request) {
        return adminService.addUser(request, "HR");
    }

    /* ================= VIEW ================= */

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/employees")
    public List<User> getEmployees() {
        return adminService.getEmployees();
    }

    @GetMapping("/hrs")
    public List<User> getHRs() {
        return adminService.getAllHRs();
    }

    @GetMapping("/users/{id}")
    public User getUserById(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    /* ================= UPDATE ================= */

    @PutMapping("/users/{id}")
    public User updateUser(
            @PathVariable Long id,
            @RequestBody UserRequest request) {
        return adminService.updateUser(id, request);
    }

    @PutMapping("/users/{id}/reset-password")
    public void resetPassword(
            @PathVariable Long id,
            @RequestParam String password) {
        adminService.resetPassword(id, password);
    }

    /* ================= HR ASSIGN ================= */

    @PutMapping("/assign/{employeeId}/to/{hrId}")
    public User assignEmployeeToHR(
            @PathVariable Long employeeId,
            @PathVariable Long hrId) {
        return adminService.assignEmployeeToHR(employeeId, hrId);
    }

    @PutMapping("/remove-from-hr/{employeeId}")
    public void removeEmployeeFromHR(@PathVariable Long employeeId) {
        adminService.removeEmployeeFromHR(employeeId);
    }

    /* ================= HR → EMPLOYEES ================= */

    // 🔥 THIS FIXES YOUR 403 ERROR
    @GetMapping("/hr/{hrId}/employees")
    public List<User> getEmployeesUnderHrByAdmin(@PathVariable Long hrId) {
        return userService.getEmployeesByHrId(hrId);
    }

    /* ================= DELETE ================= */

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
    }

    @DeleteMapping("/hr/{id}")
    public void deleteHR(@PathVariable Long id) {
        adminService.deleteHR(id);
    }
}
