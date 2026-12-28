package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CoimaxGlassColors(
  val isDark: Boolean,
  val bgTop: Color,
  val bgMid: Color,
  val bgBottom: Color,
  val glassTop: Color,
  val glassBottom: Color,
  val glassBorderTop: Color,
  val glassBorderBottom: Color,
  val glassSheen: Color,
  val navTop: Color,
  val navBottom: Color,
  val inputBg: Color,
  val titleText: Color,
  val accentText: Color,
  val mutedText: Color,
  val chipBg: Color,
  val subtleBg: Color,
  val divider: Color,
  val border: Color,
  val orbAlphaScale: Float,
)

private val LightGlassColors =
  CoimaxGlassColors(
    isDark = false,
    bgTop = MistBgTop,
    bgMid = MistBgBottom,
    bgBottom = IceBlue.copy(alpha = 0.72f),
    glassTop = LiquidGlassTop,
    glassBottom = LiquidGlassBottom,
    glassBorderTop = LiquidGlassBorderTop,
    glassBorderBottom = LiquidGlassBorderBottom,
    glassSheen = LiquidGlassSheen,
    navTop = LiquidNavTop,
    navBottom = LiquidNavBottom,
    inputBg = InputBg,
    titleText = NavyMid,
    accentText = OceanBlue,
    mutedText = TextMuted,
    chipBg = IceBlue,
    subtleBg = IceTint,
    divider = DividerLight,
    border = BorderSoft,
    orbAlphaScale = 0.72f,
  )

private val DarkGlassColors =
  CoimaxGlassColors(
    isDark = true,
    bgTop = DarkBgTop,
    bgMid = DarkBgMid,
    bgBottom = DarkBgBottom,
    glassTop = DarkGlassTop,
    glassBottom = DarkGlassBottom,
    glassBorderTop = DarkGlassBorderTop,
    glassBorderBottom = DarkGlassBorderBottom,
    glassSheen = DarkGlassSheen,
    navTop = DarkNavTop,
    navBottom = DarkNavBottom,
    inputBg = DarkInputBg,
    titleText = DarkTextPrimary,
    accentText = SkyBright,
    mutedText = DarkTextMuted,
    chipBg = DarkSurface,
    subtleBg = DarkInputBg,
    divider = DarkDivider,
    border = DarkBorder,
    orbAlphaScale = 0.34f,
  )

val LocalCoimaxGlass = staticCompositionLocalOf { LightGlassColors }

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

private val CoimaxDarkColorScheme =
  darkColorScheme(
    primary = SkyBright,
    onPrimary = NavyDeep,
    primaryContainer = DarkSurface,
    onPrimaryContainer = CyanGlow,
    secondary = CyanGlow,
    onSecondary = NavyDeep,
    secondaryContainer = DarkInputBg,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = GoldLight,
    onTertiary = NavyDeep,
    tertiaryContainer = GoldSoftDark,
    onTertiaryContainer = GoldLight,
    background = DarkBgTop,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInputBg,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = DarkDivider,
    error = DangerBright,
    onError = SurfaceWhite,
    errorContainer = DangerSoftDark,
    onErrorContainer = DangerBright,
  )

val CoimaxShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun CoimaxTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val glass = if (darkTheme) DarkGlassColors else LightGlassColors
  CompositionLocalProvider(LocalCoimaxGlass provides glass) {
    MaterialTheme(
      colorScheme = if (darkTheme) CoimaxDarkColorScheme else CoimaxLightColorScheme,
      typography = CoimaxTypography,
      shapes = CoimaxShapes,
      content = content,
    )
  }
}
