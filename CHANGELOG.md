## 2.2.0
* **Android:** The plugin no longer disables `MainActivity` when an alternate icon is active. Previously the main activity was treated as the "default icon" and toggled off on every swap, which (1) crashed on flavors with an `applicationIdSuffix` (`Component class <suffix>.MainActivity does not exist`) and (2) broke deep links / App Links / notification taps while an alternate icon was active, because `MainActivity` owns those intent-filters.
  * The default launcher entry now lives on a dedicated `${applicationId}.MainActivity.default` `activity-alias`. `MainActivity` is never enabled/disabled by the plugin, so its deep-link intent-filters always stay live.
  * Restoring the default icon re-enables the `.default` alias; `getCurrentIconName()` now reports the default when `.default` is enabled and self-heals it if no alias is enabled.
  * **Migration:** move the `MAIN`/`LAUNCHER` `<intent-filter>` off `MainActivity` onto a new `.default` alias (`android:enabled="true"`). Add a `src/debug/AndroidManifest.xml` overlay that puts the `LAUNCHER` filter back on `MainActivity` and disables `.default`, so `flutter run` (which only inspects `<activity>`, never `<activity-alias>`) keeps working. See the README and the `example/` app.

## 2.1.0
* **Android:** Added an opt-in deferred icon swap to avoid the "kick to home" some OEM launchers (MIUI, EMUI, OneUI, ColorOS) trigger when `setComponentEnabledSetting` runs while the app is foregrounded.
  * `setAlternateIconName` gains a `deferUntilBackground` flag (defaults to `false`). When `false`, the icon swaps immediately as before — this release is a **drop-in upgrade** with no behavior change unless you opt in.
  * When `deferUntilBackground: true`, the swap is queued and applied once the app is backgrounded. The change is performed by a small `DynamicAppIconService` on `onTaskRemoved`/`onDestroy` (swipe-to-close), and recovered on next launch if the process was killed before it could run.
  * New `applyPendingIcon()` method — call it from your lifecycle handler on `AppLifecycleState.paused` so a deferred swap applies the moment the user leaves the app (e.g. presses Home) instead of waiting for the task to be removed. No-op on iOS.
* **iOS:** Behavior unchanged — icon swaps remain synchronous; `deferUntilBackground` and `applyPendingIcon()` are no-ops.
* Updated the example app with a toggle to demonstrate both the immediate and deferred swap strategies.

## 2.0.0
* **BREAKING:** Migrated the Android plugin to Flutter's built-in Kotlin support and raised the minimum Flutter version to `3.44.0`.
  * The plugin no longer applies the Kotlin Gradle Plugin (`kotlin-android`), which would otherwise break builds on Android Gradle Plugin (AGP) 9.0+. See the [migration guide](https://docs.flutter.dev/release/breaking-changes/migrate-to-built-in-kotlin/for-plugin-authors).
  * Replaced the deprecated `kotlinOptions` block with the `kotlin { compilerOptions { jvmTarget } }` DSL.
  * Bumped the Android toolchain to AGP `9.0.1`, Kotlin `2.3.20`, and Java `17`.
* Updated the example app to built-in Kotlin and bumped Gradle (`9.1.0`), AGP (`9.0.1`), and Kotlin (`2.3.20`) to clear Flutter 3.44 deprecation warnings.

## 1.0.1
* Fixed Swift Package Manager (SPM) support that was not detected by Flutter in 1.0.0
  * Moved `Package.swift` to the Flutter-required `ios/dynamic_app_icon_flutter_plus/` path
  * Moved Swift sources and `PrivacyInfo.xcprivacy` into the SPM `Sources/` layout (shared with CocoaPods)
  * Declared the `FlutterFramework` SPM dependency required by Flutter 3.44+
* CocoaPods support retained for full backwards compatibility

## 1.0.0
* Added Swift Package Manager (SPM) support for iOS — resolves Flutter SPM compatibility warning
* CocoaPods support retained for full backwards compatibility

## 0.0.8
* Readme

## 0.0.7
* Package fix


## 0.0.6
* Initial Setup

## 0.0.5
* Initial Setup


## 0.0.4
* Initial Setup


## 0.0.3
* Initial Setup

## 0.0.1

* Initial release of dynamic_app_icon_flutter
* **Android Support**: Dynamic icon changing using activity aliases
  * Automatic discovery of available icons from AndroidManifest.xml
  * Support for unlimited number of alternate icons
  * Flexible icon naming (no hardcoded names)
  * Uses main activity as default icon launcher
* **iOS Support**: Dynamic icon changing using alternate app icons
  * Support for iOS 10.3+ alternate icons
  * Get available icons from Info.plist
  * Set alternate icons with optional alert suppression
* **Core Features**:
  * `supportsAlternateIcons` - Check if platform supports dynamic icons
  * `getAlternateIconName()` - Get current active icon name
  * `getAvailableIcons()` - Get list of all available alternate icons
  * `setAlternateIconName()` - Set the app icon dynamically
* **Example App**: Complete UI demonstration with Material Design 3
  * Platform support status indicator
  * Current icon display
  * Available icons list with selection
  * Clean, modern interface suitable for pub.dev
