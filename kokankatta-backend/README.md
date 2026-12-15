# KokanKatta Backend (Spring Boot 3 + Firebase Admin + Cloud Firestore)

Backend REST API for **KokanKatta** (Mess Kaku – *कोकणची चव, घराची आठवण!*).

## Tech Stack

- **Java 21** (Maven)
- **Spring Boot 3.3.5** (Web, Validation, Security, Actuator)
- **Firebase Admin SDK 9.3.0** (Auth token verification, Cloud Firestore, Firebase Storage, FCM)
- **Springdoc OpenAPI / Swagger UI**

> **Database Policy**: Cloud Firestore is the **only** primary database. There is no SQL, JPA, Hibernate, MySQL, PostgreSQL, or MongoDB configuration.

---

## Environment Configuration

1. Copy `.env.example` to `.env` (never commit `.env` or service account JSON files).
2. Download a Firebase Admin SDK service account JSON file from Firebase Console → *Project Settings → Service Accounts* and place it outside Git tracking (for example `./secrets/firebase-service-account.json`).
3. Set the environment variables:

```bash
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
FIREBASE_SERVICE_ACCOUNT_PATH=./secrets/firebase-service-account.json
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_STORAGE_BUCKET=your-firebase-project-id.appspot.com
CORS_ALLOWED_ORIGINS=http://localhost:8081,http://localhost:19006
ADMIN_BOOTSTRAP_UIDS=
```

---

## Running Locally

```bash
cd kokankatta-backend
mvn spring-boot:run
```

Or build and run the JAR:

```bash
mvn clean package
java -jar target/kokankatta-backend-0.1.0-SNAPSHOT.jar
```

---

## Initial Endpoints

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/v1/health` | Public | Backend & Firebase initialization status |
| `GET` | `/api/v1/menus/today` | Public | Today's published lunch/dinner menu |
| `POST` | `/api/v1/auth/verify` | Authenticated | Verify Firebase ID token & resolve trusted role |
| `GET` | `/api/v1/users/me` | Authenticated | Current user profile & role |
| `GET` | `/api/v1/admin/dashboard` | `ADMIN` only | Mess Kaku Admin dashboard overview |

Swagger UI (dev profile): `http://localhost:8080/swagger-ui.html`
