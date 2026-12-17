package com.kokankatta.notification.service;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.common.exception.ResourceNotFoundException;
import com.kokankatta.common.exception.UnauthorizedException;
import com.kokankatta.firebase.FirebaseMessagingService;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.notification.model.AppNotification;
import com.kokankatta.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final FirestoreService firestoreService;
    private final FirebaseMessagingService messagingService;
    private final UserRepository userRepository;

    public List<AppNotification> getUserNotifications(String uid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.NOTIFICATIONS)
                .whereEqualTo("recipientUid", uid);
        return firestoreService.query(query, AppNotification.class).stream()
                .sorted(Comparator.comparing(AppNotification::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public AppNotification markAsRead(String uid, String notificationId) {
        AppNotification existing = firestoreService.findById(
                        FirestoreCollections.NOTIFICATIONS, notificationId, AppNotification.class
                )
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));
        if (!uid.equals(existing.getRecipientUid())) {
            throw new UnauthorizedException("You can only mark your own notifications as read");
        }
        existing.setRead(true);
        firestoreService.save(FirestoreCollections.NOTIFICATIONS, notificationId, existing);
        return existing;
    }

    public void notifyUser(String recipientUid, String title, String body, String type, Map<String, String> data) {
        if (!firestoreService.isAvailable()) {
            return;
        }
        String id = "notif-" + UUID.randomUUID().toString().substring(0, 10);
        AppNotification notification = AppNotification.builder()
                .id(id)
                .recipientUid(recipientUid)
                .title(title)
                .body(body)
                .type(type)
                .read(false)
                .createdAt(Instant.now().toString())
                .build();
        firestoreService.save(FirestoreCollections.NOTIFICATIONS, id, notification);

        userRepository.findUserByUid(recipientUid)
                .map(u -> u.getFcmToken())
                .filter(token -> token != null && !token.isBlank())
                .ifPresent(token -> {
                    try {
                        messagingService.sendToToken(token, title, body, data);
                    } catch (Exception ex) {
                        log.warn("FCM push failed for user {}: {}", recipientUid, ex.getMessage());
                    }
                });
    }

    public String dispatchPushNotification(String fcmToken, String title, String body, Map<String, String> data) {
        return messagingService.sendToToken(fcmToken, title, body, data);
    }
}
