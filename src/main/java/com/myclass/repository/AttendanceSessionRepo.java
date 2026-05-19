package com.myclass.repository;

import com.myclass.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceSessionRepo extends JpaRepository<AttendanceSession, Long> {

    // Duplicate check — one session per schedule slot per date
    boolean existsByScheduleIdAndSessionDate(Long scheduleId, LocalDate sessionDate);

    // Find session by schedule slot and date (for update / view)
    Optional<AttendanceSession> findByScheduleIdAndSessionDate(Long scheduleId, LocalDate sessionDate);

    // All sessions for a specific class (via schedule)
    @Query("SELECT s FROM AttendanceSession s WHERE s.schedule.classEntity.id = :classId")
    List<AttendanceSession> findByClassId(@Param("classId") Long classId);

    // All sessions for a class + subject combination
    @Query("SELECT s FROM AttendanceSession s " +
            "WHERE s.schedule.classEntity.id = :classId " +
            "AND s.schedule.subject.id = :subjectId")
    List<AttendanceSession> findByClassIdAndSubjectId(
            @Param("classId") Long classId,
            @Param("subjectId") Long subjectId);

    // All sessions for a specific schedule slot (history of a period)
    List<AttendanceSession> findByScheduleId(Long scheduleId);

    // All sessions marked by a teacher
    List<AttendanceSession> findByMarkedByRegistrationNumber(String teacherRegNo);

    // Sessions for a class on a specific date (daily report)
    @Query("SELECT s FROM AttendanceSession s " +
            "WHERE s.schedule.classEntity.id = :classId " +
            "AND s.sessionDate = :date")
    List<AttendanceSession> findByClassIdAndDate(
            @Param("classId") Long classId,
            @Param("date") LocalDate date);
}