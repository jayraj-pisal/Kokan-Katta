package com.kokankatta.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FcmTokenRequest {

    @NotBlank(message = "FCM token is required")
    @Size(max = 512, message = "FCM token is too long")
    private String fcmToken;
}
