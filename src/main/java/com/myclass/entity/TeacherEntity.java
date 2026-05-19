package com.myclass.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name="teacher_entity")
@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class TeacherEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", unique = true, nullable = false)
    private String registrationNumber;

    @Column(name = "name")
    private String name;

    @Column(name="gender")
    private String gender;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    @Column(name = "specification")
    private String specification;

    @Column(name = "experience")
    private String experience;

    @Column(name = "qualification")
    private String qualification;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "contact")
    private String contact;

    @Column(name = "mail_id")
    private String mailId;

    @Column(name="address")
    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private DepartmentEntity department;



}
