package com.sylvester.auth_implementation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class EmailService {

    @Value("${spring.mail.username}")
    private String sender;

    private final JavaMailSender mailSender;

    @Async
    public void sendEmail(String to, String user, String code) throws IOException {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(to);
        message.setSubject("Email Verification Code");
        message.setText("Dear "+user+"\nVerify your account with code attached to this email.\nVerification Code: "+code
                +"\nThe code expired in 15 minutes.");
        mailSender.send(message);
    }

    @Async
    public void resetPasswordEmail(String to, String user, String code) throws IOException {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(to);
        message.setSubject("Reset Password Email");
        message.setText("Dear "+user+"\nTo reset your account password, Use the code attached to this email.\nReset Password Code: "+code);
    }

}


