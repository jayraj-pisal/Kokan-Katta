package com.kokankatta.user.repository;

import com.kokankatta.common.constants.FirestoreCollections;
import com.kokankatta.firebase.FirestoreService;
import com.kokankatta.user.model.CustomerProfile;
import com.kokankatta.user.model.UserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class FirestoreUserRepository implements UserRepository {

    private final FirestoreService firestoreService;

    @Override
    public Optional<UserAccount> findUserByUid(String uid) {
        return firestoreService.findById(FirestoreCollections.USERS, uid, UserAccount.class);
    }

    @Override
    public Optional<CustomerProfile> findCustomerProfileByUid(String uid) {
        return firestoreService.findById(FirestoreCollections.CUSTOMER_PROFILES, uid, CustomerProfile.class);
    }

    @Override
    public void createUserWithProfile(UserAccount userAccount, CustomerProfile customerProfile) {
        firestoreService.runBatch(batch -> {
            batch.set(
                    firestoreService.document(FirestoreCollections.USERS, userAccount.getUid()),
                    userAccount
            );
            if (customerProfile != null) {
                batch.set(
                        firestoreService.document(FirestoreCollections.CUSTOMER_PROFILES, userAccount.getUid()),
                        customerProfile
                );
            }
        });
    }

    @Override
    public void saveUser(UserAccount userAccount) {
        firestoreService.save(FirestoreCollections.USERS, userAccount.getUid(), userAccount);
    }

    @Override
    public void saveCustomerProfile(CustomerProfile customerProfile) {
        firestoreService.save(FirestoreCollections.CUSTOMER_PROFILES, customerProfile.getUid(), customerProfile);
    }

    @Override
    public void updateUserAndProfile(UserAccount userAccount, CustomerProfile customerProfile) {
        firestoreService.runBatch(batch -> {
            batch.set(
                    firestoreService.document(FirestoreCollections.USERS, userAccount.getUid()),
                    userAccount
            );
            if (customerProfile != null) {
                batch.set(
                        firestoreService.document(FirestoreCollections.CUSTOMER_PROFILES, customerProfile.getUid()),
                        customerProfile
                );
            }
        });
    }
}
