package com.kokankatta.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppNotification {

    private String id;
    private String recipientUid;
    private String title;
    private String body;
    private String type;
    private boolean read;
    private String createdAt;
}
