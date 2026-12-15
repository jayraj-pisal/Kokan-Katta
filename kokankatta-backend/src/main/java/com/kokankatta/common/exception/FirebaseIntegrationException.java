package com.kokankatta.common.exception;

public class FirebaseIntegrationException extends AppException {

    public FirebaseIntegrationException(String message) {
        super(ErrorCode.FIREBASE_UNAVAILABLE, message);
    }

    public FirebaseIntegrationException(String message, Throwable cause) {
        super(ErrorCode.FIREBASE_UNAVAILABLE, message, cause);
    }
}
