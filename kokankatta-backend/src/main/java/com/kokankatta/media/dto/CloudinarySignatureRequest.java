package com.kokankatta.media.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CloudinarySignatureRequest {

    @NotBlank(message = "Media purpose is required")
    @Pattern(regexp = "^(AVATAR|DISH)$", message = "Media purpose must be AVATAR or DISH")
    private String purpose;

    @Size(max = 80, message = "Entity ID must not exceed 80 characters")
    private String entityId;
}
