package com.cease.io

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

val StatusGreen = Color(0xFF4CAF50)
val StatusAmber = Color(0xFFFFC107)
val StatusRed = Color(0xFFF44336)

private val CeaseTypography = Typography(
    headlineSmall = Type.Heading,
    titleLarge = Type.Heading,
    titleMedium = Type.BodyMedium,
    titleSmall = Type.SmallMedium,
    bodyLarge = Type.Body,
    bodyMedium = Type.Small,
    bodySmall = Type.Caption,
    labelLarge = Type.BodyMedium,
    labelMedium = Type.Label,
    labelSmall = Type.Overline,
)

@Immutable
class CeaseColors(
    val isDark: Boolean,
    val accent: Color,
    val tabAccent: Color,
    val thumb: Color,
    val thumbOff: Color,
    val track: Color,
    val panel: Color,
    val bar: Color,
    val dock: Color,
    val barInk: Color,
    val barIcon: Color,
    val tabIdle: Color,
    val appLabel: Color,
    val emptyHint: Color,
    val iconPlaceholder: Color,
    val searchField: Color,
    val searchIcon: Color,
    val searchHint: Color,
    val searchInk: Color,
    val row: Color,
    val rowFrozen: Color,
    val rowTitle: Color,
    val rowSubtitle: Color,
    val rowSeparator: Color,
    val checkBorder: Color,
    val checkFill: Color,
    val checkMark: Color,
    val menu: Color,
    val menuInk: Color,
    val divider: Color,
    val menuMuted: Color,
    val sheet: Color,
    val sheetInk: Color,
    val sheetTitle: Color,
    val sheetIconCircle: Color,
    val sheetIconGlyph: Color,
    val settingsBg: Color,
    val settingsBarInk: Color,
    val settingsInk: Color,
    val settingsSecondary: Color,
    val settingsDisabledInk: Color,
    val settingsDisabledSub: Color,
    val switchThumbOff: Color,
    val switchTrackOff: Color,
    val card: Color,
    val onAccent: Color,
)

@Immutable
private class ThemePalette(
    val primary: Color,
    val secondary: Color,
    val onPrimary: Color,
    val canvas: Color? = null,
    val card: Color? = null,
)

private val DarkInk = Color(0xFFE6E6E3)
private val LightInk = Color(0xFF1F1F1D)

private fun paletteFrom(primary: Color, dark: Boolean): ThemePalette {
    val base = if (dark) Color(0xFF121212) else Color.White
    return ThemePalette(
        primary = primary,
        secondary = lerp(base, primary, if (dark) 0.25f else 0.20f),
        onPrimary = if (dark) lerp(primary, Color.Black, 0.8f) else Color.White,
    )
}

private val BluePalette = paletteFrom(Color(0xFF1E88E5), dark = true)
private val LightBluePalette = paletteFrom(Color(0xFF0091EA), dark = false)
private val SparkPalette = ThemePalette(
    primary = Color(0xFF3CBCFD),
    secondary = Color(0xFF1B3358),
    onPrimary = Color(0xFF042247),
    canvas = Color(0xFF1B1A1F),
    card = Color(0xFF16151A),
)

