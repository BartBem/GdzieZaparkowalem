
package com.example.gdziezaparkowalem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF247A47),
    onPrimary = Color.White,
    background = Color(0xFFF8FAF8),
    onBackground = Color(0xFF183B26),
    surface = Color.White,
    onSurface = Color(0xFF183B26),
    onSurfaceVariant = Color(0xFF58695C),
    primaryContainer = Color(0xFFE5F1E7),
    onPrimaryContainer = Color(0xFF183B26),
    secondaryContainer = Color(0xFFEAF5EB),
    onSecondaryContainer = Color(0xFF183B26),
    error = Color(0xFFB42318)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8BD6A1),
    onPrimary = Color(0xFF103820),
    background = Color(0xFF101A14),
    onBackground = Color(0xFFE1F0E5),
    surface = Color(0xFF1C2A21),
    onSurface = Color(0xFFE1F0E5),
    onSurfaceVariant = Color(0xFFA8BCAF),
    primaryContainer = Color(0xFF254735),
    onPrimaryContainer = Color(0xFFD5F5DF),
    secondaryContainer = Color(0xFF263E30),
    onSecondaryContainer = Color(0xFFD5F5DF),
    error = Color(0xFFFFB4AB)
)

val LocalLightLux = compositionLocalOf<Float?> { null }

@Composable
fun ParkingTheme(
    darkMode: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkMode) {
            DarkColors
        } else {
            LightColors
        },
        content = content
    )
}

// Wspólne kolory dla wszystkich ekranów

val Green: Color
    @Composable
    get() = MaterialTheme.colorScheme.primary

val DarkGreen: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurface

val GrayText: Color
    @Composable
    get() = MaterialTheme.colorScheme.onSurfaceVariant

val Background: Color
    @Composable
    get() = MaterialTheme.colorScheme.background

val LightGreen: Color
    @Composable
    get() = MaterialTheme.colorScheme.primaryContainer
