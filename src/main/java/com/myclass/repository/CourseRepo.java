package com.myclass.repository;

import com.myclass.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepo extends JpaRepository<CourseEntity, Long> {
    Optional<CourseEntity> findByCourseCode(String code);
}
