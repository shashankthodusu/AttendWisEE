package com.attendwise.config;

import com.attendwise.entity.Employee;
import com.attendwise.entity.Role;
import com.attendwise.entity.User;
import com.attendwise.repository.EmployeeRepository;
import com.attendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Seeds a default ADMIN account on first startup so the application can be
 * accessed immediately: username=admin / password=Admin@123
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@attendwise.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            admin = userRepository.save(admin);

            Employee adminEmployee = Employee.builder()
                    .user(admin)
                    .fullName("System Administrator")
                    .department("Administration")
                    .designation("Admin")
                    .joiningDate(LocalDate.now())
                    .annualLeaveBalance(24)
                    .build();
            employeeRepository.save(adminEmployee);

            System.out.println("=== Default admin created: username=admin password=Admin@123 ===");
        }
    }
}
