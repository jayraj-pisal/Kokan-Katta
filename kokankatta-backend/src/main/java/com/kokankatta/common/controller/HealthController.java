package com.kokankatta.common.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.config.FirebaseConfig;
import com.kokankatta.config.FirestoreConfig;
import com.kokankatta.media.service.CloudinaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Service and external integration connectivity health checks")
public class HealthController {

    private final FirebaseConfig firebaseConfig;
    private final FirestoreConfig firestoreConfig;
    private final CloudinaryService cloudinaryService;

    @GetMapping("/health")
    @Operation(summary = "Check KokanKatta backend, Firebase, and Cloudinary initialization status")
    public ApiResponse<Map<String, Object>> healthCheck() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("application", "KokanKatta Backend");
        status.put("status", "UP");
        status.put("database", "Cloud Firestore");
        status.put("firebaseStatus", firebaseConfig.getInitializationStatus());
        status.put("firestoreReady", firestoreConfig.isAvailable());
        status.put("cloudinaryReady", cloudinaryService.isConfigured());

        return ApiResponse.ok("Service is running", status);
    }
}
