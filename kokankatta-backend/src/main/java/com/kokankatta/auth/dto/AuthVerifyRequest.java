package com.kokankatta.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthVerifyRequest {

    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phone;

    @Size(max = 300, message = "Address must not exceed 300 characters")
    private String address;

    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 100, message = "Age must not exceed 100")
    private Integer age;

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    private String gender;

    @Pattern(regexp = "^(VEG|NON_VEG|BOTH)$", message = "Meal preference must be VEG, NON_VEG, or BOTH")
    private String mealPreference;

    @Size(max = 512, message = "FCM token is too long")
    private String fcmToken;
}
