# KokanKatta Backend API Documentation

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

## Core & Customer Endpoints

- **GET** `/api/v1/health` (Public) — Backend status and Firebase/Firestore initialization state.
- **POST** `/api/v1/auth/verify` (Authenticated) — Verify Firebase ID token, provision `users/{uid}` and `customer_profiles/{uid}` atomically, and resolve trusted `ADMIN` or `CUSTOMER` role.
- **GET** `/api/v1/users/me` (Authenticated) — Fetch merged `UserProfileResponse`.
- **PUT** `/api/v1/users/me` (Authenticated) — Update profile (`fullName`, `phone`, `address`, `mealPreference`, `age`, `gender`, `avatarUrl`) atomically.
- **POST** `/api/v1/users/me/fcm-token` (Authenticated) — Register or refresh Android FCM device token.
- **GET** `/api/v1/menus/today` (Public) — Today's published `daily_menus` and available `food_items` (auto-seeds starter catalog when Firestore is empty).
- **GET** `/api/v1/orders/me` (Authenticated) — Customer's cash orders sorted newest-first.
- **POST** `/api/v1/orders` (Authenticated) — Place a cash-only meal order (server looks up authoritative dish prices from `food_items`).
- **POST** `/api/v1/orders/{orderId}/cancel` (Authenticated) — Cancel customer's own order before `READY` stage.
- **GET** `/api/v1/subscriptions/plans` (Public) — Active monthly mess plans (`Lunch + Dinner`, `Lunch-Only`, `Dinner-Only`).
- **GET** `/api/v1/subscriptions/me` (Authenticated) — Active or latest customer subscription pass.
- **POST** `/api/v1/subscriptions/subscribe` (Authenticated) — Request/create a monthly cash subscription and link `customer_profiles/{uid}.activeSubscriptionId`.
- **GET** `/api/v1/attendance/me` (Authenticated) — Meal attendance records (`CONSUMED`, `SKIPPED`, `HOLIDAY`).
- **POST** `/api/v1/attendance/skip` (Authenticated) — Skip or restore an upcoming meal slot.
- **POST** `/api/v1/attendance/scan` (Authenticated) — Verify Mess Kaku counter QR payload and atomically mark `CONSUMED` + decrement `remainingMeals`.
- **GET** `/api/v1/payments/me` (Authenticated) — Cash payment receipts ledger.
- **GET** `/api/v1/payments/me/summary` (Authenticated) — Pending cash balance and receipt history.
- **GET** `/api/v1/notifications/me` (Authenticated) — Customer notifications.
- **PATCH** `/api/v1/notifications/{notificationId}/read` (Authenticated) — Mark notification as read.
- **GET** `/api/v1/feedback/me` & **POST** `/api/v1/feedback` (Authenticated) — View and submit meal ratings (`1..5`).
- **POST** `/api/v1/media/signature` (Authenticated) — Generate signed Cloudinary upload parameters for customer avatars (`AVATAR`) or admin dish photos (`DISH`, `ADMIN` role required).

---

## Admin Endpoints (`ADMIN` role required)

- **GET** `/api/v1/admin/dashboard` — Today's order count, pending cash count, and estimated cash collection.
- **GET** `/api/v1/admin/menus/items` — List all catalog dishes.
- **POST** `/api/v1/admin/menus/items` — Create or update a dish.
- **PATCH** `/api/v1/admin/menus/items/{itemId}/availability` — Toggle availability and remaining count.
- **GET** `/api/v1/admin/orders` — List all customer orders.
- **PATCH** `/api/v1/admin/orders/{orderId}/status` — Advance order status and record a `CashPayment` receipt when settled.
- **POST** `/api/v1/admin/subscriptions/{subscriptionId}/mark-paid` — Confirm cash payment and generate receipt.
