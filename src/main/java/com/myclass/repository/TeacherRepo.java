package com.myclass.repository;

import com.myclass.entity.TeacherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepo extends JpaRepository<TeacherEntity, Long> {
    Optional<TeacherEntity> findByRegistrationNumber(String number);
}
