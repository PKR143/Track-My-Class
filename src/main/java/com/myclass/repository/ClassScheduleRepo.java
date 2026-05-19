package com.myclass.repository;

import com.myclass.entity.ClassScheduleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface ClassScheduleRepo extends JpaRepository<ClassScheduleEntity, Long> {

    // All active slots for a class (timetable view)
    List<ClassScheduleEntity> findByClassEntityIdAndIsActiveTrue(Long classId);

    // All slots for a class regardless of active status
    List<ClassScheduleEntity> findByClassEntityId(Long classId);

    // All active slots for a teacher — used for timetable view
    List<ClassScheduleEntity> findByTeacherRegistrationNumberAndIsActiveTrue(String teacherRegNo);

    // Today's active slots for a teacher — used in /today-schedule endpoint
    List<ClassScheduleEntity> findByTeacherRegistrationNumberAndDayOfWeekAndIsActiveTrue(
            String teacherRegNo, String dayOfWeek);

    // All active slots for a specific day (admin view)
    List<ClassScheduleEntity> findByDayOfWeekAndIsActiveTrue(String dayOfWeek);

    // Conflict check — same class + subject + day already scheduled
    boolean existsByClassEntityIdAndSubjectIdAndDayOfWeek(
            Long classId, Long subjectId, String dayOfWeek);

    // Teacher conflict — overlapping time on same day
    boolean existsByTeacherIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThan(
            Long teacherId, String dayOfWeek, LocalTime endTime, LocalTime startTime);

    // Teacher conflict for UPDATE — excludes the current slot
    boolean existsByTeacherIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
            Long teacherId, String dayOfWeek, LocalTime endTime, LocalTime startTime, Long excludeId);
}
