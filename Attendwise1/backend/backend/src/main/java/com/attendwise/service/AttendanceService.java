package com.attendwise.service;

import com.attendwise.dto.AttendanceDtos.*;
import com.attendwise.entity.Attendance;
import com.attendwise.entity.AttendanceStatus;
import com.attendwise.entity.Employee;
import com.attendwise.exception.BadRequestException;
import com.attendwise.exception.ResourceNotFoundException;
import com.attendwise.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;
    private final AuditLogService auditLogService;

    @Transactional
    public AttendanceResponse markAttendance(MarkAttendanceRequest request, String actingUsername) {
        Employee employee;
        if (request.getEmployeeId() != null) {
            employee = employeeService.getEntityById(request.getEmployeeId());
        } else {
            employee = employeeService.getEntityByUsername(actingUsername);
        }

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(employee.getId(), request.getDate())
                .orElse(Attendance.builder().employee(employee).date(request.getDate()).build());

        if (request.getCheckOut() != null && request.getCheckIn() != null
                && request.getCheckOut().isBefore(request.getCheckIn())) {
            throw new BadRequestException("Check-out time cannot be before check-in time");
        }

        attendance.setCheckIn(request.getCheckIn());
        attendance.setCheckOut(request.getCheckOut());
        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());

        attendance = attendanceRepository.save(attendance);
        auditLogService.log("MARK_ATTENDANCE", "Attendance", attendance.getId(),
                "Attendance marked for " + employee.getFullName() + " on " + request.getDate());

        return toResponse(attendance);
    }

    public Page<AttendanceResponse> search(Long employeeId, LocalDate startDate, LocalDate endDate,
                                            AttendanceStatus status, Pageable pageable) {
        Specification<Attendance> spec = (root, query, cb) -> cb.conjunction();

        if (employeeId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("employee").get("id"), employeeId));
        }
        if (startDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), startDate));
        }
        if (endDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("date"), endDate));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        return attendanceRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Transactional
    public void delete(Long id) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found with id: " + id));
        attendanceRepository.delete(attendance);
        auditLogService.log("DELETE", "Attendance", id, "Attendance record deleted");
    }

    private AttendanceResponse toResponse(Attendance a) {
        AttendanceResponse dto = new AttendanceResponse();
        dto.setId(a.getId());
        dto.setEmployeeId(a.getEmployee().getId());
        dto.setEmployeeName(a.getEmployee().getFullName());
        dto.setDepartment(a.getEmployee().getDepartment());
        dto.setDate(a.getDate());
        dto.setCheckIn(a.getCheckIn());
        dto.setCheckOut(a.getCheckOut());
        dto.setStatus(a.getStatus());
        dto.setRemarks(a.getRemarks());
        return dto;
    }
}
