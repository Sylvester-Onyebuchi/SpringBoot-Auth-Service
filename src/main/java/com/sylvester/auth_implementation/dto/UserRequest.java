package com.sylvester.auth_implementation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

    @NotBlank(message = "Firstname is required")
    @Size(min = 3, message = "It must be at least 3 characters long")
    private String firstName;
    @NotBlank(message = "Lastname is required")
    @Size(min = 3, message = "It must be at least 3 characters long")
    private String lastName;
    @NotBlank(message = "Email is required")
    @Email(message = "Must be correct email format")
    private String email;
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
}
