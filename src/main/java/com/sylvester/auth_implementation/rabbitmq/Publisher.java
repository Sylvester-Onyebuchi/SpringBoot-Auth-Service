package com.sylvester.auth_implementation.rabbitmq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class Publisher {

    private final RabbitTemplate rabbitTemplate;
    @Value("${rabbitmq.user.exchange}")
    private String exchange;
    @Value("${rabbitmq.user.routingKey}")
    private String routingKey;

    @Value("${rabbitmq.resetPassword.exchange}")
    private String resetExchange;
    @Value("${rabbitmq.resetPassword.routing_key}")
    private String resetRoutingKey;


    public void publishUserCreatedEvent(UserCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                exchange,
                routingKey,
                event
        );
    }

    public void publishResetPasswordEvent(ResetPasswordEvent event) {
        rabbitTemplate.convertAndSend(
                resetExchange,
                resetRoutingKey,
                event
        );
    }
}
