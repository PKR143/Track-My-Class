package com.myclass.service;

import com.myclass.dto.*;
import com.myclass.entity.*;
import com.myclass.exception.StudentException;
import com.myclass.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired
    private AttendanceSessionRepo sessionRepo;

    @Autowired
    private AttendanceRecordRepo recordRepo;

    @Autowired
    private StudentRepo studentRepo;

    @Autowired
    private TeacherRepo teacherRepo;

    @Autowired
    private ClassScheduleRepo scheduleRepo;

    // ─────────────────────────────────────────────────────────────────────────
    // GET TODAY'S SCHEDULE FOR TEACHER
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<TodayScheduleResponse> getTodaySchedule(String teacherRegNo) throws StudentException {

        log.info("Fetching today's schedule for teacher: {}", teacherRegNo);

        teacherRepo.findByRegistrationNumber(teacherRegNo)
                .orElseThrow(() -> new StudentException("ATT_100",
                        "Teacher not found with registration number: " + teacherRegNo));

        String today = LocalDate.now().getDayOfWeek().name();
        log.info("Today is: {}", today);

        List<ClassScheduleEntity> slots = scheduleRepo
                .findByTeacherRegistrationNumberAndDayOfWeekAndIsActiveTrue(teacherRegNo, today);

        if (slots.isEmpty()) {
            log.info("No classes scheduled for teacher: {} on {}", teacherRegNo, today);
            return Collections.emptyList();
        }

        return slots.stream().map(slot -> {
                    boolean marked = sessionRepo.existsByScheduleIdAndSessionDate(slot.getId(), LocalDate.now());
                    Long sessionId = null;
                    if (marked) {
                        sessionId = sessionRepo.findByScheduleIdAndSessionDate(slot.getId(), LocalDate.now())
                                .map(AttendanceSession::getId)
                                .orElse(null);
                    }

                    return TodayScheduleResponse.builder()
                            .scheduleId(slot.getId())
                            .dayOfWeek(slot.getDayOfWeek())
                            .startTime(slot.getStartTime())
                            .endTime(slot.getEndTime())
                            .roomNumber(slot.getRoomNumber())
                            .subjectCode(slot.getSubject().getSubjectCode())
                            .subjectName(slot.getSubject().getSubjectName())
                            .classId(slot.getClassEntity().getId())
                            .className(slot.getClassEntity().getClassName())
                            .section(slot.getClassEntity().getSection())
                            .semester(slot.getClassEntity().getSemester())
                            .attendanceMarked(marked)
                            .sessionId(sessionId)
                            .build();
                }).sorted(Comparator.comparing(TodayScheduleResponse::getStartTime))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MARK ATTENDANCE — per period
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AttendanceSession markAttendance(AttendanceMarkRequest request, String teacherRegNo)
            throws StudentException {

        log.info("Mark attendance: teacher={}, scheduleId={}, date={}",
                teacherRegNo, request.getScheduleId(), request.getSessionDate());

        // Validate teacher
        TeacherEntity teacher = teacherRepo.findByRegistrationNumber(teacherRegNo)
                .orElseThrow(() -> new StudentException("ATT_100",
                        "Teacher not found with registration number: " + teacherRegNo));

        // Validate schedule slot
        ClassScheduleEntity schedule = scheduleRepo.findById(request.getScheduleId())
                .orElseThrow(() -> new StudentException("ATT_107",
                        "Schedule slot not found with id: " + request.getScheduleId()));

        if (!Boolean.TRUE.equals(schedule.getIsActive())) {
            throw new StudentException("ATT_108",
                    "Schedule slot id: " + request.getScheduleId() + " is inactive.");
        }

        // Session date must not be in future
        if (request.getSessionDate().isAfter(LocalDate.now())) {
            throw new StudentException("ATT_103",
                    "Attendance cannot be marked for a future date: " + request.getSessionDate());
        }

        // Day of session date must match schedule slot day
        String sessionDay = request.getSessionDate().getDayOfWeek().name();
        if (!schedule.getDayOfWeek().equalsIgnoreCase(sessionDay)) {
            throw new StudentException("ATT_109",
                    "Session date '" + request.getSessionDate() + "' falls on " + sessionDay
                            + " but this schedule slot is for " + schedule.getDayOfWeek()
                            + ". Please select a correct date.");
        }

        // Duplicate check
        if (sessionRepo.existsByScheduleIdAndSessionDate(request.getScheduleId(), request.getSessionDate())) {
            throw new StudentException("ATT_001",
                    "Attendance already marked for schedule slot id: " + request.getScheduleId()
                            + " on " + request.getSessionDate()
                            + ". Use the update endpoint to make corrections.");
        }

        // Validate statuses
        List<String> validStatuses = List.of("PRESENT", "ABSENT", "LATE");
        for (AttendanceMarkRequest.StudentAttendanceEntry entry : request.getRecords()) {
            if (entry.getStatus() == null || !validStatuses.contains(entry.getStatus().toUpperCase())) {
                throw new StudentException("ATT_003",
                        "Invalid status '" + entry.getStatus() + "' for student: "
                                + entry.getRegistrationNumber() + ". Allowed: PRESENT, ABSENT, LATE.");
            }
        }

        // Fetch all students in the class
        Long classId = schedule.getClassEntity().getId();
        Collection<StudentEntity> classStudents = studentRepo.findByStudentClassId(classId);

        if (classStudents.isEmpty()) {
            throw new StudentException("ATT_104",
                    "No students found in class id: " + classId);
        }

        // Build lookup map of submitted records
        Map<String, AttendanceMarkRequest.StudentAttendanceEntry> requestMap = request.getRecords()
                .stream()
                .collect(Collectors.toMap(
                        e -> e.getRegistrationNumber().trim(),
                        e -> e,
                        (e1, e2) -> e1));

        // Validate submitted reg numbers belong to this class
        Map<String, StudentEntity> studentMap = classStudents.stream()
                .collect(Collectors.toMap(StudentEntity::getRegistrationNumber, s -> s));

        for (String regNo : requestMap.keySet()) {
            if (!studentMap.containsKey(regNo)) {
                throw new StudentException("ATT_105",
                        "Student '" + regNo + "' does not belong to class id: " + classId);
            }
        }

        // Create the session
        AttendanceSession session = AttendanceSession.builder()
                .schedule(schedule)
                .markedBy(teacher)
                .sessionDate(request.getSessionDate())
                .createdAt(LocalDate.now())
                .build();

        AttendanceSession savedSession = sessionRepo.save(session);
        log.info("Session created: id={}, scheduleId={}, date={}",
                savedSession.getId(), schedule.getId(), request.getSessionDate());

        // Create one record per student — absent if not in submitted list
        List<AttendanceRecord> records = classStudents.stream().map(student -> {
            AttendanceMarkRequest.StudentAttendanceEntry entry =
                    requestMap.get(student.getRegistrationNumber());
            String status  = (entry != null) ? entry.getStatus().toUpperCase() : "ABSENT";
            String remarks = (entry != null) ? entry.getRemarks() : "Auto-marked absent";

            return AttendanceRecord.builder()
                    .session(savedSession)
                    .student(student)
                    .status(status)
                    .remarks(remarks)
                    .build();
        }).collect(Collectors.toList());

        recordRepo.saveAll(records);
        log.info("Saved {} records for session id: {}", records.size(), savedSession.getId());

        return savedSession;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE ATTENDANCE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AttendanceSession updateAttendance(Long sessionId, AttendanceMarkRequest request)
            throws StudentException {

        log.info("Update attendance for session id: {}", sessionId);

        AttendanceSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new StudentException("ATT_002",
                        "Attendance session not found with id: " + sessionId));

        List<String> validStatuses = List.of("PRESENT", "ABSENT", "LATE");
        for (AttendanceMarkRequest.StudentAttendanceEntry entry : request.getRecords()) {
            if (entry.getStatus() == null || !validStatuses.contains(entry.getStatus().toUpperCase())) {
                throw new StudentException("ATT_003",
                        "Invalid status '" + entry.getStatus() + "' for student: "
                                + entry.getRegistrationNumber() + ". Allowed: PRESENT, ABSENT, LATE.");
            }
        }

        for (AttendanceMarkRequest.StudentAttendanceEntry entry : request.getRecords()) {
            recordRepo.findBySessionIdAndStudentRegNo(sessionId, entry.getRegistrationNumber().trim())
                    .ifPresentOrElse(record -> {
                        record.setStatus(entry.getStatus().toUpperCase());
                        record.setRemarks(entry.getRemarks());
                        recordRepo.save(record);
                        log.info("Updated record: student={}, session={}", entry.getRegistrationNumber(), sessionId);
                    }, () -> log.warn("No record found for student: {} in session: {} — skipping.",
                            entry.getRegistrationNumber(), sessionId));
        }

        return session;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET SESSION RECORDS
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public AttendanceResponse getSessionRecords(Long sessionId) throws StudentException {

        log.info("Fetching records for session id: {}", sessionId);

        AttendanceSession session = sessionRepo.findById(sessionId)
                .orElseThrow(() -> new StudentException("ATT_002",
                        "Attendance session not found with id: " + sessionId));

        AttendanceResponse response = mapToAttendanceResponse(mapToAttendanceRecordList(recordRepo.findBySession(session)), session);
        return response;
    }


    // ─────────────────────────────────────────────────────────────────────────
    // SUMMARY BY STUDENT
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<AttendanceSummaryResponse> getSummaryByStudent(String studentRegNo)
            throws StudentException {

        log.info("Fetching attendance summary for student: {}", studentRegNo);

        StudentEntity student = studentRepo.findByRegistrationNumber(studentRegNo)
                .orElseThrow(() -> new StudentException("-1",
                        "Student not found: " + studentRegNo));

        List<AttendanceRecord> allRecords = recordRepo.findByStudentRegistrationNumber(studentRegNo);

        if (allRecords.isEmpty()) {
            return Collections.emptyList();
        }

        // Group by subject
        Map<String, List<AttendanceRecord>> bySubject = allRecords.stream()
                .collect(Collectors.groupingBy(r ->
                        r.getSession().getSchedule().getSubject().getSubjectCode()));

        return bySubject.entrySet().stream().map(entry -> {
            List<AttendanceRecord> subjectRecords = entry.getValue();
            SubjectEntity subject = subjectRecords.get(0).getSession().getSchedule().getSubject();

            long total   = subjectRecords.size();
            long present = subjectRecords.stream().filter(r -> "PRESENT".equals(r.getStatus())).count();
            long absent  = subjectRecords.stream().filter(r -> "ABSENT".equals(r.getStatus())).count();
            long late    = subjectRecords.stream().filter(r -> "LATE".equals(r.getStatus())).count();
            double pct   = total > 0 ? ((double)(present + late) / total) * 100 : 0.0;

            return AttendanceSummaryResponse.builder()
                    .registrationNumber(studentRegNo)
                    .studentName(getFullName(student))
                    .subjectCode(subject.getSubjectCode())
                    .subjectName(subject.getSubjectName())
                    .totalSessions(total)
                    .present(present)
                    .absent(absent)
                    .late(late)
                    .attendancePercentage(Math.round(pct * 100.0) / 100.0)
                    .build();
        }).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SUMMARY BY CLASS + SUBJECT
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public List<AttendanceSummaryResponse> getSummaryByClassAndSubject(Long classId, Long subjectId)
            throws StudentException {

        log.info("Fetching summary for class: {}, subject: {}", classId, subjectId);

        List<AttendanceSession> sessions = sessionRepo.findByClassIdAndSubjectId(classId, subjectId);
        long totalSessions = sessions.size();

        if (totalSessions == 0) {
            return Collections.emptyList();
        }

        SubjectEntity subject = sessions.get(0).getSchedule().getSubject();
        Collection<StudentEntity> students = studentRepo.findByStudentClassId(classId);

        if (students.isEmpty()) {
            return Collections.emptyList();
        }

        return students.stream().map(student -> {
            List<AttendanceRecord> records = recordRepo
                    .findByStudentRegNoAndClassIdAndSubjectId(
                            student.getRegistrationNumber(), classId, subjectId);

            long present = records.stream().filter(r -> "PRESENT".equals(r.getStatus())).count();
            long absent  = records.stream().filter(r -> "ABSENT".equals(r.getStatus())).count();
            long late    = records.stream().filter(r -> "LATE".equals(r.getStatus())).count();
            double pct   = totalSessions > 0 ? ((double)(present + late) / totalSessions) * 100 : 0.0;

            return AttendanceSummaryResponse.builder()
                    .registrationNumber(student.getRegistrationNumber())
                    .studentName(getFullName(student))
                    .subjectCode(subject.getSubjectCode())
                    .subjectName(subject.getSubjectName())
                    .totalSessions(totalSessions)
                    .present(present)
                    .absent(absent)
                    .late(late)
                    .attendancePercentage(Math.round(pct * 100.0) / 100.0)
                    .build();
        }).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────────────────────────────────────

    private String getFullName(StudentEntity student) {
        StringBuilder name = new StringBuilder(student.getFirstName());
        if (student.getMiddleName() != null && !student.getMiddleName().isBlank()) {
            name.append(" ").append(student.getMiddleName());
        }
        name.append(" ").append(student.getLastName());
        return name.toString();
    }

    private List<AttendanceRecordResponse> mapToAttendanceRecordList(List<AttendanceRecord> records){
        List<AttendanceRecordResponse> list = new ArrayList<>();
        for(AttendanceRecord record:records){
            AttendanceRecordResponse response = AttendanceRecordResponse.builder()
                    .id(record.getId())
                    .sessionId(record.getSession().getId())
                    .status(record.getStatus())
                    .studentName(record.getStudent().getFirstName()+" "+(record.getStudent().getMiddleName().isEmpty()?"":record.getStudent().getMiddleName()+" ")+record.getStudent().getLastName())
                    .studentRegistrationNumber(record.getStudent().getRegistrationNumber())
                    .build();
            list.add(response);
        }
        return list;
    }

    private AttendanceResponse mapToAttendanceResponse(List<AttendanceRecordResponse> attendanceRecordResponses, AttendanceSession session) {
        return AttendanceResponse.builder()
                .markedBy(session.getMarkedBy().getName())
                .className(session.getSchedule().getClassEntity().getClassName())
                .sessionName(session.getSchedule().getSubject().getSubjectName())
                .records(attendanceRecordResponses)
                .build();
    }

}