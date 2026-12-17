package com.kokankatta.user.dto;

import com.kokankatta.common.constants.UserRole;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserProfileResponse {

    private final String uid;
    private final String email;
    private final String fullName;
    private final String phone;
    private final UserRole role;
    private final boolean active;
    private final String address;
    private final String mealPreference;
    private final Integer age;
    private final String gender;
    private final String avatarUrl;
    private final String activeSubscriptionId;
}
