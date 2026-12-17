package com.kokankatta.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SkipMealRequest {

    @NotBlank(message = "Meal date is required")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Meal date must be YYYY-MM-DD")
    private String mealDate;

    @NotBlank(message = "Meal slot is required")
    @Pattern(regexp = "^(LUNCH|DINNER)$", message = "Meal slot must be LUNCH or DINNER")
    private String mealSlot;

    private boolean skip = true;
}
