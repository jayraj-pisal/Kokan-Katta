package com.kokankatta.auth.controller;

import com.kokankatta.auth.dto.AuthVerifyRequest;
import com.kokankatta.auth.dto.AuthVerifyResponse;
import com.kokankatta.auth.service.AuthService;
import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Firebase ID token verification and role resolution")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/verify")
    @Operation(summary = "Verify Firebase ID token and return trusted user profile & role")
    public ApiResponse<AuthVerifyResponse> verifyToken(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody(required = false) AuthVerifyRequest request
    ) {
        AuthVerifyResponse response = authService.verifyAndSyncUser(principal, request);
        return ApiResponse.ok("Firebase token verified", response);
    }
}
