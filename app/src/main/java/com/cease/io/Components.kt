package com.cease.io

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier =
    clickable(interactionSource = null, indication = null, onClick = onClick)

@Composable
fun AppIcon(pkg: String, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current.applicationContext
    val icon by produceState<ImageBitmap?>(IconCache.get(pkg), pkg) {
        if (value == null) value = withContext(Dispatchers.IO) { IconCache.load(ctx, pkg) }
    }
    val bmp = icon
    if (bmp != null) {
        Image(bitmap = bmp, contentDescription = null, modifier = modifier.size(size))
    } else {
        Box(modifier.size(size).background(CeaseTheme.colors.iconPlaceholder, CeaseShapes.Placeholder))
    }
}

@Composable
fun MessageToast(vm: MainViewModel) {
    val ctx = LocalContext.current
    LaunchedEffect(vm.message) {
        vm.message?.let { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show(); vm.message = null }
    }
}

@Composable
fun CeaseSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onClose: () -> Unit,
    autoFocus: Boolean = false,
) {
    val colors = CeaseTheme.colors
    val focus = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { focus.requestFocus() }

    Surface(
        shape = CeaseShapes.Pill,
        color = colors.searchField,
        shadowElevation = if (colors.isDark) 0.dp else 3.dp,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
    ) {
        Row(Modifier.height(56.dp).padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, contentDescription = null, tint = colors.searchIcon)
            Box(Modifier.weight(1f).padding(start = 12.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(placeholder, color = colors.searchHint, style = Type.Body)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = Type.Body.copy(color = colors.searchInk),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                )
            }

            IconButton(onClick = { if (value.isNotEmpty()) onValueChange("") else onClose() }) {
                Icon(Icons.Default.Close, contentDescription = "Clear", tint = colors.searchIcon)
            }
        }
    }
}

@Composable
fun CeaseMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = CeaseShapes.Menu,
        containerColor = CeaseTheme.colors.menu,
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        content = content,
    )
}

@Composable
fun CeaseMenuItem(text: @Composable () -> Unit, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { ProvideTextStyle(Type.Body) { text() } },
        onClick = onClick,
        colors = MenuDefaults.itemColors(textColor = CeaseTheme.colors.menuInk),
    )
}

@Composable
fun DialogButton(text: String, onClick: () -> Unit, color: Color = CeaseTheme.colors.accent) {
    TextButton(
        onClick = onClick,
        shape = CeaseShapes.Pill,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
    ) { Text(text, style = Type.BodyMedium) }
}

@Composable
fun CeaseDialog(
    onDismiss: () -> Unit,
    title: String? = null,
    confirmButton: @Composable () -> Unit = {},
    dismissButton: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = CeaseShapes.Dialog,
        containerColor = CeaseTheme.colors.menu,
        tonalElevation = 0.dp,
        title = title?.let { { Text(it, color = CeaseTheme.colors.menuInk, style = Type.Heading) } },
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
    )
}

@Composable
fun CeaseConfirmDialog(
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    CeaseDialog(
        onDismiss = onDismiss,
        confirmButton = { DialogButton(confirmLabel, onConfirm) },
        dismissButton = { DialogButton(dismissLabel, onDismiss) },
    ) {
        Text(message, color = CeaseTheme.colors.menuInk, style = Type.Body)
    }
}

@Composable
fun UnfreezeAllDialog(vm: MainViewModel, currentTabOnly: Boolean = false, onDismiss: () -> Unit) {
    CeaseConfirmDialog(
        message = if (currentTabOnly && vm.tabsEnabled) "Are you sure you want to unfreeze all apps in this tab?"
                  else "Are you sure you want to unfreeze all apps in your tabs?",
        confirmLabel = "Unfreeze",
        dismissLabel = "Cancel",
        onConfirm = { onDismiss(); if (currentTabOnly) vm.unfreezeCurrentTab() else vm.unfreezeAll() },
        onDismiss = onDismiss,
    )
}

@Composable
fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    inkColor: Color,
    mutedColor: Color,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().clip(CeaseShapes.Placeholder).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = ceaseRadioColors(mutedColor),
        )
        Text(label, color = inkColor, style = Type.Body, modifier = Modifier.weight(1f).padding(start = 8.dp))
        trailing()
    }
}

@Composable
fun CeaseStarIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    iconSize: Dp = 24.dp,
) {
    Icon(
        painter = painterResource(R.drawable.ic_cease_star),
        contentDescription = null,
        tint = color,
        modifier = modifier.size(iconSize),
    )
}