private fun buildColors(isDark: Boolean, p: ThemePalette): CeaseColors {
    val canvas = p.canvas ?: if (isDark) Color(0xFF000000) else Color(0xFFF2F2F0)
    val card = p.card ?: if (isDark) Color(0xFF121212) else Color.White
    val ink = if (isDark) DarkInk else LightInk
    val sub = if (isDark) Color(0xFFA9ACA9) else Color(0xFF646664)
    val bar = if (isDark) Color(0xFFC9CCC9) else Color(0xFF5A5C5A)
    val hint = Color(0xFF8A8D8A)
    val line = if (isDark) Color(0xFF2A2C2A) else Color(0xFFDADCDA)
    val frozen = p.primary.copy(alpha = if (isDark) 0.26f else 0.18f).compositeOver(card)
    return CeaseColors(
        isDark = isDark,
        accent = p.primary,
        tabAccent = p.primary,
        thumb = p.primary,
        thumbOff = p.primary,
        track = card,
        panel = canvas,
        bar = canvas,
        dock = canvas,
        barInk = bar,
        barIcon = ink,
        tabIdle = bar,
        appLabel = bar,
        emptyHint = hint,
        iconPlaceholder = p.secondary,
        searchField = card,
        searchIcon = bar,
        searchHint = if (isDark) Color(0xFF9A9D9A) else Color(0xFF777977),
        searchInk = ink,
        row = card,
        rowFrozen = frozen,
        rowTitle = ink,
        rowSubtitle = sub,
        rowSeparator = line,
        checkBorder = if (isDark) Color(0xFF7A7D7A) else Color(0xFF9A9C9A),
        checkFill = p.primary,
        checkMark = p.onPrimary,
        menu = card,
        menuInk = ink,
        divider = if (isDark) Color(0xFF2E302E) else Color(0xFFDADCDA),
        menuMuted = sub,
        sheet = card,
        sheetInk = ink,
        sheetTitle = ink,
        sheetIconCircle = p.secondary,
        sheetIconGlyph = p.primary,
        settingsBg = canvas,
        settingsBarInk = ink,
        settingsInk = ink,
        settingsSecondary = sub,
        settingsDisabledInk = if (isDark) Color(0xFF6B6E6B) else Color(0xFFAAADAA),
        settingsDisabledSub = if (isDark) Color(0xFF555855) else Color(0xFFBBBDBB),
        switchThumbOff = hint,
        switchTrackOff = if (isDark) Color(0xFF2E302E) else Color(0xFFD0D2D0),
        card = card,
        onAccent = p.onPrimary,
    )
}

private val DarkCeaseColors = buildColors(true, BluePalette)
private val LightCeaseColors = buildColors(false, LightBluePalette)
private val SparkCeaseColors = buildColors(true, SparkPalette)

private val LocalCeaseColors = staticCompositionLocalOf { DarkCeaseColors }

object CeaseTheme {
    val colors: CeaseColors
        @Composable @ReadOnlyComposable get() = LocalCeaseColors.current
}

@Composable
fun ceaseCheckboxColors(): CheckboxColors = CheckboxDefaults.colors(
    checkedColor = CeaseTheme.colors.checkFill,
    uncheckedColor = CeaseTheme.colors.checkBorder,
    checkmarkColor = CeaseTheme.colors.checkMark,
)

@Composable
fun ceaseRadioColors(unselected: Color): RadioButtonColors = RadioButtonDefaults.colors(
    selectedColor = CeaseTheme.colors.accent,
    unselectedColor = unselected,
)

@Composable
fun CeaseTheme(vm: MainViewModel, content: @Composable () -> Unit) {
    val baseDensity = LocalDensity.current
    val appDensity = remember(baseDensity, vm.dpiScale) {
        Density(baseDensity.density * vm.dpiScale, baseDensity.fontScale)
    }
    val c = when (vm.themeMode) {
        ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) DarkCeaseColors else LightCeaseColors
        ThemeMode.LIGHT -> LightCeaseColors
        ThemeMode.DARK -> DarkCeaseColors
        ThemeMode.SPARK -> SparkCeaseColors
    }
    val base = if (c.isDark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = c.accent, onPrimary = c.onAccent,
        primaryContainer = c.sheetIconCircle, onPrimaryContainer = c.menuInk,
        secondary = c.accent, onSecondary = c.onAccent,
        secondaryContainer = c.sheetIconCircle, onSecondaryContainer = c.menuInk,
        tertiary = c.accent, onTertiary = c.onAccent,
        background = c.panel, onBackground = c.menuInk,
        surface = c.menu, onSurface = c.menuInk,
        surfaceVariant = c.card, onSurfaceVariant = c.menuMuted,
        surfaceContainerLowest = c.card, surfaceContainerLow = c.card, surfaceContainer = c.card,
        surfaceContainerHigh = c.card, surfaceContainerHighest = c.card,
        surfaceTint = c.accent,
        outline = c.checkBorder, outlineVariant = c.divider,
    )
    MaterialTheme(colorScheme = scheme, typography = CeaseTypography) {
        CompositionLocalProvider(LocalCeaseColors provides c, LocalDensity provides appDensity) { content() }
    }
}

object CeaseShapes {
    val Card = RoundedCornerShape(20.dp)
    val Menu = RoundedCornerShape(24.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Placeholder = RoundedCornerShape(12.dp)
    val Pill = RoundedCornerShape(50)
}
