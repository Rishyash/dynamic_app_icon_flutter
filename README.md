# dynamic_app_icon_flutter_plus

A Flutter plugin for dynamically changing app icons on Android and iOS.

<table>
  <tr>
    <td align="center">
      <img src="assets/images/android.gif" alt="Android Demo" width="300"/>
      <br />
      <strong>Android</strong>
    </td>
    <td align="center">
      <img src="assets/images/ios.gif" alt="iOS Demo" width="300"/>
      <br />
      <strong>iOS</strong>
    </td>
  </tr>
</table>

## Features 🌟

- 🎨 **Android Support**: Change app icons using activity aliases
- 🍎 **iOS Support**: Use alternate app icons (iOS 10.3+)
- 🔍 **Auto-Discovery**: Automatically finds all available icons from configuration
- 🚀 **No Hardcoding**: Fully dynamic, client-driven configuration
- 📱 **Cross-Platform**: Works seamlessly on both Android and iOS

## Requirements ✅

- **Flutter:** `>=3.44.0` (`2.0.0` and later)
- **Android:** Uses Flutter's [built-in Kotlin](https://docs.flutter.dev/release/breaking-changes/migrate-to-built-in-kotlin), so the plugin no longer applies the Kotlin Gradle Plugin and builds cleanly on **Android Gradle Plugin (AGP) 9.0+**. `minSdk 24`.
- **iOS:** iOS 10.3+ (Swift Package Manager and CocoaPods both supported).

> Still on Flutter `<3.44`? Pin `dynamic_app_icon_flutter_plus: ^1.0.1` — the `1.x` line keeps the older Gradle setup.

## Installation

Add this to your package's `pubspec.yaml` file:

```yaml
dependencies:
  dynamic_app_icon_flutter_plus: ^2.2.0
```

Then run:

```bash
flutter pub get
```

## Quick Start 🚀

Let's get you started with dynamic app icons in no time!

```dart
import 'package:dynamic_app_icon_flutter_plus/dynamic_app_icon_flutter_plus.dart';

// Check if dynamic icons are supported on this platform
bool supported = await DynamicAppIconFlutterPlus.supportsAlternateIcons;

// Get all available icons
List<String> icons = await DynamicAppIconFlutterPlus.getAvailableIcons();

// Get the currently active icon
String? currentIcon = await DynamicAppIconFlutterPlus.getAlternateIconName();

// Change to a different icon
await DynamicAppIconFlutterPlus.setAlternateIconName('dark');

// Restore default icon
await DynamicAppIconFlutterPlus.setAlternateIconName(null);
```

That's it! You're ready to change app icons dynamically. 🎉

## API Reference 📚

### `supportsAlternateIcons`

Check if the current platform supports dynamic app icons.

**Returns:** `Future<bool>` - `true` if supported, `false` otherwise

**Example:**
```dart
bool supported = await DynamicAppIconFlutterPlus.supportsAlternateIcons;
if (supported) {
  print('Dynamic icons are supported!');
} else {
  print('Dynamic icons not supported on this platform');
}
```

**Platform Support:**
- ✅ Android: Always returns `true`
- ✅ iOS: Returns `true` on iOS 10.3+, `false` otherwise

---

### `getAlternateIconName()`

Get the name of the currently active alternate icon.

**Returns:** `Future<String?>` - The icon name if an alternate icon is active, `null` if using the default icon

**Example:**
```dart
String? currentIcon = await DynamicAppIconFlutterPlus.getAlternateIconName();
if (currentIcon == null) {
  print('Using default icon');
} else {
  print('Current icon: $currentIcon');
}
```

**Note:** Returns `null` when the default app icon is active.

---

### `getAvailableIcons()`

Get a list of all available alternate icon names that can be used.

**Returns:** `Future<List<String>>` - List of available icon names

**Example:**
```dart
List<String> availableIcons = await DynamicAppIconFlutterPlus.getAvailableIcons();
print('Available icons: $availableIcons');
// Output: Available icons: [dark, light]
```

**Platform Behavior:**
- **Android**: Dynamically discovers all activity aliases from `AndroidManifest.xml` that follow the pattern `package.MainActivity.iconName`
- **iOS**: Reads icon names from `Info.plist` under `CFBundleAlternateIcons`

**Note:** The "default" alias is automatically excluded from this list on Android.

---

### `setAlternateIconName(iconName, {showAlert, deferUntilBackground})`

