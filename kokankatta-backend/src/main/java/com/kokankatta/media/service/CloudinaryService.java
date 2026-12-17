package com.kokankatta.media.service;

import com.kokankatta.common.constants.UserRole;
import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.media.dto.CloudinarySignatureRequest;
import com.kokankatta.media.dto.CloudinarySignatureResponse;
import com.kokankatta.security.FirebaseUserPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class CloudinaryService {

    @Value("${kokankatta.cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${kokankatta.cloudinary.api-key:}")
    private String apiKey;

    @Value("${kokankatta.cloudinary.api-secret:}")
    private String apiSecret;

    public boolean isConfigured() {
        return StringUtils.hasText(cloudName)
                && StringUtils.hasText(apiKey)
                && StringUtils.hasText(apiSecret)
                && !cloudName.startsWith("your-");
    }

    public CloudinarySignatureResponse createUploadSignature(
            FirebaseUserPrincipal principal,
            CloudinarySignatureRequest request
    ) {
        if (!isConfigured()) {
            throw new AppException(
                    ErrorCode.BAD_REQUEST,
                    "Cloudinary credentials are not configured on the backend. Configure CLOUDINARY_* in .env."
            );
        }

        String purpose = request.getPurpose();
        if ("DISH".equals(purpose) && principal.getRole() != UserRole.ADMIN) {
            throw new AppException(ErrorCode.FORBIDDEN, "Only Mess Kaku admins can upload dish photos");
        }

        String folder = "DISH".equals(purpose)
                ? "kokankatta/dishes"
                : "kokankatta/avatars/" + principal.getUid();

        String sanitizedId = sanitizePublicId(request.getEntityId());
        String publicId = "DISH".equals(purpose)
                ? (StringUtils.hasText(sanitizedId) ? sanitizedId + "_" + Instant.now().getEpochSecond() : null)
                : "avatar_" + Instant.now().getEpochSecond();

        long timestamp = Instant.now().getEpochSecond();

        TreeMap<String, String> paramsToSign = new TreeMap<>();
        paramsToSign.put("folder", folder);
        if (StringUtils.hasText(publicId)) {
            paramsToSign.put("public_id", publicId);
        }
        paramsToSign.put("timestamp", String.valueOf(timestamp));

        String serialized = paramsToSign.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));

        String signature = sha1Hex(serialized + apiSecret);

        return CloudinarySignatureResponse.builder()
                .cloudName(cloudName.trim())
                .apiKey(apiKey.trim())
                .timestamp(timestamp)
                .folder(folder)
                .publicId(publicId)
                .signature(signature)
                .uploadUrl("https://api.cloudinary.com/v1_1/" + cloudName.trim() + "/image/upload")
                .build();
    }

    private String sanitizePublicId(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        return raw.trim().replaceAll("[^A-Za-z0-9_\\-]", "_");
    }

    private String sha1Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new AppException(ErrorCode.INTERNAL_ERROR, "SHA-1 algorithm unavailable");
        }
    }
}
