package com.myclass.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseRequest {

    @NotBlank(message = "Course code is required")
    @Size(max = 20, message = "Course code must not exceed 20 characters")
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(max = 100, message = "Course name must not exceed 100 characters")
    private String courseName;

    @NotNull(message = "Duration in years is required")
    @Min(value = 1, message = "Duration in years must be at least 1")
    @Max(value = 10, message = "Duration in years must not exceed 10")
    private Integer durationYears;

    @NotNull(message = "Duration in semesters is required")
    @Min(value = 1, message = "Duration in semesters must be at least 1")
    @Max(value = 20, message = "Duration in semesters must not exceed 20")
    private Integer durationSemesters;

    @NotNull(message = "Total fees is required")
    @Positive(message = "Total fees must be positive")
    private Double totalFees;

    @NotBlank(message = "Department code is required")
    @Size(max = 20, message = "Department code must not exceed 20 characters")
    private String departmentCode;
}
