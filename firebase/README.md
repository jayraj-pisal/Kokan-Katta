# KokanKatta Firebase Configuration

This directory contains Firebase project rules and index definitions:

- `firestore.rules` — Cloud Firestore Security Rules (default-deny, customer self-isolation, immutable user roles, backend-mediated business writes).
- `firestore.indexes.json` — Composite indexes for `daily_menus`, `orders`, `subscriptions`, `meal_attendance`, `payments`, and `notifications`.
- `storage.rules` — Firebase Storage Security Rules for menu photos and user avatars (5 MB image cap).

## Deploying Rules & Indexes

```bash
firebase login
firebase use <your-firebase-project-id>
firebase deploy --only firestore:rules,firestore:indexes,storage
```

See [../docs/FIREBASE_SETUP.md](../docs/FIREBASE_SETUP.md) for the complete Firebase setup guide and Firestore collection schemas.
