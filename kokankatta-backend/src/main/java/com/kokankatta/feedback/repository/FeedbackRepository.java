package com.kokankatta.feedback.repository;

import com.kokankatta.feedback.model.CustomerFeedback;

import java.util.List;

public interface FeedbackRepository {

    List<CustomerFeedback> findByCustomerUid(String customerUid);

    void save(CustomerFeedback feedback);
}
