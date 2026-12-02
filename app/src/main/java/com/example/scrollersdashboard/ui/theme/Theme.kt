package com.example.scrollersdashboard.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

val AppInk: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface
val AppMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val AppSubtle: Color
    @Composable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color(0xFF8B929E) else Color(0xFF687788)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB9CCFF),
    secondary = Color(0xFF9CD2D5),
    tertiary = AmberPremium,
    background = ObsidianBlack,
    surface = OnyxSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color(0xFFF1F5FA),
    onSurfaceVariant = Color(0xFFB4C0CE)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF3C5FAD),
    secondary = Color(0xFF297D83),
    tertiary = Color(0xFF815B91),
    background = Color(0xFFF0F5F8),
    surface = Color(0xFFF9FCFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF172434),
    onSurface = Color(0xFF172434),
    onSurfaceVariant = Color(0xFF56687A)
)

@Composable
fun ScrollersDashboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled by default for better control over the "Premium Obsidian" look
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
