package com.kokankatta.media.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.media.dto.CloudinarySignatureRequest;
import com.kokankatta.media.dto.CloudinarySignatureResponse;
import com.kokankatta.media.service.CloudinaryService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
@Tag(name = "Media (Cloudinary)", description = "Signed Cloudinary upload endpoints for user avatars and dish photos")
public class MediaController {

    private final CloudinaryService cloudinaryService;

    @PostMapping("/signature")
    @Operation(summary = "Generate a signed Cloudinary upload payload for avatars or dish images")
    public ApiResponse<CloudinarySignatureResponse> createSignature(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody CloudinarySignatureRequest request
    ) {
        return ApiResponse.ok(
                "Cloudinary upload signature generated",
                cloudinaryService.createUploadSignature(principal, request)
        );
    }
}
