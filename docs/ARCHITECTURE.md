# KokanKatta System Architecture

**KokanKatta (कोकण कट्टा)** — *कोकणची चव, घराची आठवण!* — is a two-role Android food mess management system for **Mess Kaku**.

---

## High-Level Architecture

```text
┌────────────────────────────────────┐
│  React Native + Expo (Android)     │
│  - Firebase Auth (Email/Password)  │
│  - TanStack Query + Axios Client   │
│  - Admin & Customer Role Tabs      │
└──────────────────┬─────────────────┘
                   │ HTTPS + Bearer Firebase ID Token
                   ▼
┌────────────────────────────────────┐
│  Spring Boot 3 (Java 21)           │
│  - FirebaseAuthenticationFilter    │
│  - RoleAuthorizationService        │
│  - Feature Modules (Menu, Order,   │
│    User, Subscription, Payment,    │
│    Attendance, Report, Feedback)   │
└──────────────────┬─────────────────┘
                   │ Firebase Admin SDK
                   ▼
┌────────────────────────────────────┐
│  Firebase Platform                 │
│  - Firebase Authentication         │
│  - Cloud Firestore (Primary DB)    │
│  - Firebase Storage (Food Images)  │
│  - Firebase Cloud Messaging (FCM)  │
└────────────────────────────────────┘
```

---

## Key Architectural Decisions

1. **Cloud Firestore as Single Primary Database**:
   - No MySQL, PostgreSQL, MongoDB, JPA, or Hibernate is used.
   - All domain repositories implement clean interfaces backed by `FirestoreService`.
   - Multi-document mutations (e.g., creating `users/{uid}` and `customer_profiles/{uid}`, or recording cash payments alongside order/subscription state updates) use Firestore **batched writes** or **transactions**.
2. **Backend-Mediated Security & Role Trust**:
   - Customers authenticate in the app via Firebase Authentication and obtain a Firebase ID token.
   - The mobile app sends the ID token in `Authorization: Bearer <idToken>` to Spring Boot.
   - Spring Boot verifies the token via Firebase Admin SDK (`FirebaseAuth.verifyIdToken(..., true)`) and resolves the user's role strictly from trusted backend sources (`ADMIN_BOOTSTRAP_UIDS`, Firebase custom claims, or the server-managed `users/{uid}` Firestore document).
   - Client payloads can **never** elevate or supply a user's `role`.
   - Firestore Security Rules lock down business collections so customers can only read their own records, while Spring Boot mediates business mutations.
3. **Cash-Only Payment Model**:
   - All orders and monthly mess subscriptions settle exclusively in cash (`paymentMode: "CASH"`).
   - No online payment gateway SDKs are integrated.
4. **Konkan-Inspired Mobile Design System**:
   - Centralized theme tokens (`src/theme/`) featuring Primary Terracotta (`#B95735`), Secondary Coconut Green (`#426B45`), Accent Mango Yellow (`#F2B544`), and Background Cream (`#FFF8ED`).
