package com.kokankatta.auth.service;

import com.kokankatta.auth.dto.AuthVerifyRequest;
import com.kokankatta.auth.dto.AuthVerifyResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.user.model.UserAccount;
import com.kokankatta.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;

    public AuthVerifyResponse verifyAndSyncUser(
            FirebaseUserPrincipal principal,
            AuthVerifyRequest request
    ) {
        String fullName = request != null ? request.getFullName() : null;
        String phone = request != null ? request.getPhone() : null;
        String fcmToken = request != null ? request.getFcmToken() : null;

        UserAccount account = userService.provisionIfAbsent(principal, fullName, phone, fcmToken);

        return AuthVerifyResponse.builder()
                .uid(account.getUid())
                .email(account.getEmail())
                .fullName(account.getFullName())
                .phone(account.getPhone())
                .role(principal.getRole())
                .active(account.isActive())
                .build();
    }
}
