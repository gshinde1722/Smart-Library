package com.smartlibrary.controller;

import com.smartlibrary.dto.ApiResponse;
import com.smartlibrary.dto.AuthDto;
import com.smartlibrary.security.UserPrincipal;
import com.smartlibrary.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> login(@Valid @RequestBody AuthDto.LoginRequest request) {
        AuthDto.AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/student-register")
    public ResponseEntity<ApiResponse<AuthDto.AuthResponse>> registerStudent(@Valid @RequestBody AuthDto.StudentRegisterRequest request) {
        AuthDto.AuthResponse response = authService.registerStudent(request);
        return ResponseEntity.ok(ApiResponse.ok("Student registration successful", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserPrincipal>> getCurrentUser() {
        UserPrincipal user = authService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("User profile retrieved", user));
    }
}
