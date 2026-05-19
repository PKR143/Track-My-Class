package com.myclass.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentResponse implements Response{
    private Long id;
    private String registrationNumber;
    private String fullName;
    private String email;
    private String contactNumber;
    private LocalDate dateOfBirth;
    private Integer age;
    private String gender;
    private String address;
    private String departmentName;
    private String courseName;
//    private String className;
    private LocalDate admissionDate;
    private Boolean isActive;
}