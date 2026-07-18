package com.attendwise.dto;

import com.attendwise.entity.LeaveStatus;
import com.attendwise.entity.LeaveType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class LeaveDtos {

    @Data
    public static class LeaveApplyRequest {
        @NotNull(message = "Leave type is required")
        private LeaveType leaveType;

        @NotNull(message = "Start date is required")
        @FutureOrPresent(message = "Start date cannot be in the past")
        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;

        private String reason;
    }

    @Data
    public static class LeaveDecisionRequest {
        @NotNull(message = "Status is required")
        private LeaveStatus status; // APPROVED or REJECTED
        private String decisionRemarks;
    }

    @Data
    public static class LeaveResponse {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String department;
        private LeaveType leaveType;
        private LocalDate startDate;
        private LocalDate endDate;
        private long numberOfDays;
        private String reason;
        private LeaveStatus status;
        private LocalDateTime appliedOn;
        private String approvedByName;
        private String decisionRemarks;
        private LocalDateTime decidedOn;
        private String documentPath;
    }
}
