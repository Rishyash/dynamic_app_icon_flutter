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
