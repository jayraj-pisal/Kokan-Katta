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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "FCM and in-app notification endpoints")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    @Operation(summary = "List notifications for the authenticated user")
    public ApiResponse<List<AppNotification>> getMyNotifications(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Notifications fetched", notificationService.getUserNotifications(principal.getUid()));
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark a notification as read")
    public ApiResponse<AppNotification> markAsRead(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @PathVariable String notificationId
    ) {
        return ApiResponse.ok(
                "Notification marked as read",
                notificationService.markAsRead(principal.getUid(), notificationId)
        );
    }
}
