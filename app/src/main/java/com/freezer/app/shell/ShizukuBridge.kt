package com.freezer.app.shell

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.lang.reflect.Method

/**
 * Optional alternate activation path for people who already run Shizuku
 * (https://shizuku.rikka.app). Shizuku's own service is started by the user
 * beforehand, once, via ADB or root — exactly like the manual activation
 * flow in [ActivationState], just managed by a separate, well known app.
 * If it's running, AppFreezer can ask it directly for permission instead of
 * walking through the ADB steps again.
 */
object ShizukuBridge {

    // `Shizuku.newProcess` is hidden (private) in `dev.rikka.shizuku:api:13.1.5`
    // on purpose - upstream wants apps to use an AIDL UserService instead for
    // production use. For a simple case like this, calling it via reflection
    // is the same approach the official Shizuku-API demo app uses.
    private var newProcessMethod: Method? = null

    @Synchronized
    private fun getNewProcessMethod(): Method {
        val cached = newProcessMethod
        if (cached != null) return cached

        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        newProcessMethod = method
        return method
    }

    const val REQUEST_CODE = 9421

    fun isAvailable(): Boolean = try {
        Shizuku.pingBinder()
    } catch (e: Throwable) {
        false
    }

    fun hasPermission(): Boolean = try {
        isAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (e: Throwable) {
        false
    }

    fun requestPermission() {
        try {
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (_: Throwable) {
            // Shizuku not installed/running; the caller should fall back to
            // the manual ADB activation options instead.
        }
    }

    /** Runs a shell command with the identity Shizuku is running as (shell or root). */
    fun run(command: String): ShellExecutor.Result {
        return try {
            val method = getNewProcessMethod()
            val process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as Process
            val output = process.inputStream.bufferedReader().readText().trimEnd()
            val exit = process.waitFor()
            ShellExecutor.Result(command, output, exit)
        } catch (e: Throwable) {
            ShellExecutor.Result(command, "Shizuku error: ${e.message}", -1)
        }
    }
}
