package com.kokankatta.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Slf4j
@Configuration
public class FirebaseConfig {

    @Value("${kokankatta.firebase.service-account-path:}")
    private String serviceAccountPath;

    @Value("${kokankatta.firebase.project-id:}")
    private String projectId;

    @Getter
    @Value("${kokankatta.firebase.storage-bucket:}")
    private String storageBucket;

    @Getter
    private boolean initialized = false;

    @Getter
    private String initializationStatus = "NOT_CONFIGURED";

    @PostConstruct
    public synchronized void initialize() {
        List<FirebaseApp> existingApps = FirebaseApp.getApps();
        if (!existingApps.isEmpty()) {
            this.initialized = true;
            this.initializationStatus = "CONNECTED";
            log.info("Reusing existing FirebaseApp instance.");
            return;
        }

        if (!StringUtils.hasText(serviceAccountPath)) {
            this.initializationStatus = "MISSING_CREDENTIALS_PATH";
            log.warn("FIREBASE_SERVICE_ACCOUNT_PATH is not configured. Firebase features are disabled until credentials are provided.");
            return;
        }

        Path credentialsPath = Paths.get(serviceAccountPath);
        if (!Files.exists(credentialsPath) || !Files.isRegularFile(credentialsPath)) {
            this.initializationStatus = "CREDENTIALS_FILE_NOT_FOUND";
            log.warn("Firebase service account file not found at '{}'. Firebase features are disabled.", credentialsPath.toAbsolutePath());
            return;
        }

        try (InputStream serviceAccountStream = new FileInputStream(credentialsPath.toFile())) {
            FirebaseOptions.Builder optionsBuilder = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccountStream));

            if (StringUtils.hasText(projectId)) {
                optionsBuilder.setProjectId(projectId);
            }
            if (StringUtils.hasText(storageBucket)) {
                optionsBuilder.setStorageBucket(storageBucket);
            }

            FirebaseApp.initializeApp(optionsBuilder.build());
            this.initialized = true;
            this.initializationStatus = "CONNECTED";
            log.info("Firebase Admin SDK initialized successfully for project '{}'.",
                    StringUtils.hasText(projectId) ? projectId : "(from service account)");
        } catch (IOException ex) {
            this.initialized = false;
            this.initializationStatus = "INITIALIZATION_FAILED";
            log.error("Failed to initialize Firebase Admin SDK from '{}': {}", serviceAccountPath, ex.getMessage());
        } catch (Exception ex) {
            this.initialized = false;
            this.initializationStatus = "INITIALIZATION_FAILED";
            log.error("Unexpected error initializing Firebase Admin SDK: {}", ex.getMessage());
        }
    }

    public FirebaseApp getFirebaseApp() {
        if (!initialized || FirebaseApp.getApps().isEmpty()) {
            return null;
        }
        return FirebaseApp.getInstance();
    }

    public FirebaseAuth getFirebaseAuth() {
        FirebaseApp app = getFirebaseApp();
        return app != null ? FirebaseAuth.getInstance(app) : null;
    }
}
