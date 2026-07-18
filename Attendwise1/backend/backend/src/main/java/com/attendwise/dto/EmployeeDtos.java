package com.attendwise.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

public class EmployeeDtos {

    @Data
    public static class EmployeeRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Department is required")
        private String department;

        @NotBlank(message = "Designation is required")
        private String designation;

        private String phone;
        private LocalDate joiningDate;
        private Long managerId;
        private Integer annualLeaveBalance;
    }

    @Data
    public static class EmployeeResponse {
        private Long id;
        private Long userId;
        private String username;
        private String email;
        private String fullName;
        private String department;
        private String designation;
        private String phone;
        private LocalDate joiningDate;
        private String profileImage;
        private Long managerId;
        private String managerName;
        private Integer annualLeaveBalance;
    }
}
