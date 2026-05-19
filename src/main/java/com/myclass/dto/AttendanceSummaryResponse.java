package com.myclass.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AttendanceSummaryResponse implements Response {
    private String registrationNumber;
    private String studentName;
    private String subjectCode;
    private String subjectName;
    private Long totalSessions;
    private Long present;
    private Long absent;
    private Long late;
    private Double attendancePercentage;
}