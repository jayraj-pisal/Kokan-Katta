package com.kokankatta.firebase;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.firebase.FirebaseApp;
import com.google.firebase.cloud.StorageClient;
import com.kokankatta.common.exception.FirebaseIntegrationException;
import com.kokankatta.config.FirebaseConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirebaseStorageService {

    private final FirebaseConfig firebaseConfig;

    public String uploadFile(String objectPath, InputStream content, String contentType) {
        Bucket bucket = getBucket();
        Blob blob = bucket.create(objectPath, content, contentType);
        log.debug("Uploaded object '{}' to bucket '{}'", objectPath, bucket.getName());
        return blob.getName();
    }

    public URL generateSignedUrl(String objectPath, long durationMinutes) {
        Bucket bucket = getBucket();
        Blob blob = bucket.get(objectPath);
        if (blob == null) {
            throw new FirebaseIntegrationException("Storage object not found: " + objectPath);
        }
        return blob.signUrl(durationMinutes, TimeUnit.MINUTES);
    }

    public boolean deleteFile(String objectPath) {
        Bucket bucket = getBucket();
        Blob blob = bucket.get(objectPath);
        return blob != null && blob.delete();
    }

    private Bucket getBucket() {
        FirebaseApp app = firebaseConfig.getFirebaseApp();
        if (app == null) {
            throw new FirebaseIntegrationException("Firebase Storage is unavailable: FirebaseApp is not initialized.");
        }
        String bucketName = firebaseConfig.getStorageBucket();
        if (StringUtils.hasText(bucketName)) {
            return StorageClient.getInstance(app).bucket(bucketName);
        }
        return StorageClient.getInstance(app).bucket();
    }
}
