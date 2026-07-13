#!/system/bin/sh
# AppFreezer one-shot activation script.
# Run this once via: adb shell sh <path-shown-in-app>
# It grants the two permissions AppFreezer needs and exits - nothing is
# installed, nothing persists beyond these permission grants, and you can
# revoke them at any time with `pm revoke`.

PKG="com.freezer.app"

pm grant "$PKG" android.permission.PACKAGE_USAGE_STATS
pm grant "$PKG" android.permission.FORCE_STOP_PACKAGES
appops set "$PKG" GET_USAGE_STATS allow

echo "AppFreezer activation complete for $PKG"
