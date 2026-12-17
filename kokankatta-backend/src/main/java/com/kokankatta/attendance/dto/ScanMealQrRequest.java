package com.kokankatta.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ScanMealQrRequest {

    @NotBlank(message = "QR payload is required")
    private String qrPayload;

    @Pattern(regexp = "^(LUNCH|DINNER)?$", message = "Meal slot must be LUNCH or DINNER")
    private String mealSlot;
}
