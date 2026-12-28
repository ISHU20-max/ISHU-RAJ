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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

@Immutable
data class CoimaxGlassColors(
  val isDark: Boolean,
  val themeKey: String = "blue",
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
  val headerStart: Color,
  val headerMid: Color,
  val headerEnd: Color,
  val accentDeep: Color,
  val accentPrimary: Color,
  val accentBright: Color,
  val accentGlow: Color,
  val buyBtnStart: Color,
  val buyBtnEnd: Color,
  val buyBtnText: Color,
  val buyBtnBorder: Color,
  val priceBadgeStart: Color,
  val priceBadgeEnd: Color,
  val priceBadgeText: Color,
  val priceBadgeBorder: Color,
  val uiSurfaceStyle: String = UiStyleCatalog.SURFACE_LIQUID_GLASS,
  val navBarStyle: Int = 1,
  val buttonStyle: String = UiStyleCatalog.BUTTON_LIQUID_GLASS,
)

private fun resolveSwatchColors(palette: CoimaxPalette): Array<Color> {
  val start = when (palette.key) {
    "white" -> Color(0xFFFFFFFF)
    "black" -> Color(0xFF1F2937)
    else -> palette.s4
  }
  val end = when (palette.key) {
    "white" -> Color(0xFFE2E8F0)
    "black" -> Color(0xFF05070B)
    else -> palette.s3
  }
  val text = if (palette.lightButtonText) SurfaceWhite else Color(0xFF0B192C)
  val border = when (palette.key) {
    "white" -> Color(0xFFCBD5E1)
    "black" -> Color(0x669CA3AF)
    else -> SurfaceWhite.copy(alpha = 0.55f)
  }
  return arrayOf(start, end, text, border)
}

