package com.kokankatta.security;

import com.kokankatta.common.constants.UserRole;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class FirebaseUserPrincipal {

    private final String uid;
    private final String email;
    private final String displayName;
    private final UserRole role;
    private final boolean emailVerified;
    private final Map<String, Object> claims;
}
