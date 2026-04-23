package com.ems.service.impl;

import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.ems.dto.UserRequest;
import com.ems.model.Role;
import com.ems.model.User;
import com.ems.repository.AttendanceRepository;
import com.ems.repository.RoleRepository;
import com.ems.repository.UserRepository;

@Service
public class AdminService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final AttendanceRepository attendanceRepo;
    private final BCryptPasswordEncoder encoder;

    public AdminService(
            UserRepository userRepo,
            RoleRepository roleRepo,
            AttendanceRepository attendanceRepo,
            BCryptPasswordEncoder encoder
    ) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.attendanceRepo = attendanceRepo;
        this.encoder = encoder;
    }

    /* ================= ADD USER ================= */

    public User addUser(UserRequest request, String roleName) {

        Role role = roleRepo.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setDepartment(request.getDepartment());
        user.setDesignation(request.getDesignation());
        user.setDateOfJoining(request.getDateOfJoining());
        user.setRole(role);
        user.setActive(true);

        return userRepo.save(user);
    }

    /* ================= ADMIN VIEW ================= */

    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    public List<User> getAllHRs() {
        return userRepo.findByRole_Name("HR");
    }

    public List<User> getEmployees() {
        return userRepo.findByRole_Name("EMPLOYEE");
    }

    public User getUserById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /* ================= ADMIN UPDATE (🔥 FIXED) ================= */

    @Transactional
    public User updateUser(Long id, UserRequest request) {

        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ SAFE UPDATES ONLY
        if (request.getName() != null) {
            user.setName(request.getName());
        }

        if (request.getDepartment() != null) {
            user.setDepartment(request.getDepartment());
        }

        if (request.getDesignation() != null) {
            user.setDesignation(request.getDesignation());
        }

        if (request.getDateOfJoining() != null) {
            user.setDateOfJoining(request.getDateOfJoining());
        }

        user.setActive(request.isActive());

        // ❌ DO NOT MODIFY:
        // email
        // password
        // role

        return userRepo.save(user);
    }

    /* ================= PASSWORD RESET ================= */

    public void resetPassword(Long id, String password) {

        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(encoder.encode(password));
        userRepo.save(user);
    }

    /* ================= DELETE USER ================= */

    @Transactional
    public void deleteUser(Long id) {
        attendanceRepo.deleteByUser_Id(id);
        userRepo.deleteById(id);
    }

    /* ================= HR MANAGEMENT (ADMIN) ================= */

    public List<User> getEmployeesUnderHR(Long hrId) {
        return userRepo.findByHr_Id(hrId);
    }

    public User assignEmployeeToHR(Long employeeId, Long hrId) {

        User employee = userRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        User hr = userRepo.findById(hrId)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        if (!"EMPLOYEE".equals(employee.getRole().getName()))
            throw new RuntimeException("Only EMPLOYEE can be assigned");

        if (!"HR".equals(hr.getRole().getName()))
            throw new RuntimeException("Target user is not HR");

        employee.setHr(hr);
        return userRepo.save(employee);
    }

    public void removeEmployeeFromHR(Long employeeId) {

        User employee = userRepo.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        employee.setHr(null);
        userRepo.save(employee);
    }

    @Transactional
    public void deleteHR(Long hrId) {

        User hr = userRepo.findById(hrId)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        if (!"HR".equals(hr.getRole().getName()))
            throw new RuntimeException("User is not HR");

        List<User> employees = userRepo.findByHr_Id(hrId);

        for (User emp : employees) {
            attendanceRepo.deleteByUser_Id(emp.getId());
            emp.setHr(null);
            userRepo.save(emp);
        }

        attendanceRepo.deleteByUser_Id(hrId);
        userRepo.deleteById(hrId);
    }

    /* ================= HR-ONLY (SECURE) ================= */

    public List<User> getEmployeesUnderHRByEmail(String hrEmail) {

        User hr = userRepo.findByEmail(hrEmail)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        return userRepo.findByHr_Id(hr.getId());
    }

    public User getEmployeeForHR(Long empId, String hrEmail) {

        User hr = userRepo.findByEmail(hrEmail)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        User emp = userRepo.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (emp.getHr() == null || !emp.getHr().getId().equals(hr.getId())) {
            throw new RuntimeException("Access denied");
        }

        return emp;
    }

    public User updateEmployeeByHR(Long id, User updated, String hrEmail) {

        User hr = userRepo.findByEmail(hrEmail)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getHr() == null || !user.getHr().getId().equals(hr.getId())) {
            throw new RuntimeException("Access denied");
        }

        user.setName(updated.getName());
        user.setDepartment(updated.getDepartment());
        user.setDesignation(updated.getDesignation());
        user.setActive(updated.isActive());

        return userRepo.save(user);
    }

    /* ================= COMMON ================= */

    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateHrProfile(User updated, String email) {

        User hr = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("HR not found"));

        hr.setName(updated.getName());
        hr.setDepartment(updated.getDepartment());
        hr.setDesignation(updated.getDesignation());

        return userRepo.save(hr);
    }
}
