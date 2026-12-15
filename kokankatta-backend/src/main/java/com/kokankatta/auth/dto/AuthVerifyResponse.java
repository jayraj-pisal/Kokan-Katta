package com.kokankatta.auth.dto;

import com.kokankatta.common.constants.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthVerifyResponse {

    private final String uid;
    private final String email;
    private final String fullName;
    private final String phone;
    private final UserRole role;
    private final boolean active;
}
