# PromptFlow — native Android teleprompter

A local-first Material 3 teleprompter that displays a movable script window over the phone's own camera application. The app never captures camera or microphone data and does not record video itself. The overlay is separate from ordinary camera recording (screen recordings can capture it).

## Build with GitHub Actions

1. Create a **new** repository (do not use the Dealping repository). Extract the ZIP and put the contents at the repository root, including `.github/workflows/android.yml`.
2. Commit to `main`. Open **Actions → Android APK**. If needed, choose **Run workflow**.
3. After a successful run, open the run and download **PromptFlow-APK** under Artifacts. Extract the artifact and install `app-debug.apk` on your own Android phone. Android may require approval to install from your chosen source. Only install APKs you built and trust.

The workflow sets up Java 17, Android SDK 35 and Gradle 8.9; runs unit tests and lint; builds a debug APK; and uploads the APK and reports. No repository secrets are needed. Local build (with Gradle 8.9 and Android SDK 35): `gradle :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. A Gradle wrapper is not bundled; CI installs Gradle directly. Debug APKs are for testing, not Play Store distribution. For stable updates and public releases, configure a persistent private release-signing key and review Android/Play policy.

## Use

- Create a script, paste Urdu or English, and save.
- Select scrolling speed, font size, background opacity and panel height.
- Enable the Android **Display over other apps** permission. Return to PromptFlow and tap **Start prompt & open camera**. If your device cannot launch its camera through the standard video-camera intent, open the camera manually using **Start floating prompt only**.
- Drag the Move handle to position the window close to the lens. Start recording in the camera app and tap Play on the overlay. Pause, restart, adjust speed or close the overlay at any time. The app does not automate the camera's record button.
- Your scripts and preferences stay in app-private storage. No Internet, camera or microphone permissions are declared. A foreground-service notification provides a Stop action when Android permits notifications. The overlay also has its own close control.

## Compatibility / verification

- Android 8.0+ (API 26), target and compile SDK 35. The Android 14+ special-use foreground-service declaration is included. Play Store acceptance is not guaranteed and would need separate review.
- Some camera apps or Android devices can block overlay windows, including secure screens; there is no bypass. Camera features and quality depend on the camera app. This cannot guarantee that the manufacturer's camera app is the default video-intent handler.
- Urdu and English text rendering use Android's installed fonts and first-strong direction on the overlay. A dedicated Nastaliq font, complete Urdu UI translation, speech-following, live resize and release signing are not included in this first version.
- Unit tests cover scrolling time and window bounds. The same five pure Kotlin assertions passed locally. Full Android build, lint and device tests have not been run in the authoring environment (no Android SDK or Gradle installed). GitHub Actions is configured to run those build checks. Physical-device tests are still required: permission denial/revocation, camera open, portrait and landscape, long Urdu/English scripts, pause/resume, close and recording output.
