# KokanKatta Backend API Documentation (Phase 1 Foundation)

Base URL (local dev): `http://localhost:8080/api/v1`  
OpenAPI / Swagger UI (dev profile): `http://localhost:8080/swagger-ui.html`

All endpoints return the standard `ApiResponse<T>` envelope:

```json
{
  "success": true,
  "message": "Success",
  "data": {},
  "timestamp": "2026-12-15T15:00:00Z"
}
```

Errors return:

```json
{
  "success": false,
  "message": "Error summary",
  "error": {
    "code": "UNAUTHORIZED",
    "details": null
  },
  "timestamp": "2026-12-15T15:00:00Z"
}
```

---

## Initial Phase 1 Endpoints

### 1. Health Check
- **GET** `/api/v1/health`
- **Access**: Public
- **Response**: Backend status and Firebase/Firestore initialization state.

### 2. Verify Firebase Token & Sync User
- **POST** `/api/v1/auth/verify`
- **Access**: Authenticated (`Authorization: Bearer <firebase-id-token>`)
- **Request Body** (optional):
  ```json
  {
    "fullName": "Aarav Sawant",
    "phone": "9820112233",
    "fcmToken": "optional-android-fcm-token"
  }
  ```
- **Security**: `role` is never accepted from the request body. The backend resolves `ADMIN` or `CUSTOMER` from trusted server records (`ADMIN_BOOTSTRAP_UIDS`, custom claims, or `users/{uid}`).

### 3. Get Current Authenticated Profile
- **GET** `/api/v1/users/me`
- **Access**: Authenticated (`Authorization: Bearer <firebase-id-token>`)
- **Response**: `UserProfileResponse` merged from `users/{uid}` and (for customers) `customer_profiles/{uid}`.

### 4. Today's Published Menu
- **GET** `/api/v1/menus/today`
- **Access**: Public
- **Response**: Today's date (IST), Firestore availability flag, published `daily_menus`, and available `food_items`.

### 5. Admin Dashboard Overview
- **GET** `/api/v1/admin/dashboard`
- **Access**: **ADMIN role required** (`401` if unauthenticated, `403` if `CUSTOMER`).
- **Response**: Today's order count, pending cash orders count, and estimated cash collection in INR.

---

## Scaffolded Phase 2 Module Endpoints

The following endpoints exist as typed scaffolds wired to Firestore repositories for Phase 2 expansion:
- `GET /api/v1/orders/me` (Authenticated)
- `GET /api/v1/subscriptions/plans` (Authenticated)
- `GET /api/v1/payments/me` (Authenticated)
- `GET /api/v1/attendance/me` (Authenticated)
- `GET /api/v1/notifications/me` (Authenticated)
- `GET /api/v1/feedback/me` (Authenticated)
