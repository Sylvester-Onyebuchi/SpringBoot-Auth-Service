package com.sylvester.auth_implementation.rabbitmq;

import com.sylvester.auth_implementation.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class Consumer {

    private final EmailService emailService;

    @RabbitListener(queues = "${rabbitmq.user.name}")
    public void receiveMessage(UserCreatedEvent event) throws IOException {

        emailService.sendEmail(event.email(),event.name(), event.code());

    }

    @RabbitListener(queues = "${rabbitmq.resetPassword.name}")
    public void resetPassword(ResetPasswordEvent event) throws IOException {
        emailService.resetPasswordEmail(event.user(), event.name(),event.code());
    }
}
