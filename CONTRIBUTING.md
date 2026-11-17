# Contributing to CampusChowk Android

Thank you for your interest in contributing to CampusChowk! Whether you are fixing a bug, adding a new feature, improving documentation, or writing tests, your contributions are welcome.

This guide provides all the information required to configure your local development environment, set up Firebase, build and run the app from source, run tests, and submit your pull requests.

---

## Table of Contents

1. [Code of Conduct & Expectations](#code-of-conduct--expectations)
2. [Development Requirements](#development-requirements)
3. [Getting Started](#getting-started)
4. [Firebase Setup & Configuration](#firebase-setup--configuration)
5. [Building and Running](#building-and-running)
6. [Testing & Quality Assurance](#testing--quality-assurance)
7. [Security](#security)
8. [Source Map & Architecture](#source-map--architecture)
9. [Contribution Workflow](#contribution-workflow)
10. [Coding Guidelines & Best Practices](#coding-guidelines--best-practices)

---

## Code of Conduct & Expectations

- Be respectful and constructive in all discussions, issues, and pull requests.
- Provide clear, descriptive commit messages and PR descriptions.
- Ensure all tests pass before requesting review.
- Never commit private secrets, service account credentials, API tokens, or production user data.

---

## Development Requirements

To build the project and contribute to development, make sure your machine meets the following prerequisites:

- **Android Studio**: Android Studio Ladybug (or newer recommended)
- **Android SDK**: Platform API Level 37 and SDK Build Tools installed via SDK Manager
- **JDK**: Java Development Kit (JDK) 11 compatible with the project's Gradle configuration
- **Target Device / Emulator**: Android emulator (with Google Play) or physical device running Android 7.0+ (API Level 24+)
- **Node.js & npm**: Node.js v18+ and npm for Firebase CLI tools and emulators
- **Firebase CLI**: `firebase-tools` for backend rules, indexes, and local Firebase emulators
- **Git**: For version control

---

## Getting Started

1. **Fork the Repository**:
   Fork the repository on GitHub to your own account.

2. **Clone the Repository**:
   ```bash
   git clone https://github.com/flurry101/campuschowk.git
   cd campuschowk
   ```

3. **Open in Android Studio**:
   - Launch Android Studio.
   - Choose **File > Open...** and select the repository root directory (`campuschowk`).
   - Allow Gradle to sync dependencies.

---

## Firebase Setup & Configuration

CampusChowk uses Firebase Authentication, Cloud Firestore (named database `campuschowk`), and Firebase Storage. To run and debug the app locally against Firebase:

### Step 1: Create or Connect a Firebase Project
- Open the [Firebase Console](https://console.firebase.google.com/).
- Use your own development Firebase project or access `campuschowk-android-20261111` if you have project collaborator permissions.

### Step 2: Configure Authentication Providers
In Firebase Console > **Authentication > Sign-in method**:
- Enable **Email/Password**.
- Enable **Google** sign-in.

### Step 3: Register the Android App
- Register Android package: `com.example.campuschowk`
- Download the generated `google-services.json` file into the `app/` directory (`app/google-services.json`).

### Step 4: Add SHA Fingerprints
- Generate your local debug keystore SHA-1 and SHA-256 fingerprints:
  ```powershell
  # Windows PowerShell
  keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
  ```
  ```bash
  # macOS / Linux
  keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
  ```
- Add both SHA-1 and SHA-256 fingerprints to your Android app configuration in the Firebase Console.
- Re-download the updated `google-services.json` and place it in `app/`.

### Step 5: Provision Firestore and Storage
- Ensure Cloud Firestore is enabled in region `asia-south1` with the named database `campuschowk`.
- Enable Firebase Storage. *(Note: Cloud Storage use can incur charges under the Blaze plan. For local tests, use the Firebase Emulators).*

### Step 6: Configure Environment Variables
Copy the template configuration file:
```bash
cp app/.env.example app/.env
```
Populate `app/.env` with your project configuration:
```env
FIREBASE_PROJECT_ID=your-firebase-project-id
FIRESTORE_DATABASE_ID=campuschowk
FIREBASE_STORAGE_BUCKET=your-firebase-project-id.appspot.com
```

### Security & Privacy Rules
> [!IMPORTANT]
> - Never commit `app/google-services.json`, `app/.env`, signing keystores, service account files, or credentials to version control.
> - Client configuration is public on the client device; all authorization and security must be enforced through Firebase Security Rules.
> - Never embed service account keys or administrative private keys in the APK.

### Firebase CLI & Rules Deployment
Install and authenticate with the Firebase CLI:
```powershell
npx -y firebase-tools@latest login
```

To review and deploy Firestore and Storage security rules and query indexes:
```powershell
firebase deploy --only "firestore,storage" --project campuschowk-android-20261111
```

---

## Building and Running

### Via Android Studio
1. Select the `app` run configuration in the toolbar.
2. Select your connected emulator or physical device.
3. Click **Run** (`Shift + F10`) or **Debug** (`Shift + F9`).

### Via Command Line

**On Windows (PowerShell):**
```powershell
# Assemble debug APK
.\gradlew.bat :app:assembleDebug

# Install debug APK on connected device/emulator
.\gradlew.bat :app:installDebug
```

**On macOS / Linux:**
```bash
# Assemble debug APK
./gradlew :app:assembleDebug

# Install debug APK on connected device/emulator
./gradlew :app:installDebug
```

---

## Testing & Quality Assurance

CampusChowk has a testing suite including unit tests and emulator-backed instrumentation tests.

### 1. JVM Unit Tests
Run local unit tests (JUnit / Mockito):

**Windows (PowerShell):**
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

**macOS / Linux:**
```bash
./gradlew :app:testDebugUnitTest
```

### 2. Firebase Emulators
For integration and connected tests, run local Firebase Emulators so you do not touch production data or incur cloud costs.

In a separate terminal window, launch the Auth, Firestore, and Storage emulators:

**Windows (PowerShell):**
```powershell
firebase emulators:start --only "auth,firestore,storage" --project campuschowk-android-20261111
```

**macOS / Linux:**
```bash
firebase emulators:start --only auth,firestore,storage --project campuschowk-android-20261111
```

*Emulator ports on localhost / `10.0.2.2`:*
- **Auth**: `9198`
- **Firestore**: `8180`
- **Storage**: `9299`
- **UI Hub**: `4000`

### 3. Connected Android Instrumentation Tests
Launch an Android emulator, ensure Firebase Emulators are running, then execute:

**Windows (PowerShell):**
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest -PuseFirebaseEmulators=true
```

**macOS / Linux:**
```bash
./gradlew :app:connectedDebugAndroidTest -PuseFirebaseEmulators=true
```

*What the test suite covers:*
- Listing form validation and input sanitization.
- Feed filtering, error states, empty states, and subscription cancellation.
- User account creation, authentication flows, and token retrieval.
- Firestore security rules denial for unverified listing writes.
- Storage denial for unauthenticated uploads.
- Firestore cache behavior when network is disabled.
- End-to-end UI navigation (Splash, Browse, Profile, and Sign-up screens).

### 4. Manual Testing
- **Google Sign-In**: Google Credential Manager requires a physical device or emulator with Google Play services and valid OAuth/SHA fingerprints. Perform a manual smoke test to verify sign-in, token retrieval, and sign-out. Never log or share access tokens.

---

## Security

CampusChowk enforces some strict data security policies:
- Client configuration files (`app/google-services.json` and `app/.env`) are kept out of version control.
- Authorization and access controls are strictly enforced server-side using [firestore.rules](firestore.rules) and [storage.rules](storage.rules).
- Never commit private keys, service account credentials, or secrets to the repository.

**If you discover a security vulnerability, please report it responsibly by opening a private security advisory or contacting the maintainers.**

---

## Source Map & Architecture

```
campuschowk/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/campuschowk/
│   │   │   │   ├── MainActivity.java           # Main activity handling screen transitions
│   │   │   │   ├── BrowseFragment.java         # Feed with search, category & type filters, and sorting
│   │   │   │   ├── CreateFragment.java         # Listing creation form with image picker
│   │   │   │   ├── ListingDetailFragment.java  # Item details, seller contact, and donation requests
│   │   │   │   ├── ProfileFragment.java        # User profile, sign-out, and "My Listings" management
│   │   │   │   ├── LoginFragment.java          # Email/password authentication and Google Sign-In
│   │   │   │   ├── ListingFeedViewModel.java   # Feed state and filter/sort handling
│   │   │   │   ├── ListingFormValidator.java   # Input validation for listing creation
│   │   │   │   ├── ListingImageLoader.java     # Image loading helper
│   │   │   │   └── data/
│   │   │   │       ├── FirebaseAuthRepository.java    # Auth state and user operations
│   │   │   │       ├── FirebaseListingRepository.java # Firestore listings CRUD and queries
│   │   │   │       ├── ListingPhotoStorage.java       # Firebase Storage photo uploads/downloads
│   │   │   │       └── FirebaseModules.java           # Hilt dependency injection providers
│   │   │   └── res/
│   │   │       ├── layout/                     # XML screen layouts and listing card views
│   │   │       └── values/                     # Strings, colors, styles, and themes
│   │   ├── test/                               # JVM Unit tests (validation, ViewModel state)
│   │   └── androidTest/                        # Instrumented UI and emulator integration tests
│   ├── build.gradle.kts                        # App build configuration and dependencies
│   ├── .env.example                            # Environment template for Firebase parameters
│   └── google-services.json                    # Firebase Android configuration (git-ignored)
├── firestore.rules                             # Firestore security and authorization rules
├── firestore.indexes.json                      # Firestore composite query indexes
├── storage.rules                               # Firebase Storage security rules
├── firebase.json                               # Firebase CLI emulator and deployment configuration
└── .firebaserc                                 # Firebase project aliases
```

---

## Contribution Workflow

We follow standard GitHub Flow:

1. **Create an Issue**: Before submitting major changes or features, open an issue to discuss your proposal with maintainers.
2. **Branch from `main`**:
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/issue-description
   ```
3. **Make Your Changes**: Keep changes atomic, focused, and well-tested.
4. **Run Verification**: Ensure your code builds cleanly and all tests pass:
   ```powershell
   .\gradlew.bat check
   .\gradlew.bat :app:testDebugUnitTest
   ```
5. **Commit Your Changes**: Write descriptive commit messages:
   ```bash
   git commit -m "feat(feed): add price sorting option for listings"
   ```
6. **Push and Open a Pull Request**:
   ```bash
   git push origin feature/your-feature-name
   ```
   Open a PR against the `main` branch. Provide a clear summary of what was changed and link any relevant issues.

---

## Coding Guidelines & Best Practices

Please follow the official coding and architectural standards when contributing to this repository:

### 1. Code Style & Conventions
- **Java Style**: Follow the [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html) and [AOSP Java Code Style Rules](https://source.android.com/docs/setup/contribute/code-style). Use standard 4-space indentation, standard camelCase for members and methods, and PascalCase for types.
- **Commit Messages**: Follow the [Conventional Commits Specification](https://www.conventionalcommits.org/) (e.g. `feat:`, `fix:`, `refactor:`, `test:`, `docs:`) to maintain clean, readable git logs.
- **Branching & PRs**: Follow [GitHub Flow](https://docs.github.com/en/get-started/using-github/github-flow) by branching from `main`, keeping PRs scoped and reviewable, and referencing relevant issues.

### 2. Architecture & Design Patterns
- **Application Architecture**: Adhere to the official [Android Guide to App Architecture](https://developer.android.com/topic/architecture). Maintain strict separation of concerns between UI Controllers (Activities/Fragments) and the Data Layer.
- **State & ViewModel**: Use [Android ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) and [LiveData](https://developer.android.com/topic/libraries/architecture/livedata) to manage UI state across configuration changes without leaking views or activities.
- **Dependency Injection**: Use [Hilt for Android](https://developer.android.com/training/dependency-injection/hilt-android) for injecting dependencies, database instances, and repositories instead of manual singletons.

### 3. Lifecycle & Resource Management
- **Lifecycle Awareness**: Follow [Handling Lifecycles with Lifecycle-Aware Components](https://developer.android.com/topic/libraries/architecture/lifecycle). Ensure Firestore real-time listeners (`ListenerRegistration.remove()`) and observers are detached when fragments or views are destroyed.
- **Android Resources**: Follow the official guide on [Providing Resources](https://developer.android.com/guide/topics/resources/providing-resources) and [Localization](https://developer.android.com/guide/topics/resources/localization). Store all user-facing text in `res/values/strings.xml` and colors in `res/values/colors.xml`. Never hardcode raw strings or colors in Java classes or XML layouts.

### 4. Firebase & Backend Security
- **Data Access Layer**: Follow the [Firebase Android SDK Guide](https://firebase.google.com/docs/android/setup). Keep all Firestore queries, Storage transfers, and Auth calls isolated within repository classes under `com.example.campuschowk.data`. Never call Firebase APIs directly from UI fragments.
- **Security Rules**: Review the [Cloud Firestore Security Rules Documentation](https://firebase.google.com/docs/firestore/security/get-started) and [Firebase Storage Security Rules Documentation](https://firebase.google.com/docs/storage/security). Never attempt to handle authorization checks in client code that should be guarded by security rules, and never embed credentials or service accounts in the client app.

### 5. Testing Standards
- **Testing Pyramid**: Follow the [Android Guide to Testing Apps](https://developer.android.com/training/testing). Write JVM unit tests for business logic, validators, and ViewModels, and run instrumentation tests using the [Firebase Emulator Suite](https://firebase.google.com/docs/emulator-suite) for database and authentication integration verification.