private fun buildGlassColors(
  darkTheme: Boolean,
  palette: CoimaxPalette,
  buyPalette: CoimaxPalette,
  priceBadgePalette: CoimaxPalette,
  uiSurfaceStyle: String = UiStyleCatalog.SURFACE_LIQUID_GLASS,
  navBarStyle: Int = 1,
  buttonStyle: String = UiStyleCatalog.BUTTON_LIQUID_GLASS,
): CoimaxGlassColors {
  val normSurface = UiStyleCatalog.normalizeSurface(uiSurfaceStyle)
  val normNav = navBarStyle.coerceIn(1, 20)
  val normBtn = UiStyleCatalog.normalizeButton(buttonStyle)
  val isWhiteTheme = palette.key == "white"
  val isDefaultBlue = palette.key == "blue"

  val (buyStart, buyEnd, buyText, buyBorder) = resolveSwatchColors(buyPalette)
  val (badgeStart, badgeEnd, badgeText, badgeBorder) = resolveSwatchColors(priceBadgePalette)

  if (darkTheme) {
    if (isDefaultBlue) {
      return CoimaxGlassColors(
        isDark = true,
        themeKey = palette.key,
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
        headerStart = Color(0xFF05070B),
        headerMid = Color(0xFF1F2937),
        headerEnd = Color(0xFF374151),
        accentDeep = palette.s2,
        accentPrimary = SkyPrimary,
        accentBright = SkyBright,
        accentGlow = CyanGlow,
        buyBtnStart = buyStart,
        buyBtnEnd = buyEnd,
        buyBtnText = buyText,
        buyBtnBorder = buyBorder,
        priceBadgeStart = badgeStart,
        priceBadgeEnd = badgeEnd,
        priceBadgeText = badgeText,
        priceBadgeBorder = badgeBorder,
        uiSurfaceStyle = normSurface,
        navBarStyle = normNav,
        buttonStyle = normBtn,
      )
    }
    val dTop = lerp(Color(0xFF06080D), palette.s1, 0.72f)
    val dMid = lerp(Color(0xFF0D1117), palette.s2, 0.58f)
    val dBot = lerp(Color(0xFF151B24), palette.s3, 0.42f)
    val accentFg = if (isWhiteTheme) Color(0xFFF8FAFC) else palette.s5
    return CoimaxGlassColors(
      isDark = true,
      themeKey = palette.key,
      bgTop = dTop,
      bgMid = dMid,
      bgBottom = dBot,
      glassTop = lerp(Color(0xFF1D2430), palette.s2, 0.35f).copy(alpha = 0.84f),
      glassBottom = lerp(Color(0xFF0C1017), palette.s1, 0.45f).copy(alpha = 0.78f),
      glassBorderTop = accentFg.copy(alpha = 0.38f),
      glassBorderBottom = palette.s4.copy(alpha = 0.24f),
      glassSheen = Color(0x1CFFFFFF),
      navTop = lerp(Color(0xFF1A222D), palette.s2, 0.45f).copy(alpha = 0.90f),
      navBottom = lerp(Color(0xFF090C12), palette.s1, 0.55f).copy(alpha = 0.88f),
      inputBg = lerp(Color(0xFF11161F), palette.s1, 0.35f).copy(alpha = 0.82f),
      titleText = DarkTextPrimary,
      accentText = accentFg,
      mutedText = lerp(Color(0xFF9CA3AF), palette.s6, 0.20f),
      chipBg = lerp(Color(0xFF1F2937), palette.s2, 0.48f),
      subtleBg = lerp(Color(0xFF141A24), palette.s1, 0.42f),
      divider = lerp(Color(0xFF334155), palette.s2, 0.35f),
      border = lerp(Color(0xFF475569), palette.s3, 0.35f),
      orbAlphaScale = 0.42f,
      headerStart = if (isWhiteTheme) Color(0xFF1E293B) else palette.s1,
      headerMid = if (isWhiteTheme) Color(0xFF334155) else palette.s2,
      headerEnd = if (isWhiteTheme) Color(0xFF475569) else palette.s3,
      accentDeep = if (isWhiteTheme) Color(0xFF334155) else palette.s2,
      accentPrimary = if (isWhiteTheme) Color(0xFF94A3B8) else palette.s3,
      accentBright = if (isWhiteTheme) Color(0xFFE2E8F0) else palette.s4,
      accentGlow = if (isWhiteTheme) Color(0xFFFFFFFF) else palette.s5,
      buyBtnStart = buyStart,
      buyBtnEnd = buyEnd,
      buyBtnText = buyText,
      buyBtnBorder = buyBorder,
      priceBadgeStart = badgeStart,
      priceBadgeEnd = badgeEnd,
      priceBadgeText = badgeText,
      priceBadgeBorder = badgeBorder,
      uiSurfaceStyle = normSurface,
      navBarStyle = normNav,
      buttonStyle = normBtn,
    )
  }

  // Light Mode
  if (isDefaultBlue) {
    return CoimaxGlassColors(
      isDark = false,
      themeKey = palette.key,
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
      headerStart = NavyDeep,
      headerMid = Sapphire,
      headerEnd = SkyBright,
      accentDeep = NavyDeep,
      accentPrimary = SkyPrimary,
      accentBright = SkyBright,
      accentGlow = CyanGlow,
      buyBtnStart = buyStart,
      buyBtnEnd = buyEnd,
      buyBtnText = buyText,
      buyBtnBorder = buyBorder,
      priceBadgeStart = badgeStart,
      priceBadgeEnd = badgeEnd,
      priceBadgeText = badgeText,
      priceBadgeBorder = badgeBorder,
      uiSurfaceStyle = normSurface,
      navBarStyle = normNav,
      buttonStyle = normBtn,
    )
  }

  val headerTextDarkAccent = if (isWhiteTheme) Color(0xFF334155) else palette.s3
  val lTop = if (isWhiteTheme) Color(0xFFF8FAFC) else lerp(SurfaceWhite, palette.s6, 0.85f)
  val lMid = if (isWhiteTheme) Color(0xFFFFFFFF) else lerp(SurfaceWhite, palette.s6, 0.45f)
  val lBot = if (isWhiteTheme) Color(0xFFF1F5F9) else lerp(palette.s6, palette.s5, 0.25f)

  return CoimaxGlassColors(
    isDark = false,
    themeKey = palette.key,
    bgTop = lTop,
    bgMid = lMid,
    bgBottom = lBot,
    glassTop = Color(0xEBFFFFFF),
    glassBottom = lTop.copy(alpha = 0.78f),
    glassBorderTop = Color(0xF5FFFFFF),
    glassBorderBottom = palette.s4.copy(alpha = 0.35f),
    glassSheen = Color(0x52FFFFFF),
    navTop = Color(0xE0FFFFFF),
    navBottom = lTop.copy(alpha = 0.80f),
    inputBg = lerp(SurfaceWhite, palette.s6, 0.55f).copy(alpha = 0.88f),
    titleText = if (isWhiteTheme) Color(0xFF0F172A) else lerp(palette.s1, Color(0xFF0F172A), 0.35f),
    accentText = headerTextDarkAccent,
    mutedText = Color(0xFF526071),
    chipBg = if (isWhiteTheme) Color(0xFFE2E8F0) else lerp(palette.s6, palette.s5, 0.22f),
    subtleBg = if (isWhiteTheme) Color(0xFFF1F5F9) else lerp(SurfaceWhite, palette.s6, 0.72f),
    divider = lerp(Color(0xFFE2E8F0), palette.s5, 0.22f),
    border = if (isWhiteTheme) Color(0xFFCBD5E1) else palette.s5.copy(alpha = 0.55f),
    orbAlphaScale = if (isWhiteTheme) 0.25f else 0.65f,
    headerStart = if (isWhiteTheme) Color(0xFF1E293B) else palette.s1,
    headerMid = if (isWhiteTheme) Color(0xFF334155) else palette.s3,
    headerEnd = if (isWhiteTheme) Color(0xFF64748B) else palette.s4,
    accentDeep = if (isWhiteTheme) Color(0xFF1E293B) else palette.s2,
    accentPrimary = headerTextDarkAccent,
    accentBright = if (isWhiteTheme) Color(0xFF475569) else palette.s4,
    accentGlow = if (isWhiteTheme) Color(0xFFE2E8F0) else palette.s5,
    buyBtnStart = buyStart,
    buyBtnEnd = buyEnd,
    buyBtnText = buyText,
    buyBtnBorder = buyBorder,
    priceBadgeStart = badgeStart,
    priceBadgeEnd = badgeEnd,
    priceBadgeText = badgeText,
    priceBadgeBorder = badgeBorder,
    uiSurfaceStyle = normSurface,
    navBarStyle = normNav,
    buttonStyle = normBtn,
  )
}

