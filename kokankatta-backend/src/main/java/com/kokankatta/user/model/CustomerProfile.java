package com.kokankatta.user.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerProfile {

    private String uid;
    private String fullName;
    private String phone;
    private String address;
    private String mealPreference;
    private Integer age;
    private String gender;
    private String avatarUrl;
    private String activeSubscriptionId;
    private String updatedAt;
}
