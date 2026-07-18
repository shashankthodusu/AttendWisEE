package com.attendwise.service;

import com.attendwise.dto.CommonDtos.DashboardStats;
import com.attendwise.entity.AttendanceStatus;
import com.attendwise.entity.LeaveStatus;
import com.attendwise.repository.AttendanceRepository;
import com.attendwise.repository.EmployeeRepository;
import com.attendwise.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public DashboardStats getStats() {
        LocalDate today = LocalDate.now();
        long totalEmployees = employeeRepository.count();
        long presentToday = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.PRESENT);
        long absentToday = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.ABSENT);
        long onLeaveToday = attendanceRepository.countByDateAndStatus(today, AttendanceStatus.ON_LEAVE);

        long pending = leaveRequestRepository.countByStatus(LeaveStatus.PENDING);
        long approved = leaveRequestRepository.countByStatus(LeaveStatus.APPROVED);
        long rejected = leaveRequestRepository.countByStatus(LeaveStatus.REJECTED);

        LocalDate monthStart = today.withDayOfMonth(1);
        long workingDaysSoFar = java.time.temporal.ChronoUnit.DAYS.between(monthStart, today) + 1;
        long presentThisMonth = 0;
        // simple aggregate across all employees for the month-to-date
        for (var employee : employeeRepository.findAll()) {
            presentThisMonth += attendanceRepository.countByEmployeeIdAndStatusAndDateBetween(
                    employee.getId(), AttendanceStatus.PRESENT, monthStart, today);
        }
        double attendancePct = (totalEmployees == 0 || workingDaysSoFar == 0) ? 0.0
                : (presentThisMonth * 100.0) / (totalEmployees * workingDaysSoFar);

        return new DashboardStats(totalEmployees, presentToday, absentToday, onLeaveToday,
                pending, approved, rejected, Math.round(attendancePct * 100.0) / 100.0);
    }
}
