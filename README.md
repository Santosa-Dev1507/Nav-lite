# NavLite 0.1.0

A free, local-only Android companion that reads Google Maps navigation notifications and republishes a simplified navigation notification. The phone's existing wearable companion app (Mi Fitness) is expected to forward the NavLite notification to a Redmi Watch 5 Lite.

## Current scope

- Android native app, Kotlin + Jetpack Compose.
- Minimum Android 8.0 (API 26); tested target scenario: Android 14 (API 34).
- Notification Listener filters only `com.google.android.apps.maps`.
- Heuristic parser for common Indonesian and English turn instructions and distances.
- Republishes one ongoing notification using a stable notification ID to reduce notification clutter.
- Test notification button for checking Mi Fitness forwarding.
- No account, subscription, license, backend, analytics, or location permission.

## Important limitation

NavLite does **not** connect to the watch over Bluetooth directly. It creates a normal Android notification. Mi Fitness must be configured to forward notifications from NavLite. Whether the Redmi Watch 5 Lite displays the arrow, distance, and multiline text exactly as intended depends on Mi Fitness firmware/app behavior and must be verified on the physical watch.

Google Maps notification text can differ by app version, language, route state, and device. The parser is heuristic in v0.1 and is not guaranteed to recognize every maneuver. A live route test is required before relying on it while driving. Do not operate the phone or watch while driving.

## Build in Android Studio

1. Install Android Studio with Android SDK Platform 35 and JDK 17.
2. Open this folder as a project.
3. Allow Gradle sync to finish.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

The project uses Android Gradle Plugin 8.7.3 and Gradle 8.9.

## Build APK using GitHub Actions

1. Create a new GitHub repository and upload the contents of this project.
2. Push to `main` (or `master`) or open **Actions > Build NavLite APK > Run workflow**.
3. Wait for the workflow to finish successfully.
4. Download the artifact named `NavLite-0.1.0-debug` from the workflow run. It contains `app-debug.apk`.

## Install and configure on Android 14

1. Install `app-debug.apk` on the Android phone. Allow installation from the source used to download it if Android asks.
2. Open NavLite and tap **Buka pengaturan akses**.
3. Enable **NavLite – Google Maps** under Notification access. This permission is required so Android can deliver notification events to NavLite.
4. Return to NavLite. Tap **Kirim notifikasi tes ke jam**.
5. Open Mi Fitness while the Redmi Watch 5 Lite is paired and connected.
6. In Mi Fitness, open the device notification/app notification settings and allow notifications from **NavLite**. Menu wording may differ by Mi Fitness version.
7. Confirm that the test notification appears on the watch.
8. Start a Google Maps route and confirm that NavLite detects the route notification and republishes it.

If the test notification does not reach the watch, first verify that Mi Fitness can forward ordinary app notifications and that NavLite is enabled in its app notification list. This is separate from Google Maps parsing.

## Privacy

The listener inspects notification fields only for the Google Maps package. It does not request location, contacts, SMS, or internet access. Navigation details are kept in app-private preferences for the local status screen; no network upload is implemented.

## Version

0.1.0 — initial proof of concept. Not yet validated on a physical Redmi Watch 5 Lite.
