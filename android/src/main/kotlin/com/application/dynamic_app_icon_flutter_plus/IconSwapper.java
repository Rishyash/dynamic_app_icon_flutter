package com.application.dynamic_app_icon_flutter_plus;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates the component-toggle algorithm: enable exactly one activity-alias under {@code
 * ${applicationId}.MainActivity.*} (or MainActivity itself for the default icon), then disable the
 * rest. Used both by the immediate MethodChannel path (for reads / iOS-parity behaviour) and by
 * the deferred service path that fires from onTaskRemoved.
 */
final class IconSwapper {
  static final String MAIN_ACTIVITY_SUFFIX = ".MainActivity";
  private static final String DEFAULT_ALIAS_SUFFIX = ".default";

  static final String PENDING_PREFS = "dynamic_app_icon_flutter_plus.pending";
  static final String PENDING_HAS_KEY = "has_pending";
  static final String PENDING_ICON_KEY = "icon_name";

  private IconSwapper() {}

  /** Read the persisted pending icon (if any). Returns null for "restore default". */
  static String readPendingIconName(Context context) {
    SharedPreferences sp = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE);
    if (!sp.getBoolean(PENDING_HAS_KEY, false)) return null;
    return sp.getString(PENDING_ICON_KEY, null);
  }

  static boolean hasPending(Context context) {
    SharedPreferences sp = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE);
    return sp.getBoolean(PENDING_HAS_KEY, false);
  }

  static void writePending(Context context, String iconName) {
    SharedPreferences sp = context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE);
    SharedPreferences.Editor editor = sp.edit().putBoolean(PENDING_HAS_KEY, true);
    if (iconName == null) {
      editor.remove(PENDING_ICON_KEY);
    } else {
      editor.putString(PENDING_ICON_KEY, iconName);
    }
    editor.apply();
  }

  static void clearPending(Context context) {
    context.getSharedPreferences(PENDING_PREFS, Context.MODE_PRIVATE).edit().clear().apply();
  }

  /**
   * Apply a queued swap if one exists, then clear it. Returns true if work was performed. Safe to
   * call when there is no pending (no-op). Used by the deferred service, the lifecycle-pause flush,
   * and the startup recovery path (in case the process was killed before the swap could run).
   */
  static boolean applyPendingIfAny(Context context) {
    if (!hasPending(context)) return false;
    String iconName = readPendingIconName(context);
    applyIcon(context, iconName);
    clearPending(context);
    return true;
  }

  /** Enumerate available alias suffixes (excludes {@code .default} for backwards compat). */
  static List<String> getAvailableIcons(Context context) {
    PackageManager pm = context.getPackageManager();
    String packageName = context.getPackageName();
    List<String> availableIcons = new ArrayList<>();

    android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_MAIN);
    intent.addCategory(android.content.Intent.CATEGORY_LAUNCHER);
    intent.setPackage(packageName);

    List<ResolveInfo> resolveInfos =
        pm.queryIntentActivities(intent, PackageManager.MATCH_DISABLED_COMPONENTS);

    String mainActivityName = packageName + MAIN_ACTIVITY_SUFFIX;
    String prefix = packageName + MAIN_ACTIVITY_SUFFIX + ".";

    for (ResolveInfo resolveInfo : resolveInfos) {
      ActivityInfo activityInfo = resolveInfo.activityInfo;
      String componentName = activityInfo.name;
      if (componentName.equals(mainActivityName)) continue;
      if (componentName.startsWith(prefix)) {
        String suffix = componentName.substring(prefix.length());
        if (!suffix.equals("default")) {
          availableIcons.add(suffix);
        }
      }
    }
    return availableIcons;
  }

  /**
   * Returns the suffix of the currently-enabled alias, or null if MainActivity itself is the active
   * launcher entry (= default icon).
   */
  static String getCurrentIconName(Context context) {
    PackageManager pm = context.getPackageManager();
    String packageName = context.getPackageName();

    ComponentName defaultComponent =
        new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX + DEFAULT_ALIAS_SUFFIX);
    if (componentExists(pm, defaultComponent)) {
      // A `.default` alias owns the launcher entry, so MainActivity's own enabled state is never
      // toggled and can't be used to detect the default icon — check the alias instead.
      if (isEnabled(pm, defaultComponent)) {
        return null;
      }
    } else {
      // Legacy manifest: MainActivity itself doubles as the default icon.
      ComponentName mainActivity =
          new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX);
      if (isEnabled(pm, mainActivity)) {
        return null;
      }
    }

    for (String iconName : getAvailableIcons(context)) {
      ComponentName iconComponent =
          new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX + "." + iconName);
      if (isEnabled(pm, iconComponent)) {
        return iconName;
      }
    }
    return null;
  }

  /**
   * Swap the active launcher component. Enables the target FIRST, then disables the others —
   * never the reverse — so there is no window where zero launcher components are enabled. That
   * matters because {@link DynamicAppIconService} runs this from {@code onTaskRemoved}/{@code
   * onDestroy}, i.e. exactly when the OS is most likely to kill the process; disabling everything
   * before enabling the target would risk bricking the app (no launchable component) if the
   * process died mid-sequence. Safe to call from any thread.
   *
   * <p>When the manifest declares a dedicated {@code .default} activity-alias, that alias (not
   * {@code MainActivity}) represents the default icon and MainActivity is never toggled — keeping
   * its deep-link/App-Link intent-filters permanently active regardless of which icon is showing.
   * Without a {@code .default} alias, MainActivity itself is toggled as before (legacy manifests).
   */
  static void applyIcon(Context context, String iconName) {
    PackageManager pm = context.getPackageManager();
    String packageName = context.getPackageName();
    List<String> availableIcons = getAvailableIcons(context);

    ComponentName mainActivity = new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX);
    ComponentName defaultComponent =
        new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX + DEFAULT_ALIAS_SUFFIX);
    boolean hasDefaultAlias = componentExists(pm, defaultComponent);
    ComponentName defaultTarget = hasDefaultAlias ? defaultComponent : mainActivity;

    ComponentName target;
    if (iconName == null || iconName.isEmpty()) {
      target = defaultTarget;
    } else {
      if (!availableIcons.contains(iconName)) {
        throw new IllegalArgumentException(
            "Icon '" + iconName + "' not found. Available icons: " + availableIcons);
      }
      target = new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX + "." + iconName);
    }

    // 1. Enable the target first — guarantees at least one enabled launcher component at all times.
    pm.setComponentEnabledSetting(
        target, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);

    // 2. Disable the default component, unless it *is* the target or it's MainActivity without a
    // dedicated `.default` alias (in which case MainActivity must stay untouched).
    if (!target.equals(defaultTarget) && (hasDefaultAlias || !defaultTarget.equals(mainActivity))) {
      pm.setComponentEnabledSetting(
          defaultTarget,
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          PackageManager.DONT_KILL_APP);
    }

    // 3. Disable every other alternate icon alias.
    for (String availableIcon : availableIcons) {
      ComponentName iconComponent =
          new ComponentName(packageName, packageName + MAIN_ACTIVITY_SUFFIX + "." + availableIcon);
      if (!iconComponent.equals(target)) {
        pm.setComponentEnabledSetting(
            iconComponent,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP);
      }
    }

    // 4. Self-healing safety net: if nothing ended up enabled — shouldn't happen given the
    // ordering above, but guards against a concurrent toggle racing this method — force the
    // default component back on rather than leaving the app with no launcher entry at all.
    if (!isEnabled(pm, target) && !isEnabled(pm, defaultTarget)) {
      pm.setComponentEnabledSetting(
          defaultTarget,
          PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
          PackageManager.DONT_KILL_APP);
    }
  }

  private static boolean componentExists(PackageManager pm, ComponentName component) {
    try {
      // MATCH_DISABLED_COMPONENTS is required here — without it, getActivityInfo throws
      // NameNotFoundException for a *disabled* component even though it's declared in the
      // manifest, which would make this return false as soon as the `.default` alias gets
      // disabled by the first swap (i.e. always, after the first call).
      pm.getActivityInfo(component, PackageManager.MATCH_DISABLED_COMPONENTS);
      return true;
    } catch (PackageManager.NameNotFoundException e) {
      return false;
    }
  }

  private static boolean isEnabled(PackageManager pm, ComponentName component) {
    int state = pm.getComponentEnabledSetting(component);
    return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        || state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
  }
}
