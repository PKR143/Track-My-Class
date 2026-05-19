package com.myclass.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "departments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "department_code", unique = true, nullable = false)
    private String departmentCode; // e.g., "CSE", "ECE", "ME"

    @Column(name = "department_name", nullable = false)
    private String departmentName;

    @Column(name = "hod_name")
    private String hodName;

    @Column(name = "hod_email")
    private String hodEmail;

    @Column(name = "hod_contact")
    private String hodContact;

    @Column(name = "is_active")
    private Boolean isActive = true;
}