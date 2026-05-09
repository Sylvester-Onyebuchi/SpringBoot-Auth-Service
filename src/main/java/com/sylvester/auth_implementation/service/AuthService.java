package com.sylvester.auth_implementation.service;

import com.sylvester.auth_implementation.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

public interface AuthService {

    void save(UserRequest userRequest);


    void verifyEmail(VerifyEmailRequest request);


    void resendVerificationCode(RequestWithJustEmail request);

    Map<String, Object> login(LoginRequest loginRequest);

    ResponseEntity<?> refreshToken(String refreshToken);

    void logout();

    void updateRoleTOAdmin(RequestWithJustEmail request);

    void updateRoleToManager(RequestWithJustEmail request);

    @Transactional
    void resetPassword(RequestWithJustEmail request);

    @Transactional
    void updatePassword(UpdatePasswordRequest request);

    ResponseEntity<?> getUser();

    Map<String, Object> userEmail(String email);
}
