# Bloom for Android

A period tracker with daily check-ins and short lessons for young teens.

[Backend](https://github.com/Bloooommmm/Bloom-Backend) ? [API reference](https://bloom-be.yanzz.dev/api/docs) ? [Builds](https://github.com/Bloooommmm/Bloom-Frontend/actions)

## Run locally

1. Install Android SDK 36 and JDK 21. Use an Android 8.1+ device with Google Play services.
2. Register the debug signing certificate for `id.ac.binus.bloomapp` in the Bloom Firebase project. Run `./gradlew signingReport` to see its SHA-1.
3. Download the Android configuration into `app/google-services.json`. Keep credentials and signing files outside Git.
4. Run `./gradlew testDebugUnitTest assembleDebug` and install the debug APK or run the app in Android Studio.

The Kotlin namespace remains `id.ac.binus.bloommts`. The installed app ID is `id.ac.binus.bloomapp`.

## How data moves

Google sign-in establishes a Firebase session. Bloom sends the Firebase ID token to the HTTPS API. The API resolves the user before loading periods and daily logs from PostgreSQL. Personalization is stored separately from the Google display name. Sign-out clears the local session without deleting records. Learn uses published articles with a bundled fallback.

## Automation

Pushes and pull requests run tests and build the app. Fork checks use a nonfunctional Firebase fixture. Push artifacts use a dedicated CI debug certificate. To publish a release, increment the version code, set the semantic version in `app/build.gradle.kts` and tag the matching commit with `vMAJOR.MINOR.PATCH`. The release job verifies the signing fingerprint against the configured certificate and Firebase Android client.

The Android workflow uses repository secrets for the Firebase config, CI debug key, release key, passwords, alias and certificate fingerprint. Keep the release signing key stable across future versions.
