package com.kokankatta.user.service;

import com.kokankatta.common.constants.UserRole;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.user.dto.UserProfileResponse;
import com.kokankatta.user.model.CustomerProfile;
import com.kokankatta.user.model.UserAccount;
import com.kokankatta.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserProfileResponse getCurrentUserProfile(FirebaseUserPrincipal principal) {
        Optional<UserAccount> userOpt = userRepository.findUserByUid(principal.getUid());
        Optional<CustomerProfile> customerOpt = principal.getRole() == UserRole.CUSTOMER
                ? userRepository.findCustomerProfileByUid(principal.getUid())
                : Optional.empty();

        UserAccount user = userOpt.orElseGet(() -> UserAccount.builder()
                .uid(principal.getUid())
                .email(principal.getEmail())
                .fullName(principal.getDisplayName())
                .role(principal.getRole())
                .active(true)
                .build());

        CustomerProfile profile = customerOpt.orElse(null);

        return UserProfileResponse.builder()
                .uid(user.getUid())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(principal.getRole())
                .active(user.isActive())
                .address(profile != null ? profile.getAddress() : null)
                .mealPreference(profile != null ? profile.getMealPreference() : null)
                .activeSubscriptionId(profile != null ? profile.getActiveSubscriptionId() : null)
                .build();
    }

    public UserAccount provisionIfAbsent(
            FirebaseUserPrincipal principal,
            String fullName,
            String phone,
            String fcmToken
    ) {
        Optional<UserAccount> existing = userRepository.findUserByUid(principal.getUid());
        String now = Instant.now().toString();

        if (existing.isPresent()) {
            UserAccount account = existing.get();
            if (fcmToken != null && !fcmToken.isBlank() && !fcmToken.equals(account.getFcmToken())) {
                account.setFcmToken(fcmToken);
                account.setUpdatedAt(now);
                userRepository.saveUser(account);
            }
            return account;
        }

        String resolvedName = (fullName != null && !fullName.isBlank())
                ? fullName
                : (principal.getDisplayName() != null ? principal.getDisplayName() : "KokanKatta User");

        UserAccount newUser = UserAccount.builder()
                .uid(principal.getUid())
                .email(principal.getEmail())
                .fullName(resolvedName)
                .phone(phone)
                .role(principal.getRole())
                .active(true)
                .fcmToken(fcmToken)
                .createdAt(now)
                .updatedAt(now)
                .build();

        CustomerProfile customerProfile = principal.getRole() == UserRole.CUSTOMER
                ? CustomerProfile.builder()
                .uid(principal.getUid())
                .fullName(resolvedName)
                .phone(phone)
                .mealPreference("BOTH")
                .updatedAt(now)
                .build()
                : null;

        userRepository.createUserWithProfile(newUser, customerProfile);
        return newUser;
    }
}
