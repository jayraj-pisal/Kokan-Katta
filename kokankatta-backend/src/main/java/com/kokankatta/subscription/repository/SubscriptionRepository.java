package com.kokankatta.subscription.repository;

import com.kokankatta.subscription.model.Subscription;
import com.kokankatta.subscription.model.SubscriptionPlan;

import java.util.List;

public interface SubscriptionRepository {

    List<SubscriptionPlan> findActivePlans();

    List<Subscription> findByCustomerUid(String customerUid);
}
