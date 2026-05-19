package com.myclass.service;

import com.myclass.dto.ClassRequest;
import com.myclass.dto.ClassResponse;
import com.myclass.dto.ClassScheduleRequest;
import com.myclass.dto.ClassScheduleResponse;
import com.myclass.entity.ClassEntity;
import com.myclass.entity.ClassScheduleEntity;
import com.myclass.entity.CourseEntity;
import com.myclass.entity.SubjectEntity;
import com.myclass.entity.TeacherEntity;
import com.myclass.exception.StudentException;
import com.myclass.repository.ClassRepo;
import com.myclass.repository.ClassScheduleRepo;
import com.myclass.repository.CourseRepo;
import com.myclass.repository.SubjectRepository;
import com.myclass.repository.TeacherRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ClassServiceImpl implements ClassService {

    @Autowired
    private ClassRepo classRepo;

    @Autowired
    private ClassScheduleRepo scheduleRepo;

    @Autowired
    private CourseRepo courseRepo;

    @Autowired
    private SubjectRepository subjectRepo;

    @Autowired
    private TeacherRepo teacherRepo;



    @Override
    @Transactional
    public ClassResponse createClass(ClassRequest request) throws StudentException {

        log.info("Create class request received: {}", request);

        // Validate course
        CourseEntity course = courseRepo.findByCourseCode(request.getCourseCode())
                .orElseThrow(() -> new StudentException("CLS_001", "Course not found with code: " + request.getCourseCode()));

        if (!course.getIsActive()) {
            throw new StudentException("CLS_002", "Cannot create class for an inactive course: " + request.getCourseCode());
        }

        // Validate semester against course duration
        if (request.getSemester() > course.getDurationSemesters()) {
            throw new StudentException("CLS_003",
                    "Semester " + request.getSemester() + " exceeds the course duration of "
                            + course.getDurationSemesters() + " semesters.");
        }

        // Prevent duplicate — same class name + section + semester + academic year
        boolean exists = classRepo.existsByClassNameAndSectionAndSemesterAndAcademicYear(
                request.getClassName(), request.getSection(),
                request.getSemester(), request.getAcademicYear());

        if (exists) {
            throw new StudentException("CLS_004",
                    "Class '" + request.getClassName() + "' section '" + request.getSection()
                            + "' for semester " + request.getSemester()
                            + " in academic year " + request.getAcademicYear() + " already exists.");
        }

        ClassEntity entity = ClassEntity.builder()
                .className(request.getClassName())
                .section(request.getSection())
                .semester(request.getSemester())
                .year(request.getYear())
                .academicYear(request.getAcademicYear())
                .course(course)
                .maxStudents(request.getMaxStudents())
                .createdAt(LocalDate.now())
                .roomNo(request.getRoomNo())
                .isActive(true)
                .build();

        ClassEntity saved = classRepo.save(entity);
        log.info("Class created successfully with id: {}", saved.getId());

        return mapToClassResponse(saved);
    }

    @Override
    public ClassResponse getClassById(Long id) throws StudentException {

        log.info("Fetching class by id: {}", id);

        ClassEntity entity = classRepo.findById(id)
                .orElseThrow(() -> new StudentException("CLS_005", "Class not found with id: " + id));

        return mapToClassResponse(entity);
    }

    @Override
    public List<ClassResponse> getAllClasses() throws StudentException {

        log.info("Fetching all active classes");

        return classRepo.findByIsActiveTrue()
                .stream()
                .map(this::mapToClassResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassResponse> getClassesByCourse(String courseCode) throws StudentException {

        log.info("Fetching classes for course: {}", courseCode);

        CourseEntity course = courseRepo.findByCourseCode(courseCode)
                .orElseThrow(() -> new StudentException("CLS_001", "Course not found with code: " + courseCode));

        return classRepo.findByCourseAndIsActiveTrue(course)
                .stream()
                .map(this::mapToClassResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassResponse> getClassesBySemester(Integer semester) throws StudentException {

        log.info("Fetching classes for semester: {}", semester);

        return classRepo.findBySemesterAndIsActiveTrue(semester)
                .stream()
                .map(this::mapToClassResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ClassResponse updateClass(Long id, ClassRequest request) throws StudentException {

        log.info("Update class request received for id: {}", id);

        ClassEntity entity = classRepo.findById(id)
                .orElseThrow(() -> new StudentException("CLS_005", "Class not found with id: " + id));

        CourseEntity course = courseRepo.findByCourseCode(request.getCourseCode())
                .orElseThrow(() -> new StudentException("CLS_001", "Course not found with code: " + request.getCourseCode()));

        if (request.getSemester() > course.getDurationSemesters()) {
            throw new StudentException("CLS_003",
                    "Semester " + request.getSemester() + " exceeds the course duration of "
                            + course.getDurationSemesters() + " semesters.");
        }

        entity.setClassName(request.getClassName());
        entity.setSection(request.getSection());
        entity.setSemester(request.getSemester());
        entity.setYear(request.getYear());
        entity.setAcademicYear(request.getAcademicYear());
        entity.setCourse(course);
        entity.setMaxStudents(request.getMaxStudents());

        ClassEntity updated = classRepo.save(entity);
        log.info("Class updated successfully: {}", updated.getId());

        return mapToClassResponse(updated);
    }

    @Override
    @Transactional
    public void deleteClass(Long id) throws StudentException {

        log.info("Delete class request for id: {}", id);

        ClassEntity entity = classRepo.findById(id)
                .orElseThrow(() -> new StudentException("CLS_005", "Class not found with id: " + id));

        // Check if any schedule slots exist — warn but still soft-delete
        List<ClassScheduleEntity> schedules = scheduleRepo.findByClassEntityId(id);
        if (!schedules.isEmpty()) {
            log.warn("Class id {} has {} schedule slot(s). Deactivating all slots along with the class.", id, schedules.size());
            schedules.forEach(s -> s.setIsActive(false));
            scheduleRepo.saveAll(schedules);
        }

        entity.setIsActive(false);
        classRepo.save(entity);
        log.info("Class soft-deleted successfully: {}", id);
    }



    @Override
    @Transactional
    public ClassScheduleResponse addSchedule(ClassScheduleRequest request) throws StudentException {

        log.info("Add schedule request received for class: {}, subject: {}, day: {}",
                request.getClassId(), request.getSubjectCode(), request.getDayOfWeek());

        // Validate class
        ClassEntity classEntity = classRepo.findById(request.getClassId())
                .orElseThrow(() -> new StudentException("CLS_005", "Class not found with id: " + request.getClassId()));

        if (!classEntity.getIsActive()) {
            throw new StudentException("CLS_006", "Cannot add schedule to an inactive class.");
        }

        // Validate subject
        SubjectEntity subject = subjectRepo.findBySubjectCode(request.getSubjectCode())
                .orElseThrow(() -> new StudentException("SCH_003", "Subject not found with id: " + request.getSubjectCode()));

        // Validate subject belongs to the same semester as the class
        if (!subject.getSemester().equals(classEntity.getSemester())) {
            throw new StudentException("SCH_002",
                    "Subject semester (" + subject.getSemester() + ") does not match class semester ("
                            + classEntity.getSemester() + ").");
        }

        // Validate teacher
        TeacherEntity teacher = teacherRepo.findByRegistrationNumber(request.getTeacherRegistrationNumber())
                .orElseThrow(() -> new StudentException("SCH_004",
                        "Teacher not found with registration number: " + request.getTeacherRegistrationNumber()));

        if (!teacher.getIsActive()) {
            throw new StudentException("SCH_005", "Cannot assign an inactive teacher to a schedule slot.");
        }

        // Check for schedule conflict — same class + subject + day already exists
        boolean slotExists = scheduleRepo.existsByClassEntityIdAndSubjectIdAndDayOfWeek(
                request.getClassId(), subject.getId(), request.getDayOfWeek().toUpperCase());

        if (slotExists) {
            throw new StudentException("SCH_001",
                    "Schedule conflict: A slot for this class and subject already exists on "
                            + request.getDayOfWeek() + ".");
        }

        // Check teacher conflict — same teacher already has a class at overlapping time on same day
        boolean teacherConflict = scheduleRepo.existsByTeacherIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThan(
                teacher.getId(),
                request.getDayOfWeek().toUpperCase(),
                request.getEndTime(),
                request.getStartTime());

        if (teacherConflict) {
            throw new StudentException("SCH_006",
                    "Teacher " + request.getTeacherRegistrationNumber()
                            + " already has a class scheduled during this time slot on " + request.getDayOfWeek() + ".");
        }

        ClassScheduleEntity schedule = ClassScheduleEntity.builder()
                .classEntity(classEntity)
                .subject(subject)
                .teacher(teacher)
                .dayOfWeek(request.getDayOfWeek().toUpperCase())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .roomNumber(request.getRoomNumber())
                .isActive(true)
                .build();

        ClassScheduleEntity saved = scheduleRepo.save(schedule);
        log.info("Schedule slot created successfully with id: {}", saved.getId());

        return mapToScheduleResponse(saved);
    }

    @Override
    public List<ClassScheduleResponse> getScheduleByClass(Long classId) throws StudentException {

        log.info("Fetching schedule for class id: {}", classId);

        classRepo.findById(classId)
                .orElseThrow(() -> new StudentException("CLS_005", "Class not found with id: " + classId));

        return scheduleRepo.findByClassEntityIdAndIsActiveTrue(classId)
                .stream()
                .map(this::mapToScheduleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClassScheduleResponse> getScheduleByTeacher(String teacherRegNo) throws StudentException {

        log.info("Fetching schedule for teacher: {}", teacherRegNo);

        teacherRepo.findByRegistrationNumber(teacherRegNo)
                .orElseThrow(() -> new StudentException("SCH_004",
                        "Teacher not found with registration number: " + teacherRegNo));

        return scheduleRepo.findByTeacherRegistrationNumberAndIsActiveTrue(teacherRegNo)
                .stream()
                .map(this::mapToScheduleResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ClassScheduleResponse updateSchedule(Long scheduleId, ClassScheduleRequest request) throws StudentException {

        log.info("Update schedule request for id: {}", scheduleId);

        ClassScheduleEntity schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new StudentException("SCH_007", "Schedule slot not found with id: " + scheduleId));

        // Validate and update subject if changed
        SubjectEntity subject = subjectRepo.findBySubjectCode(request.getSubjectCode())
                .orElseThrow(() -> new StudentException("SCH_003", "Subject not found with id: " + request.getSubjectCode()));

        // Validate and update teacher if changed
        TeacherEntity teacher = teacherRepo.findByRegistrationNumber(request.getTeacherRegistrationNumber())
                .orElseThrow(() -> new StudentException("SCH_004",
                        "Teacher not found with registration number: " + request.getTeacherRegistrationNumber()));

        if (!teacher.getIsActive()) {
            throw new StudentException("SCH_005", "Cannot assign an inactive teacher.");
        }

        // Teacher conflict check — exclude current schedule slot from check
        boolean teacherConflict = scheduleRepo.existsByTeacherIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThanAndIdNot(
                teacher.getId(),
                request.getDayOfWeek().toUpperCase(),
                request.getEndTime(),
                request.getStartTime(),
                scheduleId);

        if (teacherConflict) {
            throw new StudentException("SCH_006",
                    "Teacher " + request.getTeacherRegistrationNumber()
                            + " already has a class during this time slot on " + request.getDayOfWeek() + ".");
        }

        schedule.setSubject(subject);
        schedule.setTeacher(teacher);
        schedule.setDayOfWeek(request.getDayOfWeek().toUpperCase());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setRoomNumber(request.getRoomNumber());

        ClassScheduleEntity updated = scheduleRepo.save(schedule);
        log.info("Schedule updated successfully: {}", updated.getId());

        return mapToScheduleResponse(updated);
    }

    @Override
    @Transactional
    public void deleteSchedule(Long scheduleId) throws StudentException {

        log.info("Delete schedule request for id: {}", scheduleId);

        ClassScheduleEntity schedule = scheduleRepo.findById(scheduleId)
                .orElseThrow(() -> new StudentException("SCH_007", "Schedule slot not found with id: " + scheduleId));

        schedule.setIsActive(false);
        scheduleRepo.save(schedule);
        log.info("Schedule slot soft-deleted: {}", scheduleId);
    }


    private ClassResponse mapToClassResponse(ClassEntity entity) {
        return ClassResponse.builder()
                .id(entity.getId())
                .className(entity.getClassName())
                .section(entity.getSection())
                .semester(entity.getSemester())
                .year(entity.getYear())
                .academicYear(entity.getAcademicYear())
                .courseCode(entity.getCourse().getCourseCode())
                .courseName(entity.getCourse().getCourseName())
                .maxStudents(entity.getMaxStudents())
                .isActive(entity.getIsActive())
                .build();
    }

    private ClassScheduleResponse mapToScheduleResponse(ClassScheduleEntity entity) {
        return ClassScheduleResponse.builder()
                .id(entity.getId())
                .classId(entity.getClassEntity().getId())
                .className(entity.getClassEntity().getClassName())
                .section(entity.getClassEntity().getSection())
                .subjectId(entity.getSubject().getId())
                .subjectCode(entity.getSubject().getSubjectCode())
                .subjectName(entity.getSubject().getSubjectName())
                .teacherRegistrationNumber(entity.getTeacher().getRegistrationNumber())
                .teacherName(entity.getTeacher().getName())
                .dayOfWeek(entity.getDayOfWeek())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .roomNumber(entity.getRoomNumber())
                .isActive(entity.getIsActive())
                .build();
    }
}