package com.sylvester.auth_implementation.controller;


import com.sylvester.auth_implementation.dto.*;
import com.sylvester.auth_implementation.service.AuthService;
import com.sylvester.auth_implementation.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(
        name = "Authentication Service Controller",
        description = "Exposes REST APIs for authService"
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    @Operation(
            summary = "Save user REST API",
            description = "Saves user object in the database"
    )
    @PostMapping("/public/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRequest userRequest) {
        authService.save(userRequest);
        Map<String, String> map = new HashMap<>();
        map.put("message", "User registered successfully");
        return new ResponseEntity<>(map, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Login REST API",
            description = "Login user and generate token"
    )
    @PostMapping("/public/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok().body(authService.login(loginRequest));
    }



    @Operation(
            summary = "Get user REST API",
            description = "Getting the authenticated user details"
    )
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/users/me")
    public ResponseEntity<?> getCurrentUser() {
        return authService.getUser();
    }

    @Operation(
            summary = "Refresh REST API",
            description = "Refresh existing token and generate a new access token"
    )
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }
    @Operation(
            summary = "Verify user REST API",
            description = "Verifies user object in the database with a code sent to the user email"
    )
    @PostMapping("/public/verify")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request);
        return ResponseEntity.ok("Email Verified");
    }

    @Operation(
            summary = "Resend verification email REST API",
            description = "Send user a new code for verification"
    )
    @PostMapping("/public/resend")
    public ResponseEntity<?> resendVerificationEmail(@RequestBody RequestWithJustEmail request) {
        authService.resendVerificationCode(request);
        return ResponseEntity.ok("Email Verification Sent");
    }


    @Operation(
            summary = "Forgot password REST API",
            description = "Send user a code for updating password"
    )
    @PostMapping("/public/forgot-password")
    public ResponseEntity<?> sendResetPasswordEmail(@RequestBody RequestWithJustEmail request) {
        authService.resetPassword(request);
        return ResponseEntity.ok("Reset Password Email Sent");
    }

    @Operation(
            summary = "Reset user password REST API",
            description = "For updating user password in the database"
    )
    @PutMapping("/public/reset-password")
    public ResponseEntity<?> updatePassword(@RequestBody UpdatePasswordRequest request) {
        authService.updatePassword(request);
        return ResponseEntity.ok("password updated");
    }


    @Operation(
            summary = "Logout REST API",
            description = "For logging out user from the app"
    )
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authService.logout();
        return ResponseEntity.ok("Logout Successful");
    }







}
