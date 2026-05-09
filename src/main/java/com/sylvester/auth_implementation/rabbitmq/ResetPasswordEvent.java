package com.sylvester.auth_implementation.rabbitmq;

public record ResetPasswordEvent(
        String user, String name, String code
) {
}
