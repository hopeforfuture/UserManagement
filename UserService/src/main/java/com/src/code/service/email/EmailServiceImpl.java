
package com.src.code.service.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.src.code.exception.user.UserOperationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendVerificationEmail(
            String recipient,
            String userName,
            String verificationUrl) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(fromEmail);
            message.setTo(recipient);

            message.setSubject("Verify Your Email Address");

            message.setText(
                    "Hello " + userName + ",\n\n" +
                            "Thank you for registering.\n\n" +
                            "Please click the following link to verify your email:\n\n" +
                            verificationUrl + "\n\n" +
                            "This verification link will expire in 30 minutes.\n\n" +
                            "If you did not register, please ignore this email."
            );

            mailSender.send(message);

        } catch (MailException ex) {

            throw new UserOperationException(
                    "Unable to send verification email",
                    ex
            );
        }
    }
}
