package uz.bakhrom.clock.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = VioletLight,
    onPrimary = Color(0xFF21005D),
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondaryContainer = VioletContainerDark,
    onSecondaryContainer = Color(0xFFE9DDFF),
    background = Night,
    surface = Night,
    onBackground = Chalk,
    onSurface = Chalk,
    surfaceVariant = CardSurfaceDark,
    onSurfaceVariant = ChalkSoft,
    surfaceContainer = Color(0xFF1B1A22),
    surfaceContainerHigh = CardSurfaceDark,
    surfaceContainerHighest = CardSurfaceDark,
    outlineVariant = LineDark,
)

private val LightColorScheme = lightColorScheme(
    primary = Violet,
    onPrimary = Color.White,
    primaryContainer = VioletContainer,
    onPrimaryContainer = OnVioletContainer,
    secondaryContainer = VioletContainer,
    onSecondaryContainer = OnVioletContainer,
    background = Paper,
    surface = Paper,
    onBackground = Ink,
    onSurface = Ink,
    surfaceVariant = CardSurface,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Color(0xFFF4F0FA),
    surfaceContainerHigh = CardSurface,
    surfaceContainerHighest = CardSurface,
    outlineVariant = Line,
)

@Composable
fun ClockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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