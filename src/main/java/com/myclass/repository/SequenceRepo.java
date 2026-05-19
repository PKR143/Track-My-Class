package com.myclass.repository;

import com.myclass.entity.SequenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SequenceRepo extends JpaRepository<SequenceEntity, Long> {
    Optional<SequenceEntity> findBySeq(Long seq);
}