Set the app icon to the specified alternate icon, or restore the default icon.

**Parameters:**
- `iconName` (`String?`): The name of the icon to set, or `null` to restore the default icon
- `showAlert` (`bool`, optional): iOS only - Whether to show the system alert when changing icons. Defaults to `true`.
- `deferUntilBackground` (`bool`, optional): **Android only** - When `true`, the swap is queued and applied once the app is backgrounded instead of immediately. This avoids the "kick to home" some OEM launchers trigger (see [Deferred icon swap on Android](#deferred-icon-swap-on-android-) below). Defaults to `false` (immediate swap, original behavior). No effect on iOS.

**Returns:** `Future<void>`

**Throws:** `PlatformException` if the icon name doesn't exist or there's an error

**Example:**
```dart
// Set an alternate icon (applies immediately)
await DynamicAppIconFlutterPlus.setAlternateIconName('dark');

// Set icon without alert on iOS (use at your own risk)
await DynamicAppIconFlutterPlus.setAlternateIconName('light', showAlert: false);

// Android: queue the swap and apply it when the app is backgrounded
await DynamicAppIconFlutterPlus.setAlternateIconName('dark', deferUntilBackground: true);

// Restore default icon
await DynamicAppIconFlutterPlus.setAlternateIconName(null);
```

**Platform Behavior:**
- **Android**: Enables the corresponding activity alias and disables others. With `deferUntilBackground: true` this is deferred until the app leaves the foreground.
- **iOS**: Changes the app icon using `UIApplication.setAlternateIconName()`

**iOS Alert Suppression:**
The `showAlert` parameter uses a private API on iOS to suppress the system alert. Use this at your own risk as it may break in future iOS versions.

---

### `applyPendingIcon()`

**Android only.** Immediately apply an icon swap that was queued with `setAlternateIconName(..., deferUntilBackground: true)`. Call it when your app moves to the background so the swap takes effect right away (e.g. the instant the user presses Home) rather than waiting until the task is removed from recents. Safe to call when there is no pending change. No-op on iOS.

**Returns:** `Future<void>`

**Example:**
```dart
class _MyAppState extends State<MyApp> with WidgetsBindingObserver {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.paused) {
      DynamicAppIconFlutterPlus.applyPendingIcon();
    }
  }
  // ...
}
```

---

## Platform Setup 🔧

### Android Setup

#### 1. Configure AndroidManifest.xml

Add activity aliases for each alternate icon. The plugin automatically discovers all aliases following the pattern: `package.MainActivity.iconName`

**Important — the launcher entry belongs on a dedicated `.default` alias, not on `MainActivity`.** Give `MainActivity` itself no `MAIN`/`LAUNCHER` intent-filter; put that filter on a `package.MainActivity.default` activity-alias instead (`enabled="true"`). This way `MainActivity` is never disabled while icons are being swapped, so its deep links / App Links / notification-tap handling keep working no matter which icon is active, and swapping never touches the one component every launcher entry depends on. (Older `2.x` manifests that still put the launcher intent-filter directly on `MainActivity` keep working unchanged — the plugin falls back to toggling `MainActivity` in that case — but the `.default` alias is the recommended setup for new integrations.)

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="Your App Name"
        android:icon="@mipmap/ic_launcher">

        <!-- Main Activity - no launcher intent-filter here; add any deep-link/App-Link
             intent-filters instead. It is never disabled during an icon swap. -->
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTop"
            android:theme="@style/LaunchTheme">
        </activity>

        <!-- Default icon - owns the launcher (MAIN/LAUNCHER) entry -->
        <activity-alias
            android:name="com.example.yourapp.MainActivity.default"
            android:targetActivity=".MainActivity"
            android:exported="true"
            android:icon="@mipmap/ic_launcher"
            android:label="@string/app_name"
            android:enabled="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity-alias>

        <!-- Alternate icon 1 -->
        <activity-alias
            android:name="com.example.yourapp.MainActivity.dark"
            android:targetActivity=".MainActivity"
            android:exported="true"
            android:icon="@mipmap/ic_launcher_dark"
            android:label="@string/app_name"
            android:enabled="false">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity-alias>
        
        <!-- Alternate icon 2 - Add as many as you need -->
        <activity-alias
            android:name="com.example.yourapp.MainActivity.light"
            android:targetActivity=".MainActivity"
            android:exported="true"
            android:icon="@mipmap/ic_launcher_light"
            android:label="@string/app_name"
            android:enabled="false">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity-alias>
    </application>
</manifest>
```

**`flutter run` note:** Flutter's tooling launches `MainActivity` directly by reading `<activity>` elements in the manifest — it doesn't resolve `activity-alias` entries, so a debug build with only the manifest above won't have a launchable component for `flutter run`/`flutter attach`. Add a debug-only overlay at `android/app/src/debug/AndroidManifest.xml` that restores the launcher intent-filter on `MainActivity` and disables `.default` (see [`example/android/app/src/debug/AndroidManifest.xml`](example/android/app/src/debug/AndroidManifest.xml) for a working version using `tools:replace="android:enabled"`). Release/profile builds use the manifest above unchanged.

#### 2. Create Icon Resources

For each alternate icon, create icon files in all density folders. You must provide icons for all density variants:

![Android Icon Folder Structure](assets/images/android-icon-structure.png)

1. Navigate to your Android app's `res` directory (e.g., `android/app/src/main/res/`)

2. For each alternate icon, create icon files in all density folders:
   - `mipmap-mdpi/ic_launcher_{iconName}.png`
   - `mipmap-hdpi/ic_launcher_{iconName}.png`
   - `mipmap-xhdpi/ic_launcher_{iconName}.png`
   - `mipmap-xxhdpi/ic_launcher_{iconName}.png`
   - `mipmap-xxxhdpi/ic_launcher_{iconName}.png`

3. Example structure for multiple icons:
   ```
   res/
     mipmap-mdpi/
       ic_launcher.png          (default icon - required)
       ic_launcher_dark.png     (alternate icon)
       ic_launcher_light.png    (alternate icon)
     mipmap-hdpi/
       ic_launcher.png
       ic_launcher_dark.png
       ic_launcher_light.png
     mipmap-xhdpi/
       ic_launcher.png
       ic_launcher_dark.png
       ic_launcher_light.png
     mipmap-xxhdpi/
       ic_launcher.png
       ic_launcher_dark.png
       ic_launcher_light.png
     mipmap-xxxhdpi/
       ic_launcher.png
       ic_launcher_dark.png
       ic_launcher_light.png
   ```

**Important:** 
- Replace `{iconName}` with your actual icon name (e.g., `dark`, `light`)
- The icon name in the filename must match the name used in the `activity-alias` in `AndroidManifest.xml`
- Ensure all density variants are provided for each icon
- The default icon (`ic_launcher.png`) is required and should be present in all density folders

---

### iOS Setup

#### Configure Info.plist

Add alternate icons configuration to your `Info.plist`. **Important:** You must include both the alternate icons (`CFBundleAlternateIcons`) and the default/primary icon (`CFBundlePrimaryIcon`) configuration:

```xml
	<key>CFBundleIcons</key>
<dict>
<key>CFBundleAlternateIcons</key>
<dict>
  <key>dark</key>
  <dict>
    <key>CFBundleIconFiles</key>
    <array>
      <string>dark</string>
    </array>
    <key>UIPrerenderedIcon</key>
    <false/>
  </dict>
  <key>light</key>
  <dict>
    <key>CFBundleIconFiles</key>
    <array>
      <string>light</string>
    </array>
    <key>UIPrerenderedIcon</key>
    <false/>
  </dict>
</dict>
<key>CFBundlePrimaryIcon</key>
<dict>
  <key>CFBundleIconFiles</key>
  <array>
    <string>default</string>
  </array>
  <key>UIPrerenderedIcon</key>
  <false/>
</dict>
</dict>
<key>CFBundleIcons~ipad</key>
<dict>
<key>CFBundleAlternateIcons</key>
<dict>
  <key>dark</key>
  <dict>
    <key>CFBundleIconFiles</key>
    <array>
      <string>dark</string>
    </array>
    <key>UIPrerenderedIcon</key>
    <false/>
  </dict>
  <key>light</key>
  <dict>
    <key>CFBundleIconFiles</key>
    <array>
      <string>light</string>
    </array>
    <key>UIPrerenderedIcon</key>
    <false/>
  </dict>
</dict>
<key>CFBundlePrimaryIcon</key>
<dict>
  <key>CFBundleIconFiles</key>
  <array>
    <string>default</string>
  </array>
  <key>UIPrerenderedIcon</key>
  <false/>
</dict>
</dict>
```

**Note:** The `CFBundlePrimaryIcon` configuration for the default icon is **required**. Make sure to include it in both `CFBundleIcons` (for iPhone) and `CFBundleIcons~ipad` (for iPad) sections. The default icon name should match the icon files you place in the `App Icon` folder (e.g., `default@2x.png` and `default@3x.png`).

#### Add Icon Assets

![iOS App Icon Folder Structure](assets/images/ios-icon-structure.png)

1. Open your project in Xcode
2. Create an `App Icon` folder in your `Runner` directory (e.g., `ios/Runner/App Icon/`)
3. Add icon image files for each icon (including the **required** default icon) with the following naming convention:
   - For each icon name (e.g., `dark`, `light`, `default`), add:
     - `{iconName}@2x.png` (120x120 pixels for iPhone)
     - `{iconName}@3x.png` (180x180 pixels for iPhone)
   
   **Important:** You must include the default icon files. Example files:
   - `default@2x.png` (required - for default/primary icon)
   - `default@3x.png` (required - for default/primary icon)
   - `dark@2x.png` (for alternate icon)
   - `dark@3x.png` (for alternate icon)
   - `light@2x.png` (for alternate icon)
   - `light@3x.png` (for alternate icon)

4. Ensure the icon names in your files match the keys used in `Info.plist` (e.g., if you use `"dark"` in Info.plist, name your files `dark@2x.png` and `dark@3x.png`)

5. Open `Runner.xcworkspace` in Xcode (not `Runner.xcodeproj`)

6. Right-click on `Runner` in the project navigator and select **"Add Files to 'Runner'"**

   ![Add Files to Runner](assets/images/ios-add-files-to-runner.png)

7. Select the `App Icon` folder you created in step 2

   ![Select App Icon Folder](assets/images/ios-select-app-icon-folder.png)

8. In the dialog that appears, select **"Create folder references"** (not "Create groups") and click **"Add"**

   ![Create Folder References](assets/images/ios-create-folder-references.png)

**Requirements:**
- iOS 10.3 or later
- Icon files must be placed in the `App Icon` folder within your Runner directory
- Provide both @2x and @3x versions for each alternate icon

#### Build System (Swift Package Manager & CocoaPods)

This plugin supports **both** of Flutter's iOS build systems, so no extra setup is needed either way:

- **Swift Package Manager (SPM)** — fully supported (since `1.0.1`). If you've enabled SPM (`flutter config --enable-swift-package-manager`), the plugin is resolved as a Swift package and you will **not** see the *"does not support Swift Package Manager"* warning.
- **CocoaPods** — still fully supported as the default/fallback. No changes required for existing projects.

> ℹ️ If you previously used `1.0.0` and saw the SPM compatibility warning, upgrade to `1.0.1` — the Swift package layout was corrected so Flutter now detects it.

---

## Deferred icon swap on Android 📲

On Android, swapping the icon enables/disables an `activity-alias`, which fires a `PACKAGE_CHANGED` broadcast. Several OEM launchers (MIUI, EMUI/HarmonyOS, OneUI, ColorOS) react to that broadcast while your app is in the **foreground** by refreshing and **kicking the user back to the home screen** mid-session.

To avoid this, you can defer the swap until the app is backgrounded:

```dart
// 1. Queue the swap instead of applying it immediately
await DynamicAppIconFlutterPlus.setAlternateIconName('dark', deferUntilBackground: true);

// 2. Flush it the moment the app goes to background (recommended)
class _MyAppState extends State<MyApp> with WidgetsBindingObserver {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.paused) {
      DynamicAppIconFlutterPlus.applyPendingIcon();
    }
  }
}
```

**How the deferred path behaves:**
- The queued change is applied when the app is backgrounded via `applyPendingIcon()`, or — if you don't call it — when the user swipes the app from recents (handled by an internal `DynamicAppIconService`), or on the next app launch as a fallback if the process was killed first.
- `getAlternateIconName()` returns the **pending** value immediately, so your UI reflects the user's choice even before the swap physically happens.

**This is opt-in.** Leave `deferUntilBackground` at its default (`false`) to keep the original immediate-swap behavior. `applyPendingIcon()` is a no-op on iOS, so it's safe to call unconditionally in cross-platform code.

---

## Complete Example 💡

Here's a complete example showing how to build an icon selector:

```dart
import 'package:flutter/material.dart';
import 'package:dynamic_app_icon_flutter_plus/dynamic_app_icon_flutter_plus.dart';

