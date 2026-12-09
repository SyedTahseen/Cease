package com.cease.io

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DELAY_OPTIONS_SEC = listOf(0, 60, 300)

private fun delayLabel(sec: Int) = when (sec) {
    0 -> "Instant"
    60 -> "1 min"
    300 -> "5 min"
    else -> "$sec sec"
}

@Composable
fun AutoFreezeScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    SettingsPage(title = "Auto freeze", onBack = { vm.closeAutoFreeze() }) {
        SectionLabel("Trigger")
        DropdownSettingRow(
            title = "Auto freeze when",
            value = vm.autoMode.label,
            options = AutoMode.entries.map { mode ->
                mode.label to {
                    vm.updateAutoMode(mode)
                    if (mode != AutoMode.NEVER && !ctx.hasNotificationPermission()) {
                        permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            },
        )

        DropdownSettingRow(
            title = "Screen off delay",
            value = delayLabel(vm.screenOffDelaySec),
            enabled = vm.autoMode == AutoMode.SCREEN_OFF,
            options = DELAY_OPTIONS_SEC.map { sec -> delayLabel(sec) to { vm.updateScreenOffDelay(sec) } },
        )

        SectionLabel("Except for")
        SwitchSettingRow("Charging", vm.exceptCharging) { vm.updateExceptCharging(it) }
        SwitchSettingRow("Apps with notifications", vm.exceptNotifications) { vm.updateExceptNotifications(it) }
        SwitchSettingRow("Apps in foreground", vm.exceptForeground) { vm.updateExceptForeground(it) }

        Text(
            "Auto freeze runs a small background service and freezes the apps in your list using root. " +
                "Detecting Home taps depends on your Android version and device.",
            color = CeaseTheme.colors.settingsSecondary,
            style = Type.Small,
            modifier = Modifier.padding(16.dp),
        )
    }
}
