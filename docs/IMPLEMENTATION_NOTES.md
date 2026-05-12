# MamaCare+ Implementation & Deployment Notes

This document provides a technical roadmap for transitioning MamaCare+ from a local development environment to a fully functional, production-ready application.

## 1. Backend & API Strategy

Currently, the app uses a local `UserViewModel` for state management. To launch online:

- **Authentication:** Transition from local logic to **Firebase Authentication** or **Auth0**. This will handle secure sign-ups, logins, and password resets.
- **Database:** Replace the in-memory `visitNotes` and `user` state with **Cloud Firestore** (NoSQL) or a **PostgreSQL** database hosted on AWS/Google Cloud.
- **API Layer:** Develop a REST or GraphQL API (using Ktor or Spring Boot) to handle:
    - Syncing user health data.
    - Fetching the weekly pregnancy knowledge base.
    - Logging AI Risk assessments.
- **Base URL:** Ensure all network calls use an environment variable for the base URL (e.g., `https://api.mamacareplus.com`).

## 2. AI Risk Engine Deployment

The current AI logic is client-side in `ChatScreen.kt` and `RiskScreen.kt`. For real-world use:

- **Server-Side Processing:** Move complex NLP and risk classification to the backend to allow for model updates without app releases.
- **Privacy:** Ensure all health-related queries sent to the AI are encrypted in transit (TLS) and anonymized where possible (HIPAA compliance considerations).

## 3. Real-World Notifications

- **Service:** Integrate **Firebase Cloud Messaging (FCM)** for reliable cross-platform push notifications.
- **Logic:** Move the ANC schedule triggers to a server-side "Worker" or "Cron Job" to send reminders even if the app hasn't been opened recently.

## 4. Production Checklist

- [ ] **Security:** Implement SSL Pinning and ProGuard/R8 obfuscation.
- [ ] **Analytics:** Integrate Firebase Analytics to track feature usage (e.g., how often the Risk Meter is used).
- [ ] **Error Logging:** Use **Sentry** or **Firebase Crashlytics** to monitor production crashes.
- [ ] **App Store Assets:** Prepare screenshots, privacy policy URL (linking to `PrivacyPolicyScreen.kt` content), and support contact info.

## 5. Deployment Commands

```bash
# Generate Production Signed Bundle (Android)
./gradlew :app:bundleRelease

# Run Unit Tests before deployment
./gradlew test
```

*Last updated: April 2024*
