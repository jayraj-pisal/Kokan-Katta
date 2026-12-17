package com.kokankatta.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @Pattern(regexp = "^(\\+?[0-9\\-\\s]{7,20})?$", message = "Invalid phone number format")
    private String phone;

    @Size(max = 300, message = "Address must not exceed 300 characters")
    private String address;

    @Pattern(regexp = "^(VEG|NON_VEG|BOTH)$", message = "Meal preference must be VEG, NON_VEG, or BOTH")
    private String mealPreference;

    @Min(value = 10, message = "Age must be at least 10")
    @Max(value = 100, message = "Age must not exceed 100")
    private Integer age;

    @Size(max = 20, message = "Gender must not exceed 20 characters")
    private String gender;

    @Size(max = 1000, message = "Avatar URL is too long")
    private String avatarUrl;
}
