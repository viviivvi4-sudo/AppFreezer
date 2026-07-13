package com.freezer.app.freeze

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.app.usage.UsageStatsManager
import com.freezer.app.shell.ShizukuBridge

/**
 * Freezes a background app the same conceptual way the well-known no-root
 * freezer utilities do: it calls ActivityManager's package-level force-stop
 * method through reflection. That method is normally restricted to holders
 * of the signature-level FORCE_STOP_PACKAGES permission - which is exactly
 * the permission the one-time ADB activation step in [ActivationState]
 * grants. Without that grant, calls here simply fail gracefully and the UI
 * reports "not activated" - unless Shizuku is available and has already
 * been granted permission, in which case the same command runs through
 * Shizuku's privileged process instead.
 *
 * On top of that, when USAGE_STATS access has been granted, we also push
 * the target app into the rarest "standby bucket" so the system throttles
 * its background jobs/alarms/network even after it restarts - a softer,
 * reversible form of restriction that does not require any special
 * permission beyond PACKAGE_USAGE_STATS.
 */
class AppFreezeManager(private val context: Context) {

    sealed class FreezeResult {
        object Success : FreezeResult()
        object NotActivated : FreezeResult()
        data class Failed(val reason: String) : FreezeResult()
    }

    fun forceStop(packageName: String): FreezeResult {
        val local = forceStopLocally(packageName)
        if (local != FreezeResult.NotActivated) return local

        if (ShizukuBridge.hasPermission()) {
            val result = ShizukuBridge.run("am force-stop $packageName")
            return if (result.exitCode == 0) {
                restrictBackgroundActivity(packageName)
                FreezeResult.Success
            } else {
                FreezeResult.Failed(result.output.ifBlank { "Shizuku command failed" })
            }
        }

        return FreezeResult.NotActivated
    }

    private fun forceStopLocally(packageName: String): FreezeResult {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val method = am.javaClass.getMethod("forceStopPackage", String::class.java)
            method.isAccessible = true
            method.invoke(am, packageName)
            restrictBackgroundActivity(packageName)
            FreezeResult.Success
        } catch (e: SecurityException) {
            FreezeResult.NotActivated
        } catch (e: NoSuchMethodException) {
            FreezeResult.Failed("API unavailable on this Android version")
        } catch (e: Exception) {
            FreezeResult.NotActivated
        }
    }

    private fun restrictBackgroundActivity(packageName: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val method = usm.javaClass.getMethod(
                "setAppStandbyBucket",
                String::class.java,
                Int::class.javaPrimitiveType,
            )
            // 50 = STANDBY_BUCKET_RESTRICTED
            method.invoke(usm, packageName, 50)
        } catch (_: Exception) {
            // Best-effort only; ignore if unavailable.
        }
    }
}

