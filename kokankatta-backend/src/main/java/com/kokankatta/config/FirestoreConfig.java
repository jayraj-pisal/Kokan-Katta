package com.kokankatta.config;

import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.cloud.FirestoreClient;
import com.kokankatta.common.exception.FirebaseIntegrationException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FirestoreConfig {

    private final FirebaseConfig firebaseConfig;

    /**
     * Returns the shared Firestore client bound to the initialized FirebaseApp.
     * Throws FirebaseIntegrationException if Firebase credentials have not been configured.
     */
    public Firestore getFirestore() {
        FirebaseApp app = firebaseConfig.getFirebaseApp();
        if (app == null) {
            throw new FirebaseIntegrationException(
                    "Cloud Firestore is not initialized (" + firebaseConfig.getInitializationStatus() + "). " +
                            "Configure FIREBASE_SERVICE_ACCOUNT_PATH to enable database connectivity."
            );
        }
        return FirestoreClient.getFirestore(app);
    }

    public boolean isAvailable() {
        return firebaseConfig.isInitialized() && firebaseConfig.getFirebaseApp() != null;
    }
}
