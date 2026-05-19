package com.myclass.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassRequest {

    @NotBlank(message = "Class name is required")
    @Size(max = 50, message = "Class name must not exceed 50 characters")
    private String className;

    @NotBlank(message = "Section is required")
    @Size(max = 5, message = "Section must not exceed 5 characters")
    private String section;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be at least 1")
    @Max(value = 20, message = "Semester must not exceed 20")
    private Integer semester;

    @NotNull(message = "Year is required")
    @Min(value = 1, message = "Year must be at least 1")
    private Integer year;

    @NotBlank(message = "Academic year is required (e.g. 2024-25)")
    private String academicYear;

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotNull(message = "Max students is required")
    @Min(value = 1, message = "Max students must be at least 1")
    @Max(value = 300, message = "Max students must not exceed 300")
    private Integer maxStudents;

    @NotBlank(message = "Room Number is required!!")
    private String roomNo;
}