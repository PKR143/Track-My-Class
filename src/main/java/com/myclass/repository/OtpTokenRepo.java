package com.myclass.repository;


import com.myclass.entity.OtpToken;
import com.myclass.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepo extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findTopByUserAndUsedFalse(UserEntity user);
}
