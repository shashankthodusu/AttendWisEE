package com.attendwise.service;

import com.attendwise.dto.EmployeeDtos.*;
import com.attendwise.entity.Employee;
import com.attendwise.exception.ResourceNotFoundException;
import com.attendwise.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AuditLogService auditLogService;

    public Page<EmployeeResponse> search(String keyword, String department, Pageable pageable) {
        Specification<Employee> spec = (root, query, cb) -> cb.conjunction();

        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("fullName")), like),
                    cb.like(cb.lower(root.get("designation")), like)
            ));
        }
        if (department != null && !department.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("department")), department.toLowerCase()));
        }

        return employeeRepository.findAll(spec, pageable).map(this::toResponse);
    }

    public EmployeeResponse getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return toResponse(employee);
    }

    public EmployeeResponse getByUsername(String username) {
        Employee employee = employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for user: " + username));
        return toResponse(employee);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        employee.setFullName(request.getFullName());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setPhone(request.getPhone());
        if (request.getJoiningDate() != null) employee.setJoiningDate(request.getJoiningDate());
        if (request.getAnnualLeaveBalance() != null) employee.setAnnualLeaveBalance(request.getAnnualLeaveBalance());

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found with id: " + request.getManagerId()));
            employee.setManager(manager);
        }

        employee = employeeRepository.save(employee);
        auditLogService.log("UPDATE", "Employee", employee.getId(), "Employee profile updated: " + employee.getFullName());
        return toResponse(employee);
    }

    @Transactional
    public void updateProfileImage(Long id, String imagePath) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employee.setProfileImage(imagePath);
        employeeRepository.save(employee);
        auditLogService.log("UPDATE", "Employee", employee.getId(), "Profile image updated");
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        employeeRepository.delete(employee);
        auditLogService.log("DELETE", "Employee", id, "Employee deleted: " + employee.getFullName());
    }

    public Employee getEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    public Employee getEntityByUsername(String username) {
        return employeeRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for user: " + username));
    }

    private EmployeeResponse toResponse(Employee e) {
        EmployeeResponse dto = new EmployeeResponse();
        dto.setId(e.getId());
        dto.setUserId(e.getUser().getId());
        dto.setUsername(e.getUser().getUsername());
        dto.setEmail(e.getUser().getEmail());
        dto.setFullName(e.getFullName());
        dto.setDepartment(e.getDepartment());
        dto.setDesignation(e.getDesignation());
        dto.setPhone(e.getPhone());
        dto.setJoiningDate(e.getJoiningDate());
        dto.setProfileImage(e.getProfileImage());
        dto.setAnnualLeaveBalance(e.getAnnualLeaveBalance());
        if (e.getManager() != null) {
            dto.setManagerId(e.getManager().getId());
            dto.setManagerName(e.getManager().getFullName());
        }
        return dto;
    }
}
