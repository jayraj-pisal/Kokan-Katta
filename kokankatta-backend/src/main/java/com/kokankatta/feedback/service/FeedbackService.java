package com.kokankatta.feedback.service;

import com.kokankatta.feedback.model.CustomerFeedback;
import com.kokankatta.feedback.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public List<CustomerFeedback> getCustomerFeedback(String customerUid) {
        return feedbackRepository.findByCustomerUid(customerUid);
    }
}
