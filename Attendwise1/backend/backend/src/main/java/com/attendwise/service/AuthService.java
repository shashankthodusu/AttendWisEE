package com.attendwise.service;

import com.attendwise.dto.AuthDtos.*;
import com.attendwise.entity.Employee;
import com.attendwise.entity.Role;
import com.attendwise.entity.User;
import com.attendwise.exception.DuplicateResourceException;
import com.attendwise.repository.EmployeeRepository;
import com.attendwise.repository.UserRepository;
import com.attendwise.security.JwtUtil;
import com.attendwise.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        Role role = request.getRole() != null ? request.getRole() : Role.EMPLOYEE;

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        Employee employee = Employee.builder()
                .user(user)
                .fullName(request.getFullName())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .phone(request.getPhone())
                .joiningDate(LocalDate.now())
                .annualLeaveBalance(24)
                .build();
        employee = employeeRepository.save(employee);

        auditLogService.log("REGISTER", "User", user.getId(), "New user registered: " + user.getUsername());

        UserPrincipal principal = new UserPrincipal(user);
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("employeeId", employee.getId());
        String token = jwtUtil.generateToken(principal, claims);

        return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole(), employee.getId());
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long employeeId = employeeRepository.findByUserId(user.getId())
                .map(Employee::getId)
                .orElse(null);

        UserPrincipal principal = new UserPrincipal(user);
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("employeeId", employeeId);
        String token = jwtUtil.generateToken(principal, claims);

        auditLogService.log("LOGIN", "User", user.getId(), "User logged in: " + user.getUsername());

        return new AuthResponse(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole(), employeeId);
    }
}
