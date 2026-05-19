package com.myclass.controller;

import com.myclass.dto.*;
import com.myclass.entity.AttendanceRecord;
import com.myclass.entity.AttendanceSession;
import com.myclass.exception.StudentException;
import com.myclass.service.AttendanceService;
import com.myclass.util.Util;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/attendance")
@CrossOrigin(origins = "*")
@Slf4j
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    // ─────────────────────────────────────────────────────────────────────────
    // GET TODAY'S SCHEDULE — Teacher sees their periods for today
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/attendance/today-schedule
     *
     * Returns the list of periods scheduled for the logged-in teacher today.
     * Each slot shows: subject, class, time, room, and whether attendance is already marked.
     * Teacher uses this to pick which period to mark attendance for.
     *
     * Role: TEACHER, ADMIN
     */
    @GetMapping("/today-schedule")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<?> getTodaySchedule(
            @AuthenticationPrincipal UserDetails userDetails) throws StudentException {

        String teacherRegNo = userDetails.getUsername();
        log.info("Today schedule request by teacher: {}", teacherRegNo);

        List<TodayScheduleResponse> schedule = attendanceService.getTodaySchedule(teacherRegNo);

        if (schedule.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No classes scheduled for today."));
        }

        long pendingCount = schedule.stream().filter(s -> !s.getAttendanceMarked()).count();

        Map<String, Object> response = new HashMap<>();
        response.put("data",schedule);

        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MARK ATTENDANCE — per period
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * POST /api/v1/attendance/mark
     *
     * Mark attendance for a specific period (schedule slot).
     * Teacher's registration number is extracted from JWT automatically.
     *
     * Body:
     * {
     *   "scheduleId": 3,
     *   "sessionDate": "2025-04-07",
     *   "records": [
     *     { "registrationNumber": "STU2024001", "status": "PRESENT", "remarks": "" },
     *     { "registrationNumber": "STU2024002", "status": "ABSENT",  "remarks": "Sick" },
     *     { "registrationNumber": "STU2024003", "status": "LATE",    "remarks": "10 min late" }
     *   ]
     * }
     *
     * Note: Students NOT included in records are auto-marked ABSENT.
     *
     * Role: TEACHER, ADMIN
     */
    @PostMapping("/mark")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<GeneralResponse> markAttendance(
            @Valid @RequestBody AttendanceMarkRequest request,
            @AuthenticationPrincipal UserDetails userDetails) throws StudentException {

        String teacherRegNo = userDetails.getUsername();
        log.info("Mark attendance: teacher={}, scheduleId={}, date={}",
                teacherRegNo, request.getScheduleId(), request.getSessionDate());

        AttendanceSession session = attendanceService.markAttendance(request, teacherRegNo);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Util.mapToGeneralResponse(null, "CREATED",
                        "Attendance marked successfully. Session id: " + session.getId()
                                + ". Total students recorded: " + request.getRecords().size() + "."));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE ATTENDANCE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * PUT /api/v1/attendance/session/{sessionId}
     *
     * Correct attendance for an already submitted session.
     * Only the records provided in the body are updated — others stay unchanged.
     *
     * Body:
     * {
     *   "scheduleId": null,
     *   "sessionDate": null,
     *   "records": [
     *     { "registrationNumber": "STU2024001", "status": "LATE", "remarks": "Arrived 10 min late" }
     *   ]
     * }
     *
     * Role: TEACHER, ADMIN
     */
    @PutMapping("/session/{sessionId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<GeneralResponse> updateAttendance(
            @PathVariable Long sessionId,
            @RequestBody AttendanceMarkRequest request) throws StudentException {

        log.info("Update attendance request for session id: {}", sessionId);

        if (request.getRecords() == null || request.getRecords().isEmpty()) {
            throw new StudentException("ATT_006",
                    "Please provide at least one record to update.");
        }

        attendanceService.updateAttendance(sessionId, request);

        return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                "Attendance updated successfully for session id: " + sessionId));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET SESSION RECORDS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/attendance/session/{sessionId}/records
     *
     * Get all student records for a specific session.
     *
     * Role: TEACHER, ADMIN
     */
    @GetMapping("/session/{sessionId}/records")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<?> getSessionRecords(
            @PathVariable Long sessionId) throws StudentException {

        log.info("Get session records for session id: {}", sessionId);

        AttendanceResponse records = attendanceService.getSessionRecords(sessionId);

        if (records == null) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No records found for session id: " + sessionId));
        }

        return ResponseEntity.ok(records);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STUDENT — OWN ATTENDANCE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/attendance/summary/me
     *
     * Student views their own attendance summary across all subjects via JWT.
     *
     * Role: STUDENT
     */
    @GetMapping("/summary/me")
    @PreAuthorize("hasAnyRole('STUDENT')")
    public ResponseEntity<?> getMyAttendanceSummary(
            @AuthenticationPrincipal UserDetails userDetails) throws StudentException {

        String studentRegNo = userDetails.getUsername();
        log.info("Student attendance summary for: {}", studentRegNo);

        List<AttendanceSummaryResponse> summary = attendanceService.getSummaryByStudent(studentRegNo);

        if (summary.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No attendance records found yet."));
        }

        return ResponseEntity.ok(summary);
    }

    /**
     * GET /api/v1/attendance/summary/student/{regNo}
     *
     * Admin or Teacher views a specific student's attendance summary.
     *
     * Role: ADMIN, TEACHER
     */
    @GetMapping("/summary/student/{regNo}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> getStudentSummary(
            @PathVariable String regNo) throws StudentException {

        log.info("Attendance summary request for student: {}", regNo);

        List<AttendanceSummaryResponse> summary = attendanceService.getSummaryByStudent(regNo);

        if (summary.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No attendance records found for student: " + regNo));
        }
        Map<String, Object> response = new HashMap<>();
        response.put("data",summary);

        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CLASS + SUBJECT SUMMARY
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/attendance/summary/class/{classId}/subject/{subjectId}
     *
     * Full attendance summary for all students in a class for one subject.
     *
     * Role: ADMIN, TEACHER
     */
    @GetMapping("/summary/class/{classId}/subject/{subjectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> getClassSubjectSummary(
            @PathVariable Long classId,
            @PathVariable Long subjectId) throws StudentException {

        log.info("Class attendance summary: classId={}, subjectId={}", classId, subjectId);

        List<AttendanceSummaryResponse> summary =
                attendanceService.getSummaryByClassAndSubject(classId, subjectId);

        if (summary.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No attendance data found. No sessions may have been conducted yet."));
        }

        long belowThreshold = summary.stream()
                .filter(s -> s.getAttendancePercentage() < 75.0)
                .count();

        return ResponseEntity.ok(summary);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LOW ATTENDANCE REPORT
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/attendance/report/low/{classId}/{subjectId}
     *
     * Returns only students below 75% for a class and subject.
     *
     * Role: ADMIN, TEACHER
     */
    @GetMapping("/report/low/{classId}/{subjectId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<?> getLowAttendanceReport(
            @PathVariable Long classId,
            @PathVariable Long subjectId) throws StudentException {

        log.info("Low attendance report: classId={}, subjectId={}", classId, subjectId);

        List<AttendanceSummaryResponse> all =
                attendanceService.getSummaryByClassAndSubject(classId, subjectId);

        List<AttendanceSummaryResponse> low = all.stream()
                .filter(s -> s.getAttendancePercentage() < 75.0)
                .toList();

        if (low.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No students below 75%. All students are eligible."));
        }

        return ResponseEntity.ok(low);
    }
}