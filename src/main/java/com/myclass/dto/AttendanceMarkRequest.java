package com.myclass.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceMarkRequest {

    // The specific period/slot from class_schedule table
    // This identifies: class + subject + day + time — all in one
    @NotNull(message = "Schedule ID is required")
    private Long scheduleId;

    // Date on which this period is being conducted
    @NotNull(message = "Session date is required")
    private LocalDate sessionDate;

    // List of student attendance entries
    @NotEmpty(message = "Attendance records cannot be empty")
    private List<StudentAttendanceEntry> records;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StudentAttendanceEntry {
        private String registrationNumber;
        private String status; // PRESENT / ABSENT / LATE
        private String remarks;
    }
}