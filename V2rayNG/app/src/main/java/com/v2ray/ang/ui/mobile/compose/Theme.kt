package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private val LightColor = lightColorScheme(
    primary = Color(0xFF000000), // Black
    onPrimary = Color(0xFFFFFFFF), // White
    primaryContainer = Color(0xFFE0E0E0), // Light Gray
    onPrimaryContainer = Color(0xFF000000), // Black
    secondary = Color(0xFFf97910), // Orange
    onSecondary = Color(0xFFFFFFFF), // White
    secondaryContainer = Color(0xFFFFE8D6), // Pale Orange
    onSecondaryContainer = Color(0xFF2B1700), // Dark Brown
    tertiary = Color(0xFF009966), // Green
    onTertiary = Color(0xFFFFFFFF), // White
    tertiaryContainer = Color(0xFFA0F2D0), // Light Green
    onTertiaryContainer = Color(0xFF00201A), // Dark Teal
    error = Color(0xFFBA1A1A), // Red
    errorContainer = Color(0xFFFFDAD6), // Light Red
    onError = Color(0xFFFFFFFF), // White
    onErrorContainer = Color(0xFF410002), // Dark Red
    background = Color(0xFFFFFFFF), // White
    onBackground = Color(0xFF1C1B1F), // Near Black
    surface = Color(0xFFFFFFFF), // White
    onSurface = Color(0xFF1C1B1F), // Near Black
    surfaceVariant = Color(0xFFE7E0EC), // Light Purple Gray
    onSurfaceVariant = Color(0xFF49454F), // Dark Gray
    outline = Color(0xFF79747E), // Medium Gray
    outlineVariant = Color(0xFFCAC4D0), // Light Gray
    inverseSurface = Color(0xFF313033), // Dark Gray
    inverseOnSurface = Color(0xFFF4EFF4), // Very Light Gray
    inversePrimary = Color(0xFFC0C0C0), // Silver Gray
    scrim = Color(0xFF000000), // Black
    surfaceTint = Color(0xFF000000), // Black
    surfaceContainerLowest = Color(0xFFFFFFFF), // White
    surfaceContainerLow = Color(0xFFF7F7F7), // Very Light Gray
    surfaceContainer = Color(0xFFF1F1F1), // Light Gray
    surfaceContainerHigh = Color(0xFFEBEBEB), // Light Gray
    surfaceContainerHighest = Color(0xFFE5E5E5), // Light Gray
)

private val DarkColor = darkColorScheme(
    primary = Color(0xFFC0C0C0), // Silver Gray
    onPrimary = Color(0xFF303030), // Dark Gray
    primaryContainer = Color(0xFF474747), // Gray
    onPrimaryContainer = Color(0xFFE0E0E0), // Light Gray
    secondary = Color(0xFFf97910), // Orange
    onSecondary = Color(0xFF4E2600), // Dark Brown
    secondaryContainer = Color(0xFF6F3800), // Brown
    onSecondaryContainer = Color(0xFFFFE8D6), // Pale Orange
    tertiary = Color(0xFF83D6B5), // Mint Green
    onTertiary = Color(0xFF00382E), // Dark Teal
    tertiaryContainer = Color(0xFF005143), // Teal
    onTertiaryContainer = Color(0xFFA0F2D0), // Light Green
    error = Color(0xFFFFB4AB), // Light Red
    errorContainer = Color(0xFF93000A), // Dark Red
    onError = Color(0xFF690005), // Deep Red
    onErrorContainer = Color(0xFFFFDAD6), // Light Red
    background = Color(0xFF1C1B1F), // Near Black
    onBackground = Color(0xFFE6E1E5), // Light Gray
    surface = Color(0xFF1C1B1F), // Near Black
    onSurface = Color(0xFFE6E1E5), // Light Gray
    surfaceVariant = Color(0xFF49454F), // Dark Gray
    onSurfaceVariant = Color(0xFFCAC4D0), // Light Gray
    outline = Color(0xFF938F99), // Grayish Purple
    outlineVariant = Color(0xFF49454F), // Dark Gray
    inverseSurface = Color(0xFFE6E1E5), // Light Gray
    inverseOnSurface = Color(0xFF1C1B1F), // Near Black
    inversePrimary = Color(0xFF000000), // Black
    scrim = Color(0xFF000000), // Black
    surfaceTint = Color(0xFFC0C0C0), // Silver Gray
    surfaceContainerLowest = Color(0xFF0F0F12), // Near Black
    surfaceContainerLow = Color(0xFF1A191D), // Dark Gray
    surfaceContainer = Color(0xFF1E1D21), // Dark Gray
    surfaceContainerHigh = Color(0xFF282729), // Dark Gray
    surfaceContainerHighest = Color(0xFF333234), // Dark Gray
)

// Semantic Colors (FlClash Prism Palette)
val colorPing = PrismTokens.Success
val colorPingRed = PrismTokens.Error
val colorConfigType = PrismTokens.Warning
val colorFabActive = Color(PrismTokens.DefaultPrimaryHex)
val colorFabInactiveLight = Color(0xFF9C9C9C)
val colorFabInactiveDark = Color(0xFF646464)
val dividerColorLight = Color(0x14000000)
val dividerColorDark = Color(0x14FFFFFF)

private const val PREF_PRISM_ACCENT_COLOR = "pref_prism_accent_color"
private const val PREF_PRISM_PURE_BLACK = "pref_prism_pure_black"

private fun buildFlClashLightScheme(accent: Color): androidx.compose.material3.ColorScheme {
    val onAccent = if (accent.luminance() > 0.55f) Color(0xFF1A1C1E) else Color.White
    return lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.14f),
        onPrimaryContainer = accent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accent.copy(alpha = 0.12f),
        onSecondaryContainer = accent,
        tertiary = PrismTokens.Success,
        onTertiary = Color.White,
        error = PrismTokens.Error,
        onError = Color.White,
        background = Color(0xFFF2F3F7),
        onBackground = Color(0xFF1A1C1E),
        surface = Color(0xFFF2F3F7),
        onSurface = Color(0xFF1A1C1E),
        surfaceVariant = Color(0xFFECEEF2),
        onSurfaceVariant = Color(0xFF5E636B),
        outline = Color(0x33000000),
        outlineVariant = Color(0x14000000),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F8FA),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFECEEF2),
        surfaceContainerHighest = Color(0xFFE3E5EA),
    )
}

private fun buildFlClashDarkScheme(
    accent: Color,
    pureBlack: Boolean,
): androidx.compose.material3.ColorScheme {
    val onAccent = if (accent.luminance() > 0.55f) Color(0xFF111316) else Color.White
    return darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accent.copy(alpha = 0.22f),
        onPrimaryContainer = accent,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accent.copy(alpha = 0.18f),
        onSecondaryContainer = accent,
        tertiary = PrismTokens.Success,
        onTertiary = Color(0xFF00382E),
        error = PrismTokens.ErrorDark,
        onError = Color(0xFF690005),
        background = if (pureBlack) Color.Black else Color(0xFF111316),
        onBackground = Color(0xFFF5F6F8),
        surface = if (pureBlack) Color.Black else Color(0xFF111316),
        onSurface = Color(0xFFF5F6F8),
        surfaceVariant = if (pureBlack) Color(0xFF1C1E22) else Color(0xFF2A2D33),
        onSurfaceVariant = Color(0xFFA0A5B0),
        outline = Color(0x33FFFFFF),
        outlineVariant = if (pureBlack) Color(0x1FFFFFFF) else Color(0x14FFFFFF),
        surfaceContainerLowest = if (pureBlack) Color.Black else Color(0xFF0D0E11),
        surfaceContainerLow = if (pureBlack) Color(0xFF0B0C0E) else Color(0xFF17191D),
        surfaceContainer = if (pureBlack) Color(0xFF121316) else Color(0xFF1E2025),
        surfaceContainerHigh = if (pureBlack) Color(0xFF1C1E22) else Color(0xFF2A2D33),
        surfaceContainerHighest = if (pureBlack) Color(0xFF272A30) else Color(0xFF363941),
    )
}

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, false)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    private val _accentColorHex = MutableStateFlow(
        (MmkvManager.decodeSettingsString(PREF_PRISM_ACCENT_COLOR, null)?.toLongOrNull())
            ?: PrismTokens.DefaultPrimaryHex
    )
    val accentColorHex: StateFlow<Long> = _accentColorHex.asStateFlow()

    private val _pureBlack = MutableStateFlow(
        MmkvManager.decodeSettingsBool(PREF_PRISM_PURE_BLACK, false)
    )
    val pureBlack: StateFlow<Boolean> = _pureBlack.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun setAccentColorHex(hex: Long) {
        MmkvManager.encodeSettings(PREF_PRISM_ACCENT_COLOR, hex.toString())
        _accentColorHex.value = hex
    }

    fun setPureBlack(enabled: Boolean) {
        MmkvManager.encodeSettings(PREF_PRISM_PURE_BLACK, enabled)
        _pureBlack.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, false)
        _accentColorHex.value =
            (MmkvManager.decodeSettingsString(PREF_PRISM_ACCENT_COLOR, null)?.toLongOrNull())
                ?: PrismTokens.DefaultPrimaryHex
        _pureBlack.value =
            MmkvManager.decodeSettingsBool(PREF_PRISM_PURE_BLACK, false)
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

@Composable
fun AppTheme(
    darkTheme: Boolean = resolveDarkTheme(),
    content: @Composable () -> Unit
) {
    val dynamicColor by ThemeManager.dynamicColorEnabled.collectAsState()
    val accentHex by ThemeManager.accentColorHex.collectAsState()
    val pureBlack by ThemeManager.pureBlack.collectAsState()
    val context = LocalContext.current

    val rawAccent = Color(accentHex)
    val animatedAccent by animateColorAsState(
        targetValue = rawAccent,
        animationSpec = tween(durationMillis = PrismMotion.ThemeCrossFadeMs),
        label = "accentColor",
    )

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> buildFlClashDarkScheme(animatedAccent, pureBlack)
        else -> buildFlClashLightScheme(animatedAccent)
    }

    val prismSurface = buildPrismSurfaceColors(
        primary = colorScheme.primary,
        onPrimary = colorScheme.onPrimary,
        dark = darkTheme,
        pureBlack = pureBlack && darkTheme,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalPrismSurface provides prismSurface,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialTheme(
            colorScheme = colorScheme
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
