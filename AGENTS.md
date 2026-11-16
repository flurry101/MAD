# CampusChowk Android

This repository contains the CampusChowk Android app in `app/`, built with Java, Android Views, and Gradle.

## Firebase

- Android Firebase client configuration lives in `app/google-services.json`.
- Local non-secret Firebase project/database/bucket values belong in `app/.env`; use `app/.env.example` as the template.
- Keep `app/.env` and `app/google-services.json` out of version control.
- Firebase Auth, Firestore, and Storage are used by the Android app.
- Backend rules and indexes are in `firestore.rules`, `storage.rules`, and `firestore.indexes.json`; emulator ports and Firebase CLI configuration are in `firebase.json`.
- Never add service account credentials or private keys to the app. Enforce access in Firebase Security Rules.

## Android development

- Open this repository root in Android Studio and use the `app` run configuration.
- Use the Gradle wrapper (`gradlew` / `gradlew.bat`) for builds and tests.
- Keep Android application code and resources under `app/src/`.
- Do not add a separate web application or web build toolchain to this repository.
