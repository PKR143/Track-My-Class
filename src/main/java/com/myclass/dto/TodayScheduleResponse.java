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
public class TodayScheduleResponse implements Response {

    private Long scheduleId;
    private String dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String roomNumber;

    // Subject info
    private String subjectCode;
    private String subjectName;

    // Class info
    private Long classId;
    private String className;
    private String section;
    private Integer semester;

    // Whether attendance is already marked for today
    private Boolean attendanceMarked;
    private Long sessionId; // populated if attendance already marked
}
