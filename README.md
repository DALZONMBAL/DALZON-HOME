# DALZON HOME

**A new way to experience your phone.**

DALZON HOME is an Android-native home screen launcher built with Kotlin and Jetpack Compose. It is designed as an original DALZON experience for Android phones, including the Samsung Galaxy A07.

## V1 features
- Declares itself as an Android Home app (HOME + DEFAULT intent categories).
- Lists launchable apps installed on the device.
- Search apps by name.
- Launch apps from the home screen.
- Midnight-blue visual identity with DALZON cyan accents.
- Responsive app grid and quick favorites row.
- Live clock and date.
- GitHub Actions workflow to build a debug APK.

## Build
Open this repository in Android Studio, or run `gradle assembleDebug`.

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Set as default launcher
Install the APK, press the Android Home button, then choose **DALZON HOME** and select **Always**. You can change the default later in Android Settings > Apps > Default apps > Home app.

## Notes
- This first version replaces only the Home-screen experience, not Android, One UI, the lock screen, or system settings.
- The app requests `QUERY_ALL_PACKAGES` because showing installed apps is the core function of a launcher.
- No account, network connection, or personal data collection is required.

## Project
- Package: `com.dalzon.home`
- Min Android: 8.0 (API 26)
- Target SDK: 35
- Language: Kotlin
- UI: Jetpack Compose
