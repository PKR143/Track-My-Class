package com.myclass.repository;

import com.myclass.entity.CourseEntity;
import com.myclass.entity.SubjectEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<SubjectEntity,Long>{
    Optional<SubjectEntity> findBySubjectCode(String subCode);
    List<SubjectEntity> findBySemesterAndCourse(Integer semester, CourseEntity course, Pageable pageable);
}
