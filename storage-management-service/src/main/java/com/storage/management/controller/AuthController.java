package com.storage.management.controller;

import com.storage.management.common.response.ApiResponse;
import com.storage.management.dto.auth.LoginRequest;
import com.storage.management.dto.auth.LoginResponse;
import com.storage.management.service.AuthService;
import com.storage.management.service.LogoutService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LogoutService logoutService;
    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Login successful")
                .data(response)
                .build();
    }

    @PostMapping("/logout")
    @SecurityRequirement(name = "bearerAuth")
    public ApiResponse<String> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            logoutService.blacklistToken(token);
            SecurityContextHolder.clearContext();

            return ApiResponse.<String>builder()
                    .success(true)
                    .message("Logout successful")
                    .data(null)
                    .build();
        } else {
            return ApiResponse.<String>builder()
                    .success(false)
                    .message("No token found in request")
                    .data(null)
                    .build();
        }
    }
}