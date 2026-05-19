package com.myclass.repository;

import com.myclass.entity.ModuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModuleRepo extends JpaRepository<ModuleEntity, Long> {
    Optional<ModuleEntity> findByModuleNumberAndSubjectCode(Integer moduleNumber, String subjectCode);

    @Query("SELECT m FROM ModuleEntity m WHERE m.subjectCode = :subjectCode")
    List<ModuleEntity> fetchBySubjectCode(@Param("subjectCode") String subjectCode);

//    List<ModuleEntity> findBySubjectCode(String subjectCode);
}
