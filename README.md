# CampusChowk Android

CampusChowk is a Java Android app for campus resale and donations. The frontend uses XML layouts, fragments, and a lifecycle-aware feed ViewModel. Firebase Authentication handles email/password and Google sign-in; the named Firestore database `campuschowk` stores listings and requests; Firebase Storage stores optional listing photos.

## Requirements

- Android Studio with Android SDK Platform 37 and Build Tools
- JDK 11 compatible with the project Gradle setup
- Android emulator or device (API 24+)
- Node.js/npm and Firebase CLI for backend rules and emulators
- Access to Firebase project `campuschowk-android-20261111`

## Firebase setup

1. Enable Email/Password and Google providers in Firebase Console > Authentication.
2. Register Android package `com.example.campuschowk`; download `google-services.json` into `app/`.
3. Add the debug and release signing SHA-1/SHA-256 fingerprints to the Firebase Android app, then download the updated config.
4. Confirm the named Firestore database `campuschowk` in `asia-south1` and Firebase Storage are provisioned. This project is on the Blaze plan; storage use can incur charges.
5. Copy `app/.env.example` to `app/.env` and set the Firebase project ID, Firestore database ID, and Storage bucket to match `google-services.json`.

Never commit `app/google-services.json`, `app/.env`, signing keys, service account files, or user credentials. Firebase Android client configuration is not a server secret. Authorization must stay in Firebase Security Rules; never put service account keys or private credentials in the APK.

Install/sign into Firebase CLI:

```powershell
npx -y firebase-tools@latest login
```

Deploy backend rules/indexes only after reviewing the changes:

```powershell
firebase deploy --only "firestore,storage" --project campuschowk-android-20261111
```

## Build and run

Open the repository root in Android Studio, allow Gradle sync, select the `app` configuration, and launch an emulator/device.

PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

## Tests

Run JVM unit tests:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Start the local Auth, Firestore, and Storage emulators in a separate terminal. Keep the comma-separated `--only` value quoted in PowerShell:

```powershell
firebase emulators:start --only "auth,firestore,storage" --project campuschowk-android-20261111
```

Then run connected tests on an Android emulator:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest -PuseFirebaseEmulators=true
```

The test build routes the app to emulators at `10.0.2.2`: Auth `9198`, Firestore `8180`, Storage `9299`. The debug network security config permits cleartext only to that emulator host. The emulator switch defaults off; release builds never select the emulators.

Tests cover listing form validation, feed filtering/error/empty states and subscription cancellation, email account creation/sign-in and token retrieval, Firestore rule denial for unverified listing writes, unauthenticated Storage write denial, cached offline feed reads, and splash/browse/profile/sign-up UI flows. Local emulator tests do not use production Firebase data.

Google Credential Manager needs a real Google account and correctly registered OAuth/signing configuration, so Google account chooser completion is a manual smoke test. On a test device with Google Play services, check Google sign-in, sign-out, and provider configuration. Do not log or share ID/access tokens.

## App behavior and data

- Signup validates passphrases at 15–128 characters in the client and sends email verification. Verified users can publish; Google tokens go directly to Firebase Authentication’s SDK.
- Firebase SDK owns session/token caching; app code does not store raw tokens. Android backup is disabled.
- Firestore rules default deny, validate exact document fields/types/size limits, check verified identity and owner UID, and keep donation requests private. Feed reads are limited to 50 and its listener is removed with the ViewModel.
- Firestore SDK cache supports offline cached reads. There is no custom WorkManager upload queue or conflict-resolution service.
- Listing photos are optional. Missing/unavailable photos display text; there are no placeholder listing images. Upload rules restrict owner path, verified accounts, image MIME metadata, and size to 6 MiB.
- Seller email is kept out of public listing documents, but any verified account that knows a public listing ID can read its contact document. See the security audit findings in the project task notes; a contact request/relay workflow is the stronger long-term privacy boundary.

## Source map

- `app/src/main/res/layout`: XML screens and listing item layouts
- `app/src/main/java/com/example/campuschowk`: activity, fragments, feed state/ViewModel, validator, image loader
- `app/src/main/java/com/example/campuschowk/data`: Firebase Auth, listing and photo repositories, Hilt bindings
- `app/src/test`: JVM unit tests
- `app/src/androidTest`: emulator-backed SDK and Espresso tests
- `firestore.rules`, `firestore.indexes.json`, `storage.rules`: backend authorization and query indexes
