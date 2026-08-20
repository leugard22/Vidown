package app.vidown.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val StaticDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLow = Color(0xFF141419),
    surfaceContainer = Color(0xFF181820),
    surfaceContainerHigh = Color(0xFF20202A),
    surfaceContainerHighest = Color(0xFF282834),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val StaticLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLow = Color(0xFFF7F4F9),
    surfaceContainer = Color(0xFFF1EEF4),
    surfaceContainerHigh = Color(0xFFEBE8EE),
    surfaceContainerHighest = Color(0xFFE5E2E8),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun Theme(
    appTheme: String = "system",
    dynamicColor: Boolean = false,
    colorAccent: String = "default",
    content: @Composable () -> Unit
) {
    val systemInDark = isSystemInDarkTheme()
    val isOled = appTheme == "oled"
    val isDark = when (appTheme) {
        "light" -> false
        "dark", "oled" -> true
        else -> systemInDark
    }

    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> getAccentDarkScheme(colorAccent)
        else -> getAccentLightScheme(colorAccent)
    }

    val colorScheme = if (isOled) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF101014),
            surfaceContainerLow = Color(0xFF08080A),
            surfaceContainer = Color(0xFF101014),
            surfaceContainerHigh = Color(0xFF18181E),
            surfaceContainerHighest = Color(0xFF22222A)
        )
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val wic = WindowCompat.getInsetsController(window, view)
                wic.isAppearanceLightStatusBars = !isDark
                wic.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CustomTypography,
        shapes = CustomShapes,
        content = content
    )
}

private fun getAccentLightScheme(accent: String) = when (accent) {
    "ocean_blue" -> StaticLightColorScheme.copy(
        primary = OceanBluePrimary,
        primaryContainer = OceanBlueLightPrimaryContainer
    )
    "emerald_green" -> StaticLightColorScheme.copy(
        primary = EmeraldGreenPrimary,
        primaryContainer = EmeraldGreenLightPrimaryContainer
    )
    "sunset_orange" -> StaticLightColorScheme.copy(
        primary = SunsetOrangePrimary,
        primaryContainer = SunsetOrangeLightPrimaryContainer
    )
    "crimson_red" -> StaticLightColorScheme.copy(
        primary = CrimsonRedPrimary,
        primaryContainer = CrimsonRedLightPrimaryContainer
    )
    else -> StaticLightColorScheme
}

private fun getAccentDarkScheme(accent: String) = when (accent) {
    "ocean_blue" -> StaticDarkColorScheme.copy(
        primary = OceanBlueDarkPrimary,
        primaryContainer = OceanBlueDarkPrimaryContainer
    )
    "emerald_green" -> StaticDarkColorScheme.copy(
        primary = EmeraldGreenDarkPrimary,
        primaryContainer = EmeraldGreenDarkPrimaryContainer
    )
    "sunset_orange" -> StaticDarkColorScheme.copy(
        primary = SunsetOrangeDarkPrimary,
        primaryContainer = SunsetOrangeDarkPrimaryContainer
    )
    "crimson_red" -> StaticDarkColorScheme.copy(
        primary = CrimsonRedDarkPrimary,
        primaryContainer = CrimsonRedDarkPrimaryContainer
    )
    else -> StaticDarkColorScheme
}
