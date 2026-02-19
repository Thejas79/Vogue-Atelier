package com.vogue.vogueatelier.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vogue.vogueatelier.model.PasswordResetOtp;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {
    Optional<PasswordResetOtp> findByEmailAndUsedFalse(String email);
}