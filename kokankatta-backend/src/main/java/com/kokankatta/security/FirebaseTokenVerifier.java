package com.kokankatta.security;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.exception.FirebaseIntegrationException;
import com.kokankatta.common.exception.UnauthorizedException;
import com.kokankatta.config.FirebaseConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseTokenVerifier {

    private final FirebaseConfig firebaseConfig;

    public FirebaseToken verifyIdToken(String idToken) {
        FirebaseAuth firebaseAuth = firebaseConfig.getFirebaseAuth();
        if (firebaseAuth == null) {
            throw new FirebaseIntegrationException("Firebase Auth is not initialized. Check server credentials.");
        }

        try {
            return firebaseAuth.verifyIdToken(idToken, true);
        } catch (FirebaseAuthException ex) {
            log.warn("Firebase token verification failed [{}]: {}", ex.getAuthErrorCode(), ex.getMessage());
            throw new UnauthorizedException(ErrorCode.FIREBASE_TOKEN_INVALID, "Invalid or expired Firebase ID token");
        }
    }
}
