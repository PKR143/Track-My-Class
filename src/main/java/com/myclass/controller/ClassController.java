package com.myclass.controller;

import com.myclass.dto.*;
        import com.myclass.exception.StudentException;
import com.myclass.service.ClassService;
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

        import java.util.List;

@RestController
@RequestMapping("/api/v1/class")
@CrossOrigin(origins = "*")
@Slf4j
public class ClassController {

    @Autowired
    private ClassService classService;
    /**
     * POST /api/v1/class/create
     * Create a new class (Admin only)
     * Body: { className, section, semester, year, academicYear, courseCode, maxStudents }
     */
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> createClass(
            @Valid @RequestBody ClassRequest request) throws StudentException {

        log.info("Create class request received: {}", request);
        ClassResponse response = classService.createClass(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Util.mapToGeneralResponse(response, "CREATED", "Class created successfully."));
    }

    /**
     * GET /api/v1/class/{id}
     * Get a class by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<GeneralResponse> getClassById(
            @PathVariable Long id) throws StudentException {

        log.info("Get class by id request: {}", id);
        ClassResponse response = classService.getClassById(id);

        return ResponseEntity.ok(Util.mapToGeneralResponse(response, "SUCCESS", "Class details fetched."));
    }

    /**
     * GET /api/v1/class/all
     * Get all active classes
     */
    @GetMapping("/all")
    public ResponseEntity<Object> getAllClasses() throws StudentException {

        log.info("Get all classes request received.");
        List<ClassResponse> response = classService.getAllClasses();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/class/all/course/{courseCode}
     * Get all classes for a specific course
     */
    @GetMapping("/all/course/{courseCode}")
    public ResponseEntity<?> getClassesByCourse(
            @PathVariable String courseCode) throws StudentException {

        log.info("Get classes by course request: {}", courseCode);
        List<ClassResponse> response = classService.getClassesByCourse(courseCode);

        if (response.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No classes found for course: " + courseCode));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/class/all/semester/{semester}
     * Get all classes for a specific semester
     */
    @GetMapping("/all/semester/{semester}")
    public ResponseEntity<?> getClassesBySemester(
            @PathVariable Integer semester) throws StudentException {

        log.info("Get classes by semester request: {}", semester);
        List<ClassResponse> response = classService.getClassesBySemester(semester);

        if (response.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No classes found for semester: " + semester));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/v1/class/{id}
     * Update a class (Admin only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> updateClass(
            @PathVariable Long id,
            @Valid @RequestBody ClassRequest request) throws StudentException {

        log.info("Update class request received for id: {}", id);
        ClassResponse response = classService.updateClass(id, request);

        return ResponseEntity.ok(Util.mapToGeneralResponse(response, "SUCCESS", "Class updated successfully."));
    }

    /**
     * DELETE /api/v1/class/{id}
     * Soft-delete a class (Admin only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> deleteClass(
            @PathVariable Long id) throws StudentException {

        log.info("Delete class request received for id: {}", id);
        classService.deleteClass(id);

        return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS", "Class deleted successfully."));
    }

    /**
     * POST /api/v1/class/schedule/add
     * Add a schedule slot to a class (Admin only)
     * Body: { classId, subjectId, teacherRegistrationNumber, dayOfWeek, startTime, endTime, roomNumber }
     */
    @PostMapping("/schedule/add")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> addSchedule(
            @Valid @RequestBody ClassScheduleRequest request) throws StudentException {

        log.info("Add schedule request received for class: {}", request.getClassId());
        ClassScheduleResponse response = classService.addSchedule(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Util.mapToGeneralResponse(response, "CREATED", "Schedule slot added successfully."));
    }

    /**
     * GET /api/v1/class/schedule/class/{classId}
     * Get full weekly timetable for a class (accessible by all roles)
     */
    @GetMapping("/schedule/class/{classId}")
    public ResponseEntity<?> getScheduleByClass(
            @PathVariable Long classId) throws StudentException {

        log.info("Get schedule by class request: {}", classId);
        List<ClassScheduleResponse> response = classService.getScheduleByClass(classId);

        if (response.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No schedule found for class id: " + classId + ". Please contact Admin."));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/class/schedule/teacher
     * Get schedule for the currently logged-in teacher
     * Teachers can only see their own schedule via JWT
     */
    @GetMapping("/schedule/teacher")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<?> getMySchedule(
            @AuthenticationPrincipal UserDetails userDetails) throws StudentException {

        String teacherRegNo = userDetails.getUsername();
        log.info("Get schedule request by teacher: {}", teacherRegNo);
        List<ClassScheduleResponse> response = classService.getScheduleByTeacher(teacherRegNo);

        if (response.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No schedule assigned yet. Please contact Admin."));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/class/schedule/teacher/{regNo}
     * Get schedule for a specific teacher by reg number (Admin only)
     */
    @GetMapping("/schedule/teacher/{regNo}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> getScheduleByTeacher(
            @PathVariable String regNo) throws StudentException {

        log.info("Get schedule by teacher request: {}", regNo);
        List<ClassScheduleResponse> response = classService.getScheduleByTeacher(regNo);

        if (response.isEmpty()) {
            return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS",
                    "No schedule assigned to teacher: " + regNo));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * PUT /api/v1/class/schedule/{scheduleId}
     * Update a schedule slot (Admin only)
     */
    @PutMapping("/schedule/{scheduleId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> updateSchedule(
            @PathVariable Long scheduleId,
            @Valid @RequestBody ClassScheduleRequest request) throws StudentException {

        log.info("Update schedule request for id: {}", scheduleId);
        ClassScheduleResponse response = classService.updateSchedule(scheduleId, request);

        return ResponseEntity.ok(Util.mapToGeneralResponse(response, "SUCCESS", "Schedule updated successfully."));
    }

    /**
     * DELETE /api/v1/class/schedule/{scheduleId}
     * Soft-delete a schedule slot (Admin only)
     */
    @DeleteMapping("/schedule/{scheduleId}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<GeneralResponse> deleteSchedule(
            @PathVariable Long scheduleId) throws StudentException {

        log.info("Delete schedule request for id: {}", scheduleId);
        classService.deleteSchedule(scheduleId);

        return ResponseEntity.ok(Util.mapToGeneralResponse(null, "SUCCESS", "Schedule slot removed successfully."));
    }
}