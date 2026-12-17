package com.kokankatta.feedback.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.feedback.model.CustomerFeedback;
import com.kokankatta.firebase.FirestoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FirestoreFeedbackRepository implements FeedbackRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<CustomerFeedback> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.FEEDBACK)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, CustomerFeedback.class);
    }

    @Override
    public void save(CustomerFeedback feedback) {
        firestoreService.save(FirestoreCollections.FEEDBACK, feedback.getId(), feedback);
    }
}
