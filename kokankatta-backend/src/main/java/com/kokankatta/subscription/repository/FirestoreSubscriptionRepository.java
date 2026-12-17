package com.kokankatta.subscription.repository;

import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.SetOptions;
import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.model.SubscriptionPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    public Optional<SubscriptionPlan> findPlanById(String planId) {
        if (!firestoreService.isAvailable()) {
            return Optional.empty();
        }
        return firestoreService.findById(FirestoreCollections.SUBSCRIPTION_PLANS, planId, SubscriptionPlan.class);
    }

    @Override
    public void savePlan(SubscriptionPlan plan) {
        firestoreService.save(FirestoreCollections.SUBSCRIPTION_PLANS, plan.getId(), plan);
    }

    @Override
    public List<Subscription> findByCustomerUid(String customerUid) {
        if (!firestoreService.isAvailable()) {
            return Collections.emptyList();
        }
        Query query = firestoreService.collection(FirestoreCollections.SUBSCRIPTIONS)
                .whereEqualTo("customerUid", customerUid);
        return firestoreService.query(query, Subscription.class).stream()
                .sorted(Comparator.comparing(Subscription::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public Optional<Subscription> findById(String subscriptionId) {
        if (!firestoreService.isAvailable()) {
            return Optional.empty();
        }
        return firestoreService.findById(FirestoreCollections.SUBSCRIPTIONS, subscriptionId, Subscription.class);
    }

    @Override
    public void saveSubscriptionWithProfileLink(Subscription subscription, String customerUid) {
        firestoreService.runBatch(batch -> {
            batch.set(
                    firestoreService.document(FirestoreCollections.SUBSCRIPTIONS, subscription.getId()),
                    subscription
            );
            batch.set(
                    firestoreService.document(FirestoreCollections.CUSTOMER_PROFILES, customerUid),
                    Map.of(
                            "uid", customerUid,
                            "activeSubscriptionId", subscription.getId(),
                            "updatedAt", subscription.getUpdatedAt()
                    ),
                    SetOptions.merge()
            );
        });
    }

    @Override
    public void saveSubscription(Subscription subscription) {
        firestoreService.save(FirestoreCollections.SUBSCRIPTIONS, subscription.getId(), subscription);
    }
}
