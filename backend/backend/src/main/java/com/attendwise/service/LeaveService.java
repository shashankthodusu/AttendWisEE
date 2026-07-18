package com.attendwise.service;

import com.attendwise.dto.LeaveDtos.*;
import com.attendwise.entity.*;
import com.attendwise.exception.BadRequestException;
import com.attendwise.exception.ResourceNotFoundException;
import com.attendwise.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;
    private final AuditLogService auditLogService;
    private final EmailService emailService;

    @Transactional
    public LeaveResponse apply(LeaveApplyRequest request, String username, String documentPath) {
        Employee employee = employeeService.getEntityByUsername(username);

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        if (days > employee.getAnnualLeaveBalance() && request.getLeaveType() != LeaveType.UNPAID) {
            throw new BadRequestException("Insufficient leave balance. Available: " + employee.getAnnualLeaveBalance() + " day(s)");
        }

        LeaveRequest leave = LeaveRequest.builder()
                .employee(employee)
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .documentPath(documentPath)
                .build();

        leave = leaveRequestRepository.save(leave);
        auditLogService.log("APPLY_LEAVE", "LeaveRequest", leave.getId(),
                employee.getFullName() + " applied for " + request.getLeaveType() + " leave");

        return toResponse(leave);
    }

    @Transactional
    public LeaveResponse decide(Long leaveId, LeaveDecisionRequest request, String deciderUsername) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("This leave request has already been " + leave.getStatus().name().toLowerCase());
        }
        if (request.getStatus() != LeaveStatus.APPROVED && request.getStatus() != LeaveStatus.REJECTED) {
            throw new BadRequestException("Decision status must be APPROVED or REJECTED");
        }

        Employee decider = employeeService.getEntityByUsername(deciderUsername);

        leave.setStatus(request.getStatus());
        leave.setDecisionRemarks(request.getDecisionRemarks());
        leave.setApprovedBy(decider);
        leave.setDecidedOn(java.time.LocalDateTime.now());

        if (request.getStatus() == LeaveStatus.APPROVED) {
            long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
            Employee employee = leave.getEmployee();
            employee.setAnnualLeaveBalance(Math.max(0, employee.getAnnualLeaveBalance() - (int) days));
        }

        leave = leaveRequestRepository.save(leave);

        auditLogService.log(request.getStatus().name(), "LeaveRequest", leave.getId(),
                "Leave request " + request.getStatus().name().toLowerCase() + " by " + decider.getFullName());

        emailService.send(leave.getEmployee().getUser().getEmail(),
                "Leave Request " + request.getStatus().name(),
                "Your leave request from " + leave.getStartDate() + " to " + leave.getEndDate() +
                        " has been " + request.getStatus().name().toLowerCase() + ".");

        return toResponse(leave);
    }

    @Transactional
    public LeaveResponse cancel(Long leaveId, String username) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with id: " + leaveId));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending leave requests can be cancelled");
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        leave = leaveRequestRepository.save(leave);
        auditLogService.log("CANCEL", "LeaveRequest", leave.getId(), "Leave request cancelled by " + username);
        return toResponse(leave);
    }

    public Page<LeaveResponse> search(Long employeeId, LeaveStatus status, LeaveType leaveType, Pageable pageable) {
        Specification<LeaveRequest> spec = (root, query, cb) -> cb.conjunction();

        if (employeeId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("employee").get("id"), employeeId));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (leaveType != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("leaveType"), leaveType));
        }

        return leaveRequestRepository.findAll(spec, pageable).map(this::toResponse);
    }

    private LeaveResponse toResponse(LeaveRequest l) {
        LeaveResponse dto = new LeaveResponse();
        dto.setId(l.getId());
        dto.setEmployeeId(l.getEmployee().getId());
        dto.setEmployeeName(l.getEmployee().getFullName());
        dto.setDepartment(l.getEmployee().getDepartment());
        dto.setLeaveType(l.getLeaveType());
        dto.setStartDate(l.getStartDate());
        dto.setEndDate(l.getEndDate());
        dto.setNumberOfDays(ChronoUnit.DAYS.between(l.getStartDate(), l.getEndDate()) + 1);
        dto.setReason(l.getReason());
        dto.setStatus(l.getStatus());
        dto.setAppliedOn(l.getAppliedOn());
        dto.setDecisionRemarks(l.getDecisionRemarks());
        dto.setDecidedOn(l.getDecidedOn());
        dto.setDocumentPath(l.getDocumentPath());
        if (l.getApprovedBy() != null) {
            dto.setApprovedByName(l.getApprovedBy().getFullName());
        }
        return dto;
    }
}
