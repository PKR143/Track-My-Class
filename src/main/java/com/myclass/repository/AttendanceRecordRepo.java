package com.myclass.repository;

import com.myclass.entity.AttendanceRecord;
import com.myclass.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepo extends JpaRepository<AttendanceRecord, Long> {

    // All records for a session
    List<AttendanceRecord> findBySession(AttendanceSession session);

    // All records for a student across all sessions
    List<AttendanceRecord> findByStudentRegistrationNumber(String registrationNumber);

    // All records for a student in a specific subject
    @Query("SELECT ar FROM AttendanceRecord ar " +
            "WHERE ar.student.registrationNumber = :regNo " +
            "AND ar.session.schedule.subject.id = :subjectId")
    List<AttendanceRecord> findByStudentRegNoAndSubjectId(
            @Param("regNo") String regNo,
            @Param("subjectId") Long subjectId);

    // All records for a student in a specific class + subject
    @Query("SELECT ar FROM AttendanceRecord ar " +
            "WHERE ar.student.registrationNumber = :regNo " +
            "AND ar.session.schedule.classEntity.id = :classId " +
            "AND ar.session.schedule.subject.id = :subjectId")
    List<AttendanceRecord> findByStudentRegNoAndClassIdAndSubjectId(
            @Param("regNo") String regNo,
            @Param("classId") Long classId,
            @Param("subjectId") Long subjectId);

    // For updating a specific student's record in a session
    @Query("SELECT ar FROM AttendanceRecord ar " +
            "WHERE ar.session.id = :sessionId " +
            "AND ar.student.registrationNumber = :regNo")
    Optional<AttendanceRecord> findBySessionIdAndStudentRegNo(
            @Param("sessionId") Long sessionId,
            @Param("regNo") String regNo);
}