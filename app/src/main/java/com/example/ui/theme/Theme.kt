package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CoimaxLightColorScheme =
  lightColorScheme(
    primary = SkyPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = IceBlue,
    onPrimaryContainer = NavyMid,
    secondary = Sapphire,
    onSecondary = SurfaceWhite,
    secondaryContainer = IceTint,
    onSecondaryContainer = OceanBlue,
    tertiary = GoldAccent,
    onTertiary = SurfaceWhite,
    tertiaryContainer = GoldSoftBg,
    onTertiaryContainer = GoldTextDark,
    background = IceTint,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = InputBg,
    onSurfaceVariant = TextMuted,
    outline = BorderSoft,
    outlineVariant = DividerLight,
    error = DangerRed,
    onError = SurfaceWhite,
    errorContainer = DangerSoft,
    onErrorContainer = DangerRed,
  )

val CoimaxShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun CoimaxTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CoimaxLightColorScheme,
    typography = CoimaxTypography,
    shapes = CoimaxShapes,
    content = content,
  )
}