class IconSelector extends StatefulWidget {
  @override
  _IconSelectorState createState() => _IconSelectorState();
}

class _IconSelectorState extends State<IconSelector> {
  List<String> availableIcons = [];
  String? currentIcon;
  bool isLoading = true;

  @override
  void initState() {
    super.initState();
    _loadIcons();
  }

  Future<void> _loadIcons() async {
    final icons = await DynamicAppIconFlutterPlus.getAvailableIcons();
    final current = await DynamicAppIconFlutterPlus.getAlternateIconName();
    setState(() {
      availableIcons = icons;
      currentIcon = current;
      isLoading = false;
    });
  }

  Future<void> _setIcon(String? iconName) async {
    try {
      await DynamicAppIconFlutterPlus.setAlternateIconName(iconName);
      await _loadIcons();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Icon changed successfully!')),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error: $e')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    if (isLoading) {
      return Center(child: CircularProgressIndicator());
    }

    return ListView(
      children: [
        // Default icon option
        ListTile(
          title: Text('Default'),
          trailing: currentIcon == null ? Icon(Icons.check) : null,
          onTap: () => _setIcon(null),
        ),
        // Alternate icons
        ...availableIcons.map((iconName) => ListTile(
          title: Text(iconName),
          trailing: currentIcon == iconName ? Icon(Icons.check) : null,
          onTap: () => _setIcon(iconName),
        )),
      ],
    );
  }
}
```

For a complete example with a beautiful UI, check out the [example](example) directory.

---

## How It Works 🔍

### Android

The plugin uses Android's activity aliases feature:
1. Each alternate icon is configured as an `activity-alias` targeting the main activity
2. The plugin dynamically discovers all aliases from `AndroidManifest.xml`
3. When changing icons, it **enables the target alias first, then disables the others** — never the
   reverse — so there's no window where the app has zero enabled launcher components. That
   matters because a swap can be deferred all the way to `onTaskRemoved`/`onDestroy` (see
   [Deferred icon swap on Android](#deferred-icon-swap-on-android-)), which is exactly when the OS
   is most likely to kill the process; the old disable-then-enable order risked leaving the app
   with no launchable component (only reachable via "App info" → uninstall) if the process died
   mid-swap.
4. If a `.default` activity-alias is declared, it owns the launcher entry and `MainActivity` is
   never disabled by a swap, keeping deep links / App Links / notification handling live
   regardless of the active icon. Without a `.default` alias, `MainActivity` itself serves as the
   default icon launcher (legacy behavior, still supported).
5. A self-healing check re-enables the default component if a swap somehow leaves nothing enabled.

### iOS

The plugin uses iOS's alternate app icons feature:
1. Alternate icons are configured in `Info.plist` under `CFBundleAlternateIcons`
2. The plugin reads available icons from the Info.plist
3. Uses `UIApplication.setAlternateIconName()` to change icons
4. Returns `null` when the default icon is active

---

## Notes ⚠️

- **Android**: After changing the icon, users may need to go to the home screen to see the change
- **Android**: The icon change happens immediately by default. Pass `deferUntilBackground: true` to delay it until the app is backgrounded and avoid the OEM-launcher "kick to home" — see [Deferred icon swap on Android](#deferred-icon-swap-on-android-)
- **iOS**: Changing icons may show a system alert (can be suppressed with `showAlert: false`)
- **iOS**: Requires iOS 10.3 or later
- **iOS Simulator**: Changing the icon often fails on the Simulator with `PlatformException(Failed to set icon, ... Resource temporarily unavailable)`. This is a known iOS **Simulator** bug (POSIX `EAGAIN`), not a plugin issue — **test alternate icons on a real device**, where it works as expected.
- **iOS**: `showAlert: false` uses a private API to suppress the alert. This is fine for testing and personal builds, but may lead to **App Store rejection** — keep `showAlert: true` for production releases.
- **iOS**: Works with both Swift Package Manager and CocoaPods (no extra configuration needed).
- All activity aliases (Android) must target the same MainActivity
- Only one icon can be active at a time
- **Android**: Icon swaps are atomic with respect to process death — the target is always enabled before anything else is disabled, so the app can never end up with zero enabled launcher components

---

## License

MIT License - see [LICENSE](LICENSE) file for details.
