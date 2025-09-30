package com.psicovirtual.auth.controller;

import com.psicovirtual.auth.dto.auth.AuthResponse;
import com.psicovirtual.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/token")
@Tag(name = "Token Service")
public class TokenController {

    private final AuthService authService;

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Method in charge of refresh the token", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AuthResponse> refreshToken(@RequestHeader(AUTHORIZATION) String authorization) {
        return new ResponseEntity<>(authService.refreshToken(authorization), HttpStatus.OK);
    }

}
