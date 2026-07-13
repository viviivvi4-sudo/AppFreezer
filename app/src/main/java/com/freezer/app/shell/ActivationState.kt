package com.freezer.app.shell

import android.content.Context
import android.content.pm.PackageManager
import android.os.Process

/**
 * Checks whether the one-time `adb shell pm grant ...` activation step has
 * already been completed for this install. The app never requests these
 * permissions through a runtime dialog (Android won't show one for them);
 * the user grants them once, outside the app, using ADB - either from a PC
 * or from a second Android device connected over an OTG cable running a
 * terminal/ADB-over-network app.
 */
object ActivationState {

    val requiredPermissions = listOf(
        "android.permission.PACKAGE_USAGE_STATS",
        "android.permission.FORCE_STOP_PACKAGES",
    )

    fun packageName(context: Context): String = context.packageName

    fun adbCommands(context: Context): List<String> {
        val pkg = packageName(context)
        return requiredPermissions.map { perm -> "adb shell pm grant $pkg $perm" }
    }

    fun isFullyActivated(context: Context): Boolean =
        requiredPermissions.all { hasPermission(context, it) }

    fun hasPermission(context: Context, permission: String): Boolean {
        return try {
            context.packageManager.checkPermission(permission, context.packageName) ==
                PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    /** True when this process is literally running as the adb shell UID (rare, but possible
     *  for tools launched directly via `adb shell am start`). Not required for normal use. */
    fun isShellUid(): Boolean = Process.myUid() == 2000
}