private val DefaultLightGlass = buildGlassColors(
  false,
  CoimaxPalettes.byKey("blue"),
  CoimaxPalettes.buyButtonByKey("green"),
  CoimaxPalettes.buyButtonByKey("orange"),
)

val LocalCoimaxGlass = staticCompositionLocalOf { DefaultLightGlass }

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
  themeKey: String = "blue",
  buyButtonColorKey: String = "green",
  priceBadgeColorKey: String = "orange",
  uiSurfaceStyle: String = UiStyleCatalog.SURFACE_LIQUID_GLASS,
  navBarStyle: Int = 1,
  buttonStyle: String = UiStyleCatalog.BUTTON_LIQUID_GLASS,
  content: @Composable () -> Unit,
) {
  val palette = CoimaxPalettes.byKey(themeKey)
  val buyPalette = CoimaxPalettes.buyButtonByKey(buyButtonColorKey)
  val priceBadgePalette = CoimaxPalettes.buyButtonByKey(priceBadgeColorKey)
  val glass = buildGlassColors(
    darkTheme = darkTheme,
    palette = palette,
    buyPalette = buyPalette,
    priceBadgePalette = priceBadgePalette,
    uiSurfaceStyle = uiSurfaceStyle,
    navBarStyle = navBarStyle,
    buttonStyle = buttonStyle,
  )

  val colorScheme =
    if (darkTheme) {
      darkColorScheme(
        primary = glass.accentBright,
        onPrimary = if (palette.lightButtonText) SurfaceWhite else Color(0xFF07111F),
        primaryContainer = glass.chipBg,
        onPrimaryContainer = glass.accentText,
        secondary = glass.accentGlow,
        onSecondary = Color(0xFF07111F),
        secondaryContainer = glass.inputBg,
        onSecondaryContainer = DarkTextPrimary,
        tertiary = GoldLight,
        onTertiary = NavyDeep,
        tertiaryContainer = GoldSoftDark,
        onTertiaryContainer = GoldLight,
        background = glass.bgTop,
        onBackground = DarkTextPrimary,
        surface = glass.chipBg,
        onSurface = DarkTextPrimary,
        surfaceVariant = glass.inputBg,
        onSurfaceVariant = glass.mutedText,
        outline = glass.border,
        outlineVariant = glass.divider,
        error = DangerBright,
        onError = SurfaceWhite,
        errorContainer = DangerSoftDark,
        onErrorContainer = DangerBright,
      )
    } else {
      lightColorScheme(
        primary = glass.accentPrimary,
        onPrimary = SurfaceWhite,
        primaryContainer = glass.chipBg,
        onPrimaryContainer = glass.titleText,
        secondary = glass.accentDeep,
        onSecondary = SurfaceWhite,
        secondaryContainer = glass.subtleBg,
        onSecondaryContainer = glass.accentText,
        tertiary = GoldAccent,
        onTertiary = SurfaceWhite,
        tertiaryContainer = GoldSoftBg,
        onTertiaryContainer = GoldTextDark,
        background = glass.bgTop,
        onBackground = glass.titleText,
        surface = SurfaceWhite,
        onSurface = glass.titleText,
        surfaceVariant = glass.inputBg,
        onSurfaceVariant = glass.mutedText,
        outline = glass.border,
        outlineVariant = glass.divider,
        error = DangerRed,
        onError = SurfaceWhite,
        errorContainer = DangerSoft,
        onErrorContainer = DangerRed,
      )
    }

  CompositionLocalProvider(LocalCoimaxGlass provides glass) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CoimaxTypography,
      shapes = CoimaxShapes,
      content = content,
    )
  }
}
