package com.myclass.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClassScheduleResponse implements Response {

    private Long id;
    private Long classId;
    private String className;
    private String section;
    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private String teacherRegistrationNumber;
    private String teacherName;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomNumber;
    private Boolean isActive;
}