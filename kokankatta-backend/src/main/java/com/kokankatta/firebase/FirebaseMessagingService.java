package com.kokankatta.firebase;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.kokankatta.common.exception.FirebaseIntegrationException;
import com.kokankatta.config.FirebaseConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseMessagingService {

    private final FirebaseConfig firebaseConfig;

    public String sendToToken(String fcmToken, String title, String body, Map<String, String> data) {
        Message.Builder builder = Message.builder()
                .setToken(fcmToken)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build());

        if (data != null && !data.isEmpty()) {
            builder.putAllData(data);
        }

        return send(builder.build());
    }

    public String sendToTopic(String topic, String title, String body, Map<String, String> data) {
        Message.Builder builder = Message.builder()
                .setTopic(topic)
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build());

        if (data != null && !data.isEmpty()) {
            builder.putAllData(data);
        }

        return send(builder.build());
    }

    private String send(Message message) {
        FirebaseApp app = firebaseConfig.getFirebaseApp();
        if (app == null) {
            throw new FirebaseIntegrationException("Firebase Cloud Messaging is unavailable: FirebaseApp is not initialized.");
        }
        try {
            String messageId = FirebaseMessaging.getInstance(app).send(message);
            log.debug("Dispatched FCM message with ID: {}", messageId);
            return messageId;
        } catch (FirebaseMessagingException ex) {
            throw new FirebaseIntegrationException("Failed to send FCM notification: " + ex.getMessage(), ex);
        }
    }
}
