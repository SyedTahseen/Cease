package com.cease.io

import android.util.Log

private const val TAG = "RootShell"

private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)*")

fun isSafePackageName(name: String): Boolean = PACKAGE_NAME.matches(name)

object RootShell {
    data class Result(val success: Boolean, val output: String)

    fun isRootAvailable(): Boolean = run("id").let { it.success && it.output.contains("uid=0") }

    fun run(vararg commands: String): Result {
        if (commands.isEmpty()) return Result(true, "")
        var process: Process? = null
        return try {
            val su = ProcessBuilder("su").redirectErrorStream(true).start().also { process = it }
            su.outputStream.bufferedWriter().use { writer ->
                writer.write("status=0")
                writer.newLine()
                commands.forEach { writer.write("$it || status=1"); writer.newLine() }
                writer.write("exit \$status")
                writer.newLine()
            }
            val output = su.inputStream.bufferedReader().use { it.readText() }
            Result(su.waitFor() == 0, output.trim())
        } catch (e: Exception) {
            Log.w(TAG, "su failed", e)
            Result(false, e.message ?: "su not available")
        } finally {
            process?.destroy()
        }
    }

    fun freeze(packages: Collection<String>): Result = freezeAndStop(packages, emptyList())

    fun forceStop(packages: Collection<String>): Result = freezeAndStop(emptyList(), packages)

    fun unfreeze(packages: Collection<String>): Result =
        run(*packages.filter(::isSafePackageName).map { "pm enable $it" }.toTypedArray())

    fun freezeAndStop(toFreeze: Collection<String>, toStop: Collection<String>): Result =
        run(
            *(
                toFreeze.filter(::isSafePackageName).map { "pm disable-user --user 0 $it" } +
                    toStop.filter(::isSafePackageName).map { "am force-stop $it" }
                ).toTypedArray(),
        )
}
