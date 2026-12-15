package com.kokankatta.user.model;

import com.kokankatta.common.constants.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount {

    private String uid;
    private String email;
    private String fullName;
    private String phone;
    private UserRole role;
    private boolean active;
    private String fcmToken;
    private String createdAt;
    private String updatedAt;
}
