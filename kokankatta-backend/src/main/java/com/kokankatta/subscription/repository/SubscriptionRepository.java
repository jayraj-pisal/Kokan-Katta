package com.kokankatta.subscription.repository;

import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.model.SubscriptionPlan;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {

    List<SubscriptionPlan> findActivePlans();

    Optional<SubscriptionPlan> findPlanById(String planId);

    void savePlan(SubscriptionPlan plan);

    List<Subscription> findByCustomerUid(String customerUid);

    Optional<Subscription> findById(String subscriptionId);

    void saveSubscriptionWithProfileLink(Subscription subscription, String customerUid);

    void saveSubscription(Subscription subscription);
}
