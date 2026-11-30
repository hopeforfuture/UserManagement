package com.src.code.service.email;

public interface EmailService {

    void sendVerificationEmail(
            String recipient,
            String userName,
            String verificationUrl
    );
}