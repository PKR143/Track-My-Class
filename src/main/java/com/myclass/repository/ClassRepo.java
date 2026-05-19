package com.myclass.repository;

import com.myclass.entity.ClassEntity;
import com.myclass.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRepo extends JpaRepository<ClassEntity, Long> {

    // All active classes
    List<ClassEntity> findByIsActiveTrue();

    // All active classes for a course
    List<ClassEntity> findByCourseAndIsActiveTrue(CourseEntity course);

    // All active classes for a semester
    List<ClassEntity> findBySemesterAndIsActiveTrue(Integer semester);

    // Duplicate check on create
    boolean existsByClassNameAndSectionAndSemesterAndAcademicYear(
            String className, String section, Integer semester, String academicYear);
}
