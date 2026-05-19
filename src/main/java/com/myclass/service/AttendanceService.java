package com.myclass.service;

import com.myclass.dto.*;
import com.myclass.entity.AttendanceRecord;
import com.myclass.entity.AttendanceSession;
import com.myclass.exception.StudentException;

import java.util.List;
public interface AttendanceService {

    // Get today's scheduled periods for a teacher
    List<TodayScheduleResponse> getTodaySchedule(String teacherRegNo) throws StudentException;

    // Mark attendance for a specific period (scheduleId + date)
    AttendanceSession markAttendance(AttendanceMarkRequest request, String teacherRegNo) throws StudentException;

    // Correct an already submitted session
    AttendanceSession updateAttendance(Long sessionId, AttendanceMarkRequest request) throws StudentException;

    // Get all student records for a specific session
    AttendanceResponse getSessionRecords(Long sessionId) throws StudentException;

    // Student views own attendance summary across all subjects
    List<AttendanceSummaryResponse> getSummaryByStudent(String studentRegNo) throws StudentException;

    // Teacher/Admin views all students' attendance for a class + subject
    List<AttendanceSummaryResponse> getSummaryByClassAndSubject(Long classId, Long subjectId) throws StudentException;
}