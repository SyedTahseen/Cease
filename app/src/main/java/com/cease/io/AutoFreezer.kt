package com.cease.io

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.util.Log

private const val TAG = "AutoFreezer"

object AutoFreezer {
    data class Result(val frozen: Int, val stopped: Int) {
        val total get() = frozen + stopped
    }

    private val NOTIFICATION_PKG = Regex("""NotificationRecord\(\S+\s+pkg=([A-Za-z0-9_.]+)""")
    private val RESUMED_PKG = Regex("""ActivityRecord\{\S+ u\d+ ([A-Za-z0-9_.]+)/""")
    private val NONE = Result(0, 0)

    fun run(ctx: Context): Result {
        val prefs = AppPrefs(ctx)
        if (prefs.exceptCharging && isCharging(ctx)) return NONE

        val pm = ctx.packageManager
        val modeOf = prefs.modeResolver()
        val blocked = ctx.protectedPackages()
        val candidates = prefs.listPkgs().filter {
            it !in blocked && needsAction(pm, it, modeOf(it))
        }
        if (candidates.isEmpty()) return NONE

        val skip = mutableSetOf<String>()
        if (prefs.exceptNotifications) {
            skip += scanPackages("dumpsys notification --noredact | grep 'NotificationRecord('", NOTIFICATION_PKG) ?: return NONE
        }
        if (prefs.exceptForeground) {
            skip += scanPackages("dumpsys activity activities | grep -E 'ResumedActivity'", RESUMED_PKG) ?: return NONE
        }
        val targets = candidates.filter { it !in skip }
        if (targets.isEmpty()) return NONE

        val toFreeze = targets.filter { modeOf(it) == Mode.FREEZE }
        val toStop = targets.filter { modeOf(it) == Mode.FORCE_STOP }
        val result = RootShell.freezeAndStop(toFreeze = toFreeze, toStop = toStop)
        if (!result.success) Log.w(TAG, "Auto freeze command failed: ${result.output.take(200)}")
        return Result(toFreeze.size, toStop.size)
    }

    private fun scanPackages(command: String, pattern: Regex): Set<String>? {
        val result = RootShell.run("$command ; true")
        if (!result.success) return null
        return pattern.findAll(result.output).map { it.groupValues[1] }.toSet()
    }

    private fun needsAction(pm: PackageManager, pkg: String, mode: Mode): Boolean {
        val info = try {
            pm.appInfo(pkg)
        } catch (_: PackageManager.NameNotFoundException) {
            return false
        }
        return if (mode == Mode.FREEZE) info.enabled else !info.isStopped
    }

    private fun isCharging(ctx: Context): Boolean {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return (i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
    }
}
