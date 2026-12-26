package com.cardmoa.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryBlue = Color(0xFF1B64DA)
val PrimaryBlueSoft = Color(0xFFEAF2FF)
val SurfaceBg = Color(0xFFF4F6F9)
val CardWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF191F28)
val TextSecondary = Color(0xFF6B7684)
val DividerSubtle = Color(0xFFECEFF3)
val UrgentRed = Color(0xFFE53935)
val UrgentRedSoft = Color(0xFFFFEBEE)
val AppliedGreen = Color(0xFF0B8A4B)
val AppliedGreenSoft = Color(0xFFE6F5EC)

private val CardMoaLightScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlueSoft,
    onPrimaryContainer = PrimaryBlue,
    background = SurfaceBg,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F3F6),
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFFE0E5EB),
)

@Composable
fun CardMoaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CardMoaLightScheme,
        content = content,
    )
}
