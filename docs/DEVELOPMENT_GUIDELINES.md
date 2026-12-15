# KokanKatta Development Guidelines

## 1. Repository & Security Hygiene
- **Never commit** `.env`, `firebase-service-account.json`, `google-services.json`, `GoogleService-Info.plist`, or keystores.
- Only commit `.env.example` files with placeholder values.
- Keep frontend, backend, and Firebase rules strictly separated in their own top-level directories.

## 2. Database & Persistence Rules
- **Cloud Firestore is the only primary database.** Do not add JDBC, JPA, Hibernate, Spring Data Mongo, MySQL, or PostgreSQL dependencies.
- Multi-document updates that must succeed or fail together should use `FirestoreService.runBatch(...)` or `FirestoreService.runTransaction(...)`.

## 3. Role & Authorization Rules
- Frontend UI separates Admin and Customer experiences via `AdminNavigator` and `CustomerNavigator`, **and** Spring Boot enforces role security on every API (`SecurityConfig` + `@PreAuthorize("hasRole('ADMIN')")`).
- Never trust a role string sent from the mobile client.
- Cash is the only supported payment mode (`CASH`).

## 4. Frontend Conventions
- Keep TypeScript `strict: true` clean (`npm run typecheck` must pass with 0 errors).
- Use centralized Konkan theme tokens from `src/theme/`.
- Keep API calls in `src/services/api/` and Firebase SDK calls in `src/services/firebase/` — never inside UI components.
- Clearly isolate sample preview data (`src/data/sampleData.ts`) from production services.

## 5. Backend Conventions
- Follow feature-based packaging (`controller` → `service` → `repository` → `model` / `dto`).
- Wrap all API responses in `ApiResponse<T>` and handle errors centrally in `GlobalExceptionHandler`.
- Validate incoming DTOs with Jakarta Bean Validation (`@Valid`).
