package com.vogue.vogueatelier.controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.vogue.vogueatelier.model.PasswordResetOtp;
import com.vogue.vogueatelier.repository.PasswordResetOtpRepository;

@Service
public class OtpService {

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @Autowired
    private JavaMailSender mailSender;

    public void generateAndSendOtp(String email) {
        otpRepository.findByEmailAndUsedFalse(email)
                .ifPresent(otpRepository::delete);

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        PasswordResetOtp otpEntity = new PasswordResetOtp();
        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpEntity.setUsed(false);
        otpRepository.save(otpEntity);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("developerthejas@gmail.com");
        message.setTo(email);
        message.setSubject("Password Reset OTP - Vogue Atelier");
        message.setText("Your OTP is: " + otp + "\n\nValid for 5 minutes. Do not share.");
        mailSender.send(message);
    }

    public boolean verifyOtp(String email, String otp) {
        Optional<PasswordResetOtp> record = otpRepository.findByEmailAndUsedFalse(email);
        if (record.isEmpty()) return false;

        PasswordResetOtp otpEntity = record.get();
        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) return false;
        if (!otpEntity.getOtp().equals(otp)) return false;

        otpEntity.setUsed(true);
        otpRepository.save(otpEntity);
        return true;
    }
}