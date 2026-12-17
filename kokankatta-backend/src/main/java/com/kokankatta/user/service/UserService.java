package com.kokankatta.user.service;

import com.kokankatta.common.constants.UserRole;
import com.kokankatta.security.FirebaseUserPrincipal;
import com.kokankatta.user.dto.UpdateProfileRequest;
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

        return toProfileResponse(user, profile, principal.getRole());
    }

    public UserAccount provisionIfAbsent(
            FirebaseUserPrincipal principal,
            String fullName,
            String phone,
            String address,
            Integer age,
            String gender,
            String mealPreference,
            String fcmToken
    ) {
        Optional<UserAccount> existing = userRepository.findUserByUid(principal.getUid());
        String now = Instant.now().toString();

        if (existing.isPresent()) {
            UserAccount account = existing.get();
            boolean changed = false;
            if (fcmToken != null && !fcmToken.isBlank() && !fcmToken.equals(account.getFcmToken())) {
                account.setFcmToken(fcmToken);
                changed = true;
            }
            if (fullName != null && !fullName.isBlank() && !fullName.equals(account.getFullName())) {
                account.setFullName(fullName.trim());
                changed = true;
            }
            if (phone != null && !phone.isBlank() && !phone.equals(account.getPhone())) {
                account.setPhone(phone.trim());
                changed = true;
            }
            if (changed) {
                account.setUpdatedAt(now);
                userRepository.saveUser(account);
            }
            return account;
        }

        String resolvedName = (fullName != null && !fullName.isBlank())
                ? fullName.trim()
                : (principal.getDisplayName() != null ? principal.getDisplayName() : "KokanKatta User");

        UserAccount newUser = UserAccount.builder()
                .uid(principal.getUid())
                .email(principal.getEmail())
                .fullName(resolvedName)
                .phone(phone != null && !phone.isBlank() ? phone.trim() : null)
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
                .phone(phone != null && !phone.isBlank() ? phone.trim() : null)
                .address(address != null && !address.isBlank() ? address.trim() : null)
                .mealPreference(mealPreference != null && !mealPreference.isBlank() ? mealPreference : "BOTH")
                .age(age)
                .gender(gender != null && !gender.isBlank() ? gender.trim() : null)
                .updatedAt(now)
                .build()
                : null;

        userRepository.createUserWithProfile(newUser, customerProfile);
        return newUser;
    }

    public UserProfileResponse updateCurrentUserProfile(
            FirebaseUserPrincipal principal,
            UpdateProfileRequest request
    ) {
        String now = Instant.now().toString();
        UserAccount user = userRepository.findUserByUid(principal.getUid())
                .orElseGet(() -> UserAccount.builder()
                        .uid(principal.getUid())
                        .email(principal.getEmail())
                        .fullName(principal.getDisplayName() != null ? principal.getDisplayName() : "KokanKatta User")
                        .role(principal.getRole())
                        .active(true)
                        .createdAt(now)
                        .build());

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().isBlank() ? null : request.getPhone().trim());
        }
        user.setUpdatedAt(now);

        CustomerProfile profile = null;
        if (principal.getRole() == UserRole.CUSTOMER) {
            profile = userRepository.findCustomerProfileByUid(principal.getUid())
                    .orElseGet(() -> CustomerProfile.builder()
                            .uid(principal.getUid())
                            .mealPreference("BOTH")
                            .build());
            profile.setFullName(user.getFullName());
            profile.setPhone(user.getPhone());
            if (request.getAddress() != null) {
                profile.setAddress(request.getAddress().isBlank() ? null : request.getAddress().trim());
            }
            if (request.getMealPreference() != null && !request.getMealPreference().isBlank()) {
                profile.setMealPreference(request.getMealPreference());
            }
            if (request.getAge() != null) {
                profile.setAge(request.getAge());
            }
            if (request.getGender() != null) {
                profile.setGender(request.getGender().isBlank() ? null : request.getGender().trim());
            }
            if (request.getAvatarUrl() != null) {
                profile.setAvatarUrl(request.getAvatarUrl().isBlank() ? null : request.getAvatarUrl().trim());
            }
            profile.setUpdatedAt(now);
        }

        userRepository.updateUserAndProfile(user, profile);
        return toProfileResponse(user, profile, principal.getRole());
    }

    public void updateFcmToken(String uid, String fcmToken) {
        userRepository.findUserByUid(uid).ifPresent(user -> {
            user.setFcmToken(fcmToken);
            user.setUpdatedAt(Instant.now().toString());
            userRepository.saveUser(user);
        });
    }

    private UserProfileResponse toProfileResponse(UserAccount user, CustomerProfile profile, UserRole role) {
        return UserProfileResponse.builder()
                .uid(user.getUid())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(role)
                .active(user.isActive())
                .address(profile != null ? profile.getAddress() : null)
                .mealPreference(profile != null ? profile.getMealPreference() : null)
                .age(profile != null ? profile.getAge() : null)
                .gender(profile != null ? profile.getGender() : null)
                .avatarUrl(profile != null ? profile.getAvatarUrl() : null)
                .activeSubscriptionId(profile != null ? profile.getActiveSubscriptionId() : null)
                .build();
    }
}
