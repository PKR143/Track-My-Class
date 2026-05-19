package com.myclass.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClassScheduleRequest {

    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Subject Code is required")
    private String subjectCode;

    @NotBlank(message = "Teacher registration number is required")
    private String teacherRegistrationNumber;

    @NotBlank(message = "Day of week is required (e.g. MONDAY)")
    @Pattern(regexp = "MONDAY|TUESDAY|WEDNESDAY|THURSDAY|FRIDAY|SATURDAY",
            message = "Day must be one of: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY")
    private String dayOfWeek;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    private String roomNumber;
}