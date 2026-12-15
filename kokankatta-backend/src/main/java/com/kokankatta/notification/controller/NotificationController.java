package com.kokankatta.notification.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.notification.model.AppNotification;
import com.kokankatta.notification.service.NotificationService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "FCM and in-app notification endpoints (scaffold)")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    @Operation(summary = "List notifications for the authenticated user")
    public ApiResponse<List<AppNotification>> getMyNotifications(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Notifications fetched", notificationService.getUserNotifications(principal.getUid()));
    }
}
