package com.sylvester.auth_implementation.service;


import com.sylvester.auth_implementation.config.CustomUserDetails;
import com.sylvester.auth_implementation.config.CustomUserDetailsService;
import com.sylvester.auth_implementation.dto.*;
import com.sylvester.auth_implementation.entity.Role;
import com.sylvester.auth_implementation.entity.Roles;
import com.sylvester.auth_implementation.entity.UserEntity;
import com.sylvester.auth_implementation.exception.AlreadyExistException;
import com.sylvester.auth_implementation.exception.CodeExpiredException;
import com.sylvester.auth_implementation.exception.NotFoundException;
import com.sylvester.auth_implementation.jwt.JwtService;
import com.sylvester.auth_implementation.rabbitmq.ResetPasswordEvent;
import com.sylvester.auth_implementation.rabbitmq.UserCreatedEvent;
import com.sylvester.auth_implementation.rabbitmq.Publisher;
import com.sylvester.auth_implementation.repository.RoleRepository;
import com.sylvester.auth_implementation.repository.TokenRepository;
import com.sylvester.auth_implementation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final TokenRepository tokenRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;
    private final Publisher publisher;


    @Transactional
    @Async
    @Override
    public void save(UserRequest userRequest) {

        if (userRepository.findByEmail(userRequest.getEmail()).isPresent()) {
            log.info("User with email {} already exists", userRequest.getEmail());
            throw new AlreadyExistException("Email Already Exist. Try a different one");
        }
        String roleName = String.valueOf(Roles.USER);
        Role role = roleRepository.findByRoleName(roleName).orElseThrow(
                () -> new NotFoundException("Role Not Found")
        );
        SecureRandom random = new SecureRandom();
        int num = random.nextInt(1000000);
        String code = String.format("%06d", num);
        var newUser = UserEntity.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .roles(Set.of(role))
                .enabled(false)
                .verificationCode(code)
                .codeExpiration(Instant.now().plus(15, ChronoUnit.MINUTES))
                .build();
        var savedUser = userRepository.save(newUser);
        log.info("User saved successfully in the Database {}", savedUser);

       UserCreatedEvent userCreatedEvent = new UserCreatedEvent(
               savedUser.getId(),
               savedUser.getFirstName(),
               savedUser.getEmail(),
               savedUser.getVerificationCode()
       );

       publisher.publishUserCreatedEvent(userCreatedEvent);


    }

    @Transactional
    @Override
    @Async
    public void verifyEmail(VerifyEmailRequest request) {
        UserEntity user = userRepository
                .findByVerificationCode(request.code())
                .orElseThrow(() -> new NotFoundException("Verification code not found"));


        if (user.getCodeExpiration().isBefore(Instant.now())) {
            throw new CodeExpiredException("Verification code has expired");
        }

        if (!Objects.equals(request.code(), user.getVerificationCode())) {
            throw new RuntimeException("Verification code is invalid");
        }

        user.setEnabled(true);
        user.setVerificationCode(null);
        user.setCodeExpiration(null);
        userRepository.save(user);

        log.info("Email verified successfully for {}", user.getEmail());
    }

    @Transactional
    @Override
    @Async
    public void resendVerificationCode(RequestWithJustEmail request) {
        UserEntity user = userRepository.findByEmail(request.email()).orElseThrow(
                () -> new NotFoundException("User with email " + request.email() + " not found")
        );
        if (user.isEnabled()) {
            throw new AlreadyExistException("User with email " + request.email() + " already verified");
        }

        SecureRandom random = new SecureRandom();
        int num = random.nextInt(1000000);
        String code   = String.format("%06d", num);

        user.setVerificationCode(code);
        user.setCodeExpiration(Instant.now().plus(15, ChronoUnit.MINUTES));
        UserEntity newCode = userRepository.save(user);
        try {
            emailService.sendEmail(newCode.getEmail(), newCode.getFirstName(), newCode.getVerificationCode());
            log.info("User resend successfully to {}", user.getEmail());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }




    }

    @Transactional
    @Override
    public Map<String, Object> login(LoginRequest loginRequest) {


        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        assert userDetails != null;
        if (!userDetails.isEnabled()){
            throw new DisabledException("User is not enabled");
        }


        String accessToken =  jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        tokenRepository.removeAllTokens(userDetails.getUsername());
        tokenRepository.storeTokens(
                userDetails.getUsername(), accessToken,refreshToken
        );

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        return response;

    }

    @Override
    public ResponseEntity<?> refreshToken(String refreshToken) {
        if (!jwtService.validateToken(refreshToken)) {
            return ResponseEntity.badRequest().body("Invalid refresh token");


        }
        if (tokenRepository.isRefreshTokenBlacklisted(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("Error: ", "Refresh token is blacklisted"));
        }

        String username = jwtService.getUsernameFromToken(refreshToken);
        String storedRefreshToken = tokenRepository.getRefreshToken(username);
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("ERROR: Invalid refresh token");
        }

        CustomUserDetails userDetails = (CustomUserDetails) customUserDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        String newAccessToken = jwtService.generateToken(userDetails);
        tokenRepository.removeAccessToken(username);
        tokenRepository.storeTokens(userDetails.getUsername(), newAccessToken, refreshToken);
        Map<String, Object> body = new HashMap<>();
        body.put("accessToken", newAccessToken);
        body.put("refreshToken", refreshToken);
        body.put("username", userDetails.getAuthorities());
        return ResponseEntity.ok(body);
    }

    @Override
    public void logout() {

        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        assert userDetails != null;
        tokenRepository.removeAllTokens(userDetails.getUsername());

    }

    @Transactional
    @Override
    public void updateRoleTOAdmin(RequestWithJustEmail request) {
        UserEntity user = userRepository.findByEmail(request.email()).orElseThrow(
                () -> new NotFoundException("User with email " +request.email() + " not found")
        );
        Role role = roleRepository.findByRoleName("ADMIN").orElseThrow(
                () -> new NotFoundException("Role not found")
        );
        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void updateRoleToManager(RequestWithJustEmail request) {
        UserEntity user = userRepository.findByEmail(request.email()).orElseThrow(
                () -> new NotFoundException("User with email " + request.email() + " not found")
        );
        Role role = roleRepository.findByRoleName("MANAGER").orElseThrow(
                () -> new NotFoundException("Role not found")
        );
        user.getRoles().add(role);
        userRepository.save(user);
    }



    @Transactional
    @Override
    @Async
    public void resetPassword(RequestWithJustEmail request) {
        UserEntity user = userRepository.findByEmail(request.email()).orElseThrow(
                () -> new NotFoundException("User with email " + request.email() + " not found")
        );

        String token = UUID.randomUUID().toString();
        Instant now = Instant.now();

        user.setResetPasswordToken(token);
        user.setResetPasswordExpiration(now.plus(60, ChronoUnit.MINUTES));
        var saved = userRepository.save(user);
        log.info("Successfully saved user with id "+saved.getId());

        ResetPasswordEvent event = new ResetPasswordEvent(saved.getEmail(), saved.getFirstName(), saved.getResetPasswordToken());
        publisher.publishResetPasswordEvent(event);
        log.info("Successfully published this event");

    }


    @Transactional
    @Override
    public void updatePassword(UpdatePasswordRequest request) {

        UserEntity user = userRepository
                .findByResetPasswordToken(request.token())
                .orElseThrow(() -> new NotFoundException("token not found"));

        if (!user.getResetPasswordToken().equals(request.token())){
            throw new CodeExpiredException("token expired");
        }
        if (user.getResetPasswordExpiration().isBefore(Instant.now())) {
            throw new CodeExpiredException("Token expired");
        }

        user.setPassword(passwordEncoder.encode(request.password()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiration(null);

        log.info("Password updated for user {}", user.getEmail());
    }

    @Override
    public ResponseEntity<?> getUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userDetails.getId());
        body.put("Firstname", userDetails.firstName());
        body.put("Lastname", userDetails.lastName());
        body.put("username", userDetails.getUsername());
        body.put("Enabled", userDetails.isEnabled());
        body.put("Roles", userDetails.getAuthorities());
        return ResponseEntity.ok(body);
    }

    @Override
    public Map<String, Object> userEmail(String email){
        UserEntity user = userRepository.findByEmail(email).orElseThrow(
                () -> new NotFoundException("User with email " + email + " not found")
        );
        log.info("Email {} found", user.getEmail());
        Map<String, Object> body = new HashMap<>();
        body.put("email", user.getEmail());
        body.put("firstName", user.getFirstName());
        body.put("lastName", user.getLastName());
        return body;
    }



}
