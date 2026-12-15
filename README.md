# KokanKatta (कोकण कट्टा)

> **कोकणची चव, घराची आठवण!**

**KokanKatta** is a food mess management Android application built for **Mess Kaku**, a traditional homemade Konkani food business inspired by the Konkan region of Maharashtra, India.

This repository is the **initial full-stack project foundation** organized as a clean monorepo separating the React Native (Expo) mobile app, the Java Spring Boot backend, Firebase security/index configuration, and architecture documentation.

---

## Monorepo Structure

```text
KokanKatta/
├── kokankatta-frontend/   # React Native + Expo + TypeScript Android app
├── kokankatta-backend/    # Java 21 + Spring Boot 3.x REST API & Firebase Admin integration
├── firebase/              # Firestore Security Rules, composite indexes, Storage rules
├── docs/                  # Architecture, Firebase setup, API docs, dev guidelines
├── .gitignore
└── README.md
```

---

## Roles & Core Capabilities

- **ADMIN (Mess Kaku / Staff)**:
  - Dashboard overview (pending orders, active subscriptions, cash collection summary)
  - Daily menu management (Lunch & Dinner thalis, availability, pricing)
  - Order lifecycle management
  - Customer, subscription, attendance, and cash ledger modules (scaffolded for Phase 2+)
- **CUSTOMER**:
  - Home dashboard with today's Konkani Lunch & Dinner highlights
  - Browse daily menus and view dish details
  - Orders, monthly mess subscription status, cash payment history, and profile

---

## Technology Stack

| Layer | Technologies |
| --- | --- |
| **Mobile Frontend** | React Native, Expo, TypeScript (strict), React Navigation, Axios, TanStack Query, React Hook Form, Zod, Firebase JS SDK, Lucide React Native |
| **Backend API** | Java 21, Spring Boot 3.x, Maven, Spring Web, Spring Security, Firebase Admin SDK, Google Cloud Firestore, Bean Validation, Lombok, Springdoc OpenAPI, Actuator |
| **Database & Cloud** | Firebase Authentication, Cloud Firestore (only database — no SQL/JPA), Firebase Storage, Firebase Cloud Messaging (FCM) |

---

## Quick Start

1. **Configure Firebase**: Follow [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md) to create a Firebase project, enable Auth/Firestore/Storage/FCM, and obtain your web config & Admin SDK service account JSON.
2. **Run Backend**: See [kokankatta-backend/README.md](kokankatta-backend/README.md).
3. **Run Frontend**: See [kokankatta-frontend/README.md](kokankatta-frontend/README.md).

---

## Documentation

- [System Architecture](docs/ARCHITECTURE.md)
- [Firebase Setup & Firestore Schema](docs/FIREBASE_SETUP.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Development Guidelines](docs/DEVELOPMENT_GUIDELINES.md)
