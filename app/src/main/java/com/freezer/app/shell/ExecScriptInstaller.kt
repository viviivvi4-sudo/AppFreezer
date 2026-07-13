package com.freezer.app.shell

import android.content.Context
import java.io.File

/**
 * Copies the bundled `exec.sh` activation script from assets into the app's
 * external files directory. That location is readable by the shell over adb
 * without any extra permission, which is what lets the whole one-time setup
 * collapse into a single command:
 *
 *   adb shell sh /storage/emulated/0/Android/data/<package>/files/exec.sh
 *
 * instead of typing out each `pm grant` line by hand - the same shape of
 * command Brevent-style freezers use.
 */
object ExecScriptInstaller {

    private const val SCRIPT_NAME = "exec.sh"

    fun install(context: Context): File? {
        val targetDir = context.getExternalFilesDir(null) ?: return null
        val target = File(targetDir, SCRIPT_NAME)
        return try {
            context.assets.open(SCRIPT_NAME).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            target.setReadable(true, false)
            target.setExecutable(true, false)
            target
        } catch (e: Exception) {
            null
        }
    }

    /** Installs the script (if needed) and returns the single adb command to run it. */
    fun adbCommand(context: Context): String? {
        val file = install(context) ?: return null
        return "adb shell sh ${file.absolutePath}"
    }
}
