package com.malizangu.modules.auth.web;

import com.malizangu.common.api.ApiResponse;
import com.malizangu.modules.auth.dto.AuthResponse;
import com.malizangu.modules.auth.dto.LoginRequest;
import com.malizangu.modules.auth.dto.RegisterRequest;
import com.malizangu.modules.auth.dto.UpdateProfileRequest;
import com.malizangu.modules.auth.dto.UserProfileResponse;
import com.malizangu.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new property owner account")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("Registration successful", authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    @Operation(summary = "Current authenticated user profile")
    public ApiResponse<UserProfileResponse> me(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) {
            throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
        }
        return ApiResponse.ok(authService.me(principal.getUsername()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ApiResponse<UserProfileResponse> updateMe(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        if (principal == null) {
            throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
        }
        return ApiResponse.ok("Profile updated", authService.updateProfile(principal.getUsername(), request));
    }
}
