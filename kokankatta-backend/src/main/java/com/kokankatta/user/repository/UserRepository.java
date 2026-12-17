package com.kokankatta.user.repository;

import com.kokankatta.user.model.CustomerProfile;
import com.kokankatta.user.model.UserAccount;

import java.util.Optional;

public interface UserRepository {

    Optional<UserAccount> findUserByUid(String uid);

    Optional<CustomerProfile> findCustomerProfileByUid(String uid);

    void createUserWithProfile(UserAccount userAccount, CustomerProfile customerProfile);

    void saveUser(UserAccount userAccount);

    void saveCustomerProfile(CustomerProfile customerProfile);

    void updateUserAndProfile(UserAccount userAccount, CustomerProfile customerProfile);
}
