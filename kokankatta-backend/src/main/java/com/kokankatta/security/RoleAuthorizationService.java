package com.kokankatta.security;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.firebase.auth.FirebaseToken;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.common.constants.UserRole;
import com.kokankatta.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleAuthorizationService {

    private final FirestoreService firestoreService;

    @Value("${kokankatta.security.admin-bootstrap-uids:}")
    private String adminBootstrapUids;

    /**
     * Resolves the authoritative role for a verified Firebase UID.
     * Role is strictly sourced from trusted server-side configuration, Firebase custom claims,
     * or the server-managed Firestore users collection — never from client payloads.
     */
    public UserRole resolveTrustedRole(FirebaseToken decodedToken) {
        String uid = decodedToken.getUid();

        if (isBootstrapAdmin(uid)) {
            return UserRole.ADMIN;
        }

        Object claimRole = decodedToken.getClaims().get("role");
        if (claimRole instanceof String roleStr && UserRole.ADMIN.name().equalsIgnoreCase(roleStr)) {
            return UserRole.ADMIN;
        }

        if (firestoreService.isAvailable()) {
            DocumentSnapshot userDoc = firestoreService.getSnapshot(FirestoreCollections.USERS, uid);
            if (userDoc.exists()) {
                String storedRole = userDoc.getString("role");
                if (UserRole.ADMIN.name().equalsIgnoreCase(storedRole)) {
                    return UserRole.ADMIN;
                }
            }
        }

        return UserRole.CUSTOMER;
    }

    private boolean isBootstrapAdmin(String uid) {
        if (!StringUtils.hasText(adminBootstrapUids)) {
            return false;
        }
        Set<String> trustedUids = Arrays.stream(adminBootstrapUids.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        return trustedUids.contains(uid);
    }
}
