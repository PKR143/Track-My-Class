package com.myclass.repository;


import com.myclass.entity.CourseEntity;
import com.myclass.entity.StudentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepo extends JpaRepository<StudentEntity, Long> {
    List<StudentEntity> findByStudentClassId(Long classId);
    Optional<StudentEntity> findByRegistrationNumber(String number);
    Page<StudentEntity> findAllByIsActiveTrue(Pageable pageable);
    Page<StudentEntity> findAllByIsActiveFalse(Pageable pageable);
    Page<StudentEntity> findAllByCourseAndIsActiveTrue(CourseEntity course, Pageable pageable);
    Boolean existsByEmail(String email);

}
