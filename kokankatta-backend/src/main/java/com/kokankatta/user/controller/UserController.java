package com.kokankatta.user.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.user.dto.UserProfileResponse;
import com.kokankatta.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Authenticated user profile endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user's profile and trusted role")
    public ApiResponse<UserProfileResponse> getCurrentUser(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("User profile fetched", userService.getCurrentUserProfile(principal));
    }
}
