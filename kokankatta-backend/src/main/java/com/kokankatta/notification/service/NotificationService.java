package com.kokankatta.notification.service;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirebaseMessagingService;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.notification.model.AppNotification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final FirestoreService firestoreService;
    private final FirebaseMessagingService messagingService;

    public List<AppNotification> getUserNotifications(String uid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.NOTIFICATIONS)
                .whereEqualTo("recipientUid", uid);
        return firestoreService.query(query, AppNotification.class);
    }

    public String dispatchPushNotification(String fcmToken, String title, String body, Map<String, String> data) {
        return messagingService.sendToToken(fcmToken, title, body, data);
    }
}
