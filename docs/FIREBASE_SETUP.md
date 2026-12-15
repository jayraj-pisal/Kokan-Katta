# Firebase Setup & Cloud Firestore Schema Guide

This guide explains how to connect **KokanKatta** to a real Firebase project and documents the expected **Cloud Firestore** collections.

---

## 1. Create & Configure Your Firebase Project

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a project (e.g., `kokankatta-mess`).
2. **Enable Firebase Authentication**:
   - Open *Build → Authentication → Sign-in method*.
   - Enable **Email/Password**.
3. **Create Cloud Firestore Database**:
   - Open *Build → Firestore Database → Create database*.
   - Choose a region close to users (e.g., `asia-south1` Mumbai) and start in production mode.
4. **Enable Firebase Storage**:
   - Open *Build → Storage → Get started* in the same region.
5. **Firebase Cloud Messaging (FCM)**:
   - Enabled automatically with Firebase projects. For Android builds, download `google-services.json` from *Project Settings → Your apps → Android app* (`com.kokankatta.app`).

---

## 2. Configure Credentials Locally (Never Commit Secrets)

### Frontend (`kokankatta-frontend/.env`)
Register a **Web App** in Firebase Console (used by the Firebase JS SDK in Expo) and copy the config values into `kokankatta-frontend/.env`:

```env
EXPO_PUBLIC_API_BASE_URL=http://10.0.2.2:8080/api/v1
EXPO_PUBLIC_FIREBASE_API_KEY=...
EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN=...
EXPO_PUBLIC_FIREBASE_PROJECT_ID=...
EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET=...
EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=...
EXPO_PUBLIC_FIREBASE_APP_ID=...
```

### Backend (`kokankatta-backend/.env`)
Generate a Service Account private key JSON in *Project Settings → Service Accounts → Generate new private key*. Save it outside version control (e.g., `kokankatta-backend/secrets/firebase-service-account.json`) and point `FIREBASE_SERVICE_ACCOUNT_PATH` to it.

---

## 3. Provisioning Admin Accounts Securely

Customer self-registration **always** assigns `role = CUSTOMER`. To create a Mess Kaku **ADMIN** account:
1. Create the user in Firebase Authentication (via Firebase Console or Admin SDK).
2. Either:
   - Add their Firebase UID to `ADMIN_BOOTSTRAP_UIDS` in backend environment variables, **or**
   - Set custom claim `{"role": "ADMIN"}` via Firebase Admin SDK and create `users/{uid}` with `role: "ADMIN"`, `active: true`.

---

## 4. Deploy Security Rules & Composite Indexes

```bash
cd firebase
firebase login
firebase use <your-firebase-project-id>
firebase deploy --only firestore:rules,firestore:indexes,storage
```

---

## 5. Cloud Firestore Collections Reference

> **Consistency Rule**: Use Firestore `WriteBatch` or `Transaction` whenever multiple related documents must be updated atomically (e.g., `users` + `customer_profiles` creation, `payments` + `orders` cash settlement, `meal_attendance` + `subscriptions.remainingMeals` decrement).

