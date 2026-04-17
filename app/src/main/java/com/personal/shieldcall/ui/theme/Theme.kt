package com.personal.shieldcall.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF007E6C),
    onPrimary = Color.White,
    secondary = Color(0xFF526343),
    tertiary = Color(0xFF9C423C),
    background = Color(0xFFF8FAF8),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE3E8E2),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF58D8BC),
    onPrimary = Color(0xFF00382F),
    secondary = Color(0xFFBCD0A8),
    tertiary = Color(0xFFFFB4AA),
    background = Color(0xFF101411),
    surface = Color(0xFF171D19),
    surfaceVariant = Color(0xFF3F4944),
    error = Color(0xFFFFB4AB)
)

private val ShieldShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun ShieldCallTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = ShieldShapes,
        content = content
    )
}
