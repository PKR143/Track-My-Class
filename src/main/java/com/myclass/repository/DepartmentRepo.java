package com.myclass.repository;

import com.myclass.entity.DepartmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepo extends JpaRepository<DepartmentEntity, Long> {
    Optional<DepartmentEntity> findByDepartmentCode(String code);
}
