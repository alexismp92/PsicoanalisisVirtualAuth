package com.psicovirtual.auth.controller;

import com.psicovirtual.auth.dto.auth.*;
import com.psicovirtual.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/auth")
@Tag(name = "Login Service")
public class AuthController{

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Registers a new user")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationDTO userRegistrationDTO,
                                                 HttpServletRequest request) throws Exception {
        return new ResponseEntity<>(authService.register(userRegistrationDTO, request.getRequestURL().toString()),HttpStatus.OK);
    }

    @PostMapping("/login")
    @Operation(summary = "Login access", description = "Method to access to the platform")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest,
                                              HttpServletRequest request) throws Exception {
        return new ResponseEntity<>(authService.login(authRequest, request.getRequestURL().toString()),HttpStatus.OK);
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Sends an email to reset the password", description = "Sends an email to reset the password with user email")
    public ResponseEntity<Void> sendResetPasswordToken(@Valid @RequestBody ResetPwdRequest resetPwdRequest) throws Exception {
        authService.resetPasswordRequest(resetPwdRequest.getEmail());
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PatchMapping("/reset-password")
    @Operation(summary = "Updates user password", description = "Updates user password with new password and valid token")
    public ResponseEntity<Boolean> resetPassword(@Valid @RequestBody UpdPwdRequest updPwdRequest) throws Exception {
        return new ResponseEntity<>(authService.changePassword(updPwdRequest),HttpStatus.OK);
    }

}
