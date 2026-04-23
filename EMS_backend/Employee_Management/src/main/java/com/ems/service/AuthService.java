package com.ems.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.ems.config.JwtUtil;
import com.ems.dto.LoginRequest;
import com.ems.dto.LoginResponse;
import com.ems.model.User;
import com.ems.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder encoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // ✅ ROLE WITHOUT "ROLE_" PREFIX
        String role = user.getRole().getName().replace("ROLE_", "");

        // ✅ GENERATE JWT
        String token = jwtUtil.generateToken(
                user.getEmail(),
                role
        );

        System.out.println("LOGIN ROLE = " + role);
        System.out.println("LOGIN USER ID = " + user.getId());

        // ✅ RETURN EVERYTHING FRONTEND NEEDS
        return new LoginResponse(
                token,       // ✅ correct variable
                role,        // ADMIN / HR / EMPLOYEE
                user.getId() // 🔥 REQUIRED FOR HR DASHBOARD
        );
    }
}
