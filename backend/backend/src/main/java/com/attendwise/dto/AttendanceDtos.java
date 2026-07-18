package com.attendwise.dto;

import com.attendwise.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceDtos {

    @Data
    public static class MarkAttendanceRequest {
        private Long employeeId; // optional - self mark if null
        @NotNull(message = "Date is required")
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        @NotNull(message = "Status is required")
        private AttendanceStatus status;
        private String remarks;
    }

    @Data
    public static class AttendanceResponse {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String department;
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private AttendanceStatus status;
        private String remarks;
    }
}
