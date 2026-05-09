package com.sylvester.auth_implementation.rabbitmq;

public record UserCreatedEvent(
        String id,
        String name,
        String email,
        String code
) {
}