### 1. `users` (Document ID = Firebase `uid`)
| Field | Type | Description |
| --- | --- | --- |
| `uid` | `string` | Firebase Auth UID |
| `email` | `string` | User email address |
| `fullName` | `string` | Display name |
| `phone` | `string` | Contact phone number |
| `role` | `string` | `"ADMIN"` or `"CUSTOMER"` (server-managed) |
| `active` | `boolean` | Whether account is enabled |
| `fcmToken` | `string` | Latest Android FCM device token |
| `createdAt` | `string` | ISO-8601 timestamp |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 2. `customer_profiles` (Document ID = Firebase `uid`)
| Field | Type | Description |
| --- | --- | --- |
| `uid` | `string` | References `users/{uid}` |
| `fullName` | `string` | Customer full name |
| `phone` | `string` | 10-digit phone number |
| `address` | `string` | Delivery/pickup area |
| `mealPreference` | `string` | `"VEG"`, `"NON_VEG"`, or `"BOTH"` |
| `activeSubscriptionId` | `string \| null` | References `subscriptions/{id}` (backend-managed) |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 3. `food_items` (Document ID = Auto ID or slug)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Document ID |
| `name` | `string` | Dish name (English) |
| `marathiName` | `string` | Dish name in Marathi |
| `description` | `string` | Short dish description |
| `category` | `string` | `"THALI"`, `"CURRY"`, `"BREAD"`, `"DRINK"`, `"SWEET"` |
| `mealType` | `string` | `"LUNCH"`, `"DINNER"`, or `"BOTH"` |
| `priceInr` | `number` | Price in INR |
| `vegetarian` | `boolean` | Veg/Non-veg indicator |
| `available` | `boolean` | Availability toggle |
| `imageUrl` | `string` | Firebase Storage URL |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 4. `daily_menus` (Document ID = `{YYYY-MM-DD}_{LUNCH|DINNER}`)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Document ID |
| `menuDate` | `string` | ISO date `YYYY-MM-DD` |
| `mealSlot` | `string` | `"LUNCH"` or `"DINNER"` |
| `title` | `string` | Menu heading |
| `notes` | `string` | Mess Kaku kitchen note |
| `published` | `boolean` | Visible to customers when `true` |
| `foodItemIds` | `string[]` | References `food_items/{id}` |
| `updatedByUid` | `string` | Admin `uid` |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 5. `orders` (Document ID = Auto ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Order document ID |
| `customerUid` | `string` | References `users/{uid}` |
| `customerName` | `string` | Denormalized customer name |
| `orderDate` | `string` | ISO date `YYYY-MM-DD` |
| `mealSlot` | `string` | `"LUNCH"` or `"DINNER"` |
| `items` | `array` | List of `{ foodItemId, name, quantity, unitPriceInr }` |
| `totalAmountInr` | `number` | Order total in INR |
| `paymentMode` | `string` | Always `"CASH"` |
| `paymentStatus` | `string` | `"PENDING"` or `"PAID"` |
| `orderStatus` | `string` | `"PENDING"`, `"CONFIRMED"`, `"PREPARING"`, `"READY"`, `"DELIVERED"`, `"CANCELLED"` |
| `createdAt` | `string` | ISO-8601 timestamp |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 6. `subscription_plans` (Document ID = Plan ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Plan ID |
| `name` | `string` | Plan title (e.g., Monthly Lunch & Dinner Pass) |
| `mealCoverage` | `string` | `"LUNCH_ONLY"`, `"DINNER_ONLY"`, `"LUNCH_AND_DINNER"` |
| `durationDays` | `number` | Validity duration in days (e.g., 30) |
| `priceInr` | `number` | Monthly cash price in INR |
| `active` | `boolean` | Whether plan can be subscribed |

### 7. `subscriptions` (Document ID = Auto ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Subscription ID |
| `customerUid` | `string` | References `users/{uid}` |
| `planId` | `string` | References `subscription_plans/{id}` |
| `planName` | `string` | Plan display name |
| `startDate` | `string` | ISO date `YYYY-MM-DD` |
| `endDate` | `string` | ISO date `YYYY-MM-DD` |
| `totalMeals` | `number` | Total meals included |
| `remainingMeals` | `number` | Decremented via Firestore transaction on attendance |
| `status` | `string` | `"ACTIVE"`, `"PAUSED"`, `"EXPIRED"` |
| `paymentMode` | `string` | Always `"CASH"` |
| `paymentStatus` | `string` | `"PENDING"` or `"PAID"` |
| `updatedAt` | `string` | ISO-8601 timestamp |

### 8. `meal_attendance` (Document ID = `{subscriptionId}_{YYYY-MM-DD}_{LUNCH|DINNER}`)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Attendance record ID |
| `customerUid` | `string` | References `users/{uid}` |
| `subscriptionId` | `string` | References `subscriptions/{id}` |
| `mealDate` | `string` | ISO date `YYYY-MM-DD` |
| `mealSlot` | `string` | `"LUNCH"` or `"DINNER"` |
| `status` | `string` | `"CONSUMED"`, `"SKIPPED"`, `"HOLIDAY"` |
| `markedByUid` | `string` | Admin `uid` |
| `markedAt` | `string` | ISO-8601 timestamp |

### 9. `payments` (Document ID = Auto ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Payment ledger ID |
| `customerUid` | `string` | References `users/{uid}` |
| `referenceType` | `string` | `"ORDER"` or `"SUBSCRIPTION"` |
| `referenceId` | `string` | Target `orders/{id}` or `subscriptions/{id}` |
| `amountInr` | `number` | Cash amount collected in INR |
| `paymentMode` | `string` | Always `"CASH"` |
| `status` | `string` | `"PAID"` or `"VOID"` |
| `collectedByUid` | `string` | Admin `uid` who collected cash |
| `paidAt` | `string` | ISO-8601 timestamp |

### 10. `notifications` (Document ID = Auto ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Notification ID |
| `recipientUid` | `string` | Target `users/{uid}` |
| `title` | `string` | Notification title |
| `body` | `string` | Notification body |
| `type` | `string` | `"MENU"`, `"ORDER"`, `"SUBSCRIPTION"`, `"HOLIDAY"` |
| `read` | `boolean` | Read receipt flag |
| `createdAt` | `string` | ISO-8601 timestamp |

### 11. `feedback` (Document ID = Auto ID)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Feedback ID |
| `customerUid` | `string` | References `users/{uid}` |
| `orderId` | `string` | References `orders/{id}` owned by customer |
| `rating` | `number` | Integer `1..5` |
| `comment` | `string` | Optional feedback text (<= 500 chars) |
| `createdAt` | `string` | ISO-8601 timestamp |

### 12. `mess_holidays` (Document ID = `{YYYY-MM-DD}`)
| Field | Type | Description |
| --- | --- | --- |
| `id` | `string` | Holiday date string |
| `holidayDate` | `string` | ISO date `YYYY-MM-DD` |
| `reason` | `string` | Reason for mess closure |
| `affectedSlots` | `string[]` | `["LUNCH"]`, `["DINNER"]`, or both |
| `createdByUid` | `string` | Admin `uid` |
