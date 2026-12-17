package com.kokankatta.feedback.service;

import com.kokankatta.common.exception.AppException;
import com.kokankatta.common.exception.ErrorCode;
import com.kokankatta.common.exception.ResourceNotFoundException;
import com.kokankatta.common.exception.UnauthorizedException;
import com.kokankatta.feedback.dto.CreateFeedbackRequest;
import com.kokankatta.feedback.model.CustomerFeedback;
import com.kokankatta.feedback.repository.FeedbackRepository;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.order.model.Order;
import com.kokankatta.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final OrderRepository orderRepository;
    private final FirestoreService firestoreService;

    public List<CustomerFeedback> getCustomerFeedback(String customerUid) {
        return feedbackRepository.findByCustomerUid(customerUid);
    }

    public CustomerFeedback submitFeedback(String customerUid, CreateFeedbackRequest request) {
        if (!firestoreService.isAvailable()) {
            throw new AppException(ErrorCode.FIREBASE_UNAVAILABLE, "Firestore is not connected");
        }
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.getOrderId()));
        if (!customerUid.equals(order.getCustomerUid())) {
            throw new UnauthorizedException("You can only rate your own orders");
        }

        String id = "fb-" + UUID.randomUUID().toString().substring(0, 8);
        CustomerFeedback feedback = CustomerFeedback.builder()
                .id(id)
                .customerUid(customerUid)
                .orderId(request.getOrderId())
                .rating(request.getRating())
                .comment(request.getComment() != null && !request.getComment().isBlank() ? request.getComment().trim() : null)
                .createdAt(Instant.now().toString())
                .build();
        feedbackRepository.save(feedback);
        return feedback;
    }
}
