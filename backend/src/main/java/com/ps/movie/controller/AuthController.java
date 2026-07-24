package com.ps.movie.controller;

import com.ps.movie.dto.*;
import com.ps.movie.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new customer")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Login as customer")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/login/partner")
    @Operation(summary = "Login as theatre partner")
    public ResponseEntity<ApiResponse<AuthResponse>> loginPartner(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.loginPartner(request);
        return ResponseEntity.ok(ApiResponse.success("Partner login successful", response));
    }

    @PostMapping("/register/partner")
    @Operation(summary = "Register as a theatre partner")
    public ResponseEntity<ApiResponse<AuthResponse>> registerPartner(@Valid @RequestBody PartnerRegisterRequest request) {
        AuthResponse response = authService.registerPartner(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Partner registration successful", response));
    }

    @GetMapping("/profile")
    @Operation(summary = "Get user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(@RequestParam UUID userId) {
        UserResponse response = authService.getUserProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
