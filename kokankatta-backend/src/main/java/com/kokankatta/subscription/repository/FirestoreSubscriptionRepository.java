package com.kokankatta.subscription.repository;

import com.google.cloud.firestore.Query;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.model.SubscriptionPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class FirestoreSubscriptionRepository implements SubscriptionRepository {

    private final FirestoreService firestoreService;

    @Override
    public List<SubscriptionPlan> findActivePlans() {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.SUBSCRIPTION_PLANS)
                .whereEqualTo("active", true);
        return firestoreService.query(query, SubscriptionPlan.class);
    }

    @Override
    public List<Subscription> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.SUBSCRIPTIONS)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, Subscription.class);
    }
}
