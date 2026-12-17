package com.kokankatta.feedback.controller;

import com.kokankatta.common.response.ApiResponse;
import com.kokankatta.feedback.dto.CreateFeedbackRequest;
import com.kokankatta.feedback.model.CustomerFeedback;
import com.kokankatta.feedback.service.FeedbackService;
import com.kokankatta.security.FirebaseUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/feedback")
@RequiredArgsConstructor
@Tag(name = "Feedback", description = "Customer meal feedback endpoints")
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/me")
    @Operation(summary = "List feedback submitted by the authenticated customer")
    public ApiResponse<List<CustomerFeedback>> getMyFeedback(@AuthenticationPrincipal FirebaseUserPrincipal principal) {
        return ApiResponse.ok("Feedback fetched", feedbackService.getCustomerFeedback(principal.getUid()));
    }

    @PostMapping
    @Operation(summary = "Submit meal rating and feedback for a customer order")
    public ApiResponse<CustomerFeedback> submitFeedback(
            @AuthenticationPrincipal FirebaseUserPrincipal principal,
            @Valid @RequestBody CreateFeedbackRequest request
    ) {
        return ApiResponse.ok("Feedback submitted", feedbackService.submitFeedback(principal.getUid(), request));
    }
}
