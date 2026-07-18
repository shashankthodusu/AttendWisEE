package com.attendwise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(length = 50)
    private String department;

    @Column(length = 50)
    private String designation;

    @Column(length = 15)
    private String phone;

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "profile_image")
    private String profileImage;

    // Manager for this employee (self-referential, nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @Column(name = "annual_leave_balance")
    @Builder.Default
    private Integer annualLeaveBalance = 24;
}
