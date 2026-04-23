package com.ems.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                /* ================= PUBLIC ================= */

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()

                /* ================= ADMIN APIs (🔥 FIRST) ================= */

                // 🔥 FIX: Explicit ADMIN PUT access (HR edit issue)
                .requestMatchers(HttpMethod.PUT, "/api/admin/users/**")
                    .hasRole("ADMIN")

                // ADMIN EMAIL
                .requestMatchers("/api/admin/email-v2/**")
                    .hasRole("ADMIN")

                // ALL ADMIN APIs
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                /* ================= HR APIs ================= */

                // HR EMAIL
                .requestMatchers("/api/hr/email/**")
                    .hasRole("HR")

                // ALL HR APIs
                .requestMatchers("/api/hr/**")
                    .hasRole("HR")

                /* ================= HR + ADMIN ================= */

                .requestMatchers(HttpMethod.GET, "/api/attendance/hr/**")
                    .hasAnyRole("HR", "ADMIN")

                .requestMatchers(HttpMethod.PUT, "/api/attendance/update")
                    .hasAnyRole("HR", "ADMIN")

                /* ================= EMPLOYEE + HR ================= */

                .requestMatchers(HttpMethod.POST, "/api/attendance/mark-present/**")
                    .hasAnyRole("EMPLOYEE", "HR")

                /* ================= EMPLOYEE ================= */

                .requestMatchers("/api/employee/**")
                    .hasRole("EMPLOYEE")

                /* ================= FALLBACK ================= */

                .anyRequest().authenticated()
            )

            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
