package com.attendwise.controller;

import com.attendwise.entity.AttendanceStatus;
import com.attendwise.entity.LeaveStatus;
import com.attendwise.entity.LeaveType;
import com.attendwise.repository.AttendanceRepository;
import com.attendwise.repository.EmployeeRepository;
import com.attendwise.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    // Attendance status breakdown for today - feeds a pie/bar chart
    @GetMapping("/attendance-summary")
    public ResponseEntity<Map<String, Long>> attendanceSummary() {
        LocalDate today = LocalDate.now();
        Map<String, Long> summary = new LinkedHashMap<>();
        for (AttendanceStatus status : AttendanceStatus.values()) {
            summary.put(status.name(), attendanceRepository.countByDateAndStatus(today, status));
        }
        return ResponseEntity.ok(summary);
    }

    // Leave status breakdown - feeds a pie/bar chart
    @GetMapping("/leave-summary")
    public ResponseEntity<Map<String, Long>> leaveSummary() {
        Map<String, Long> summary = new LinkedHashMap<>();
        for (LeaveStatus status : LeaveStatus.values()) {
            summary.put(status.name(), leaveRequestRepository.countByStatus(status));
        }
        return ResponseEntity.ok(summary);
    }

    // Per-employee attendance percentage over the last 30 days - feeds a bar chart
    @GetMapping("/attendance-by-employee")
    public ResponseEntity<Map<String, Object>> attendanceByEmployee() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(29);
        long totalDays = 30;

        Map<String, Object> result = new LinkedHashMap<>();
        employeeRepository.findAll().forEach(employee -> {
            long present = attendanceRepository.countByEmployeeIdAndStatusAndDateBetween(
                    employee.getId(), AttendanceStatus.PRESENT, start, end);
            double pct = Math.round((present * 100.0 / totalDays) * 100.0) / 100.0;
            result.put(employee.getFullName(), pct);
        });
        return ResponseEntity.ok(result);
    }

    // Leave requests grouped by type - feeds a bar chart
    @GetMapping("/leave-by-type")
    public ResponseEntity<Map<String, Long>> leaveByType() {
        Map<String, Long> result = new LinkedHashMap<>();
        for (LeaveType type : LeaveType.values()) {
            long count = leaveRequestRepository.findAll().stream()
                    .filter(l -> l.getLeaveType() == type)
                    .count();
            result.put(type.name(), count);
        }
        return ResponseEntity.ok(result);
    }
}
