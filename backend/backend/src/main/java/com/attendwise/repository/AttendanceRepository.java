package com.attendwise.repository;

import com.attendwise.entity.Attendance;
import com.attendwise.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long>, JpaSpecificationExecutor<Attendance> {
    Optional<Attendance> findByEmployeeIdAndDate(Long employeeId, LocalDate date);
    List<Attendance> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate start, LocalDate end);
    long countByDateAndStatus(LocalDate date, AttendanceStatus status);
    long countByEmployeeIdAndStatusAndDateBetween(Long employeeId, AttendanceStatus status, LocalDate start, LocalDate end);
}
