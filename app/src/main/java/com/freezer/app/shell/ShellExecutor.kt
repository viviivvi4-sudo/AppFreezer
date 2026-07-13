package com.freezer.app.shell

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Thin wrapper around a plain Android shell (`/system/bin/sh`) that lets the
 * user type and run ordinary shell commands from inside the app, the same
 * way they would over `adb shell`.
 *
 * This intentionally does NOT attempt any privilege escalation on its own.
 * It runs with whatever UID the app process already has. If the one-time
 * ADB activation step (see ActivationScreen) has granted the app additional
 * permissions, commands that rely on those permissions (e.g. force-stopping
 * another package through [com.freezer.app.freeze.AppFreezeManager]) will
 * work; everything else behaves like a normal, unprivileged shell.
 */
object ShellExecutor {

    data class Result(
        val command: String,
        val output: String,
        val exitCode: Int,
    )

    suspend fun run(command: String, timeoutMs: Long = 15_000): Result = withContext(Dispatchers.IO) {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return@withContext Result(command, "", 0)

        val process = ProcessBuilder("/system/bin/sh", "-c", trimmed)
            .redirectErrorStream(true)
            .start()

        val output = StringBuilder()
        BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.appendLine(line)
            }
        }

        val finished = process.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)
        if (!finished) {
            process.destroyForcibly()
            output.appendLine("[timed out after ${timeoutMs}ms]")
        }

        Result(
            command = trimmed,
            output = output.toString().trimEnd(),
            exitCode = if (finished) process.exitValue() else -1,
        )
    }
}
