# Frontier Guardian — Android source

This Android Studio project provides a searchable installed-app picker with checkboxes and two modes:

- **Block selected:** checked packages are sent to Home while the Guardian is armed.
- **Allow only:** checked packages remain usable; other third-party apps are sent to Home. Core Android settings, system UI, common launchers, calling and the Guardian itself are exempt.

## Build

1. Install Android Studio with JDK 17 and Android SDK Platform 35.
2. Open this `android` folder as a project and let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the APK on your device.
5. Open Frontier Guardian, select the packages, choose a mode and tap Toggle Focus Guardian.
6. Open Android Settings > Accessibility > Frontier App Guardian and enable the service.
7. Test with a harmless app before relying on the block list.

`QUERY_ALL_PACKAGES` is declared so the side-loaded app can display a broad installed-app list. Distribution through Google Play may be restricted by Google's package-visibility policies. This source has not been compiled or tested on a physical Android device in this environment; it is not a prebuilt APK.

The app uses an AccessibilityService to detect foreground package changes, send selected apps to Home, and display a return-to-focus screen. Android can restrict this behavior depending on OEM version, battery optimization, accessibility settings and system policies. It is not tamper-proof and can be disabled in system settings. Keep the ability to return to Settings and disable the service.
