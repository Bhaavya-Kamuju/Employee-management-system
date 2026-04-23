package com.ems.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ems.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    /* ================= EXISTING (UNCHANGED) ================= */

    // REQUIRED FOR LOGIN
    Optional<User> findByEmail(String email);

    List<User> findByRole_Name(String roleName);

    List<User> findByHr_Id(Long hrId);

    List<User> findByHrIsNullAndRole_Name(String roleName);

    /* ================= NEW (EMAIL FEATURE) ================= */

    // HR → all employees under logged-in HR (by HR email)
    @Query("""
        SELECT u FROM User u
        WHERE u.hr.email = :email
        AND u.role.name = 'EMPLOYEE'
    """)
    List<User> findEmployeesUnderHrByEmail(@Param("email") String email);

    // HR → selected employees under logged-in HR
    @Query("""
        SELECT u FROM User u
        WHERE u.hr.email = :email
        AND u.role.name = 'EMPLOYEE'
        AND u.id IN :ids
    """)
    List<User> findEmployeesUnderHrByEmailAndIds(
            @Param("email") String email,
            @Param("ids") List<Long> ids
    );
}
