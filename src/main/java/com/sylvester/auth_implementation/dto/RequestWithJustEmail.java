package com.sylvester.auth_implementation.dto;

import jakarta.validation.constraints.NotBlank;

public record RequestWithJustEmail(@NotBlank(message = "Email is required") String email) {
}
