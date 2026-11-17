## CampusChowk Android

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![Language](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-amber.svg)](https://firebase.google.com)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-blue.svg)](CONTRIBUTING.md)

CampusChowk is a marketplace application for college campuses. It allows students to buy, sell, or donate items such as textbooks, electronics, furniture, and stationery within their campus community.

The frontend is built using Java, Android Views, XML layouts. The backend uses Firebase Authentication (Email/Password and Google Sign-In), Cloud Firestore, for public listings and donation requests, and Firebase Storage for item photos.

---

## Features

- **Browse & Search Listings**: Browse campus listings with real-time updates, keyword search, category filtering (Books, Electronics, Clothing, Furniture, Stationery, Sports, Accessories, Others), type filtering (For Sale vs. Free / Donate), and sorting by price or recency.
- **Listing Creation**: Publish items with a title, description, category, condition rating (Like new, Good, Fair, Used), price, and an optional cover photo.
- **Contact & Donation Requests**: For resale items, buyers can open their email client to contact the seller directly. For donation items, verified users can submit a request directly to the item owner.
- **Profile & Listing Management**: View your account details, manage your active listings, or mark items as passed on when no longer available.
- **Authentication**: Supports Email/Password registration/sign-in and Google Sign-In via Google Credential Manager.
- **Security Enforced at Backend**: Firebase Security Rules ensure only verified email accounts can publish listings, request items, or upload photos.

---

## Tech Stack & Architecture

- **Language & UI**: Java, Android Views, XML Layouts, Material Design components
- **Architecture**: Model-View-ViewModel (MVVM) with Android Architecture Components (Lifecycle, ViewModel, LiveData)
- **Dependency Injection**: Hilt / Dagger
- **Backend Services**:
  - **Firebase Authentication**: Email/Password and Google Sign-In
  - **Cloud Firestore**: Real-time document database with named instance `<dbname>`
  - **Firebase Storage**: Cloud storage bucket for listing photos
- **Testing**: JUnit 4 unit tests, Espresso UI tests, and local Firebase Emulators

---

## Requirements for Running the App

To install and run CampusChowk on an Android device or emulator, the following runtime environment is required:

- **Android OS**: Android 7.0 (Nougat, API Level 24) or higher.
- **Google Play Services**: Required on the device/emulator to enable Google Sign-In (via Credential Manager).
- **Network Connection**: An active internet connection (Wi-Fi or cellular) for authenticating with Firebase, loading listings, and uploading photos.
- **Permissions**:
  - `INTERNET` and `ACCESS_NETWORK_STATE`: Required for network requests and connectivity monitoring.
  - Photo picker access: Used when attaching photos to listings.

> [!NOTE]
> For building the app from source, configuring your own Firebase backend, or setting up the developer toolchain, see the complete guide in [CONTRIBUTING.md](CONTRIBUTING.md).

---

## Running the App

### Option 1: Install a Pre-built Debug APK
If you have access to a built APK:
```bash
adb install -r app-debug.apk
```

### Option 2: Run via Android Studio
If you have already cloned the repository and configured the development environment:
1. Open the project root in Android Studio.
2. Connect an Android device or start an emulator (API 24+ with Google Play).
3. Select the `app` run configuration and click **Run** (`Shift + F10`).

---

## Contributing & Development Setup

Contributions are welcome from the community, whether you want to improve features, fix bugs, enhance UI/UX, or add tests, help is appreciated.

For full developer instructions, including:
- **Development environment prerequisites** (Android SDK 37, JDK 11, Node.js, Firebase CLI)
- **Firebase configuration** (`google-services.json`, `.env`, SHA keys, named Firestore setup)
- **Building from source** using Gradle (`gradlew` / `gradlew.bat`)
- **Running tests** (Unit tests, Firebase Emulators, connected Espresso tests)
- **Source Map & Project Structure**
- **Contribution workflow** and Pull Request guidelines

👉 **Please read [Contributing Guide (CONTRIBUTING.md)](CONTRIBUTING.md)**.

---

## License

This project is licensed under the terms of the open-source license applicable to this repository. See the [LICENSE](LICENSE) file for details.
