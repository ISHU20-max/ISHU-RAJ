package com.example.ui.theme

import androidx.compose.runtime.Immutable

@Immutable
data class UiSurfaceStyleMeta(
  val key: String,
  val name: String,
  val badge: String,
  val subtitle: String,
)

@Immutable
data class ButtonStyleMeta(
  val key: String,
  val name: String,
  val subtitle: String,
)

object UiStyleCatalog {
  const val SURFACE_LIQUID_GLASS = "liquid_glass"
  const val SURFACE_GLASSMORPHISM = "glassmorphism"
  const val SURFACE_CLAYMORPHISM = "claymorphism"
  const val SURFACE_NEOMORPHISM = "neomorphism"
  const val SURFACE_MINIMALISM = "minimalism"

  const val BUTTON_LIQUID_GLASS = "liquid_glass"
  const val BUTTON_CLAY_3D = "clay_3d"
  const val BUTTON_NEON_RIM = "neon_rim"
  const val BUTTON_NEUMORPH = "neumorph"
  const val BUTTON_MINIMAL_FLAT = "minimal_flat"

  val surfaceStyles: List<UiSurfaceStyleMeta> = listOf(
    UiSurfaceStyleMeta(
      key = SURFACE_LIQUID_GLASS,
      name = "Liquid Glass",
      badge = "HERO",
      subtitle = "Refractive frosted glass, glowing specular rim & soft liquid sheen",
    ),
    UiSurfaceStyleMeta(
      key = SURFACE_GLASSMORPHISM,
      name = "Glassmorphism",
      badge = "BLUR",
      subtitle = "Smoked frosted dashboard glass with crisp hairline rim highlights",
    ),
    UiSurfaceStyleMeta(
      key = SURFACE_CLAYMORPHISM,
      name = "Claymorphism",
      badge = "3D",
      subtitle = "Plump puffy soft-matte 3D cards with glossy pillow depth & shadows",
    ),
    UiSurfaceStyleMeta(
      key = SURFACE_NEOMORPHISM,
      name = "Neomorphism",
      badge = "SOFT",
      subtitle = "Embossed monochromatic tactile cards with dual light/dark shadows",
    ),
    UiSurfaceStyleMeta(
      key = SURFACE_MINIMALISM,
      name = "Minimalism",
      badge = "CLEAN",
      subtitle = "Ultra-clean flat editorial cards with crisp contrast & sharp lines",
    ),
  )

  val buttonStyles: List<ButtonStyleMeta> = listOf(
    ButtonStyleMeta(BUTTON_LIQUID_GLASS, "Liquid Glass", "Specular gloss sheen & luminous rim"),
    ButtonStyleMeta(BUTTON_CLAY_3D, "Clay 3D", "Plump glossy pill with deep soft shadow"),
    ButtonStyleMeta(BUTTON_NEON_RIM, "Neon Rim", "Smoked glass core with glowing accent border"),
    ButtonStyleMeta(BUTTON_NEUMORPH, "Neumorph", "Raised soft embossed bevel surface"),
    ButtonStyleMeta(BUTTON_MINIMAL_FLAT, "Minimal Flat", "Sharp modern flat aesthetic fill"),
  )

  fun normalizeSurface(raw: String?): String {
    val clean = raw?.trim()?.lowercase().orEmpty()
    return if (surfaceStyles.any { it.key == clean }) clean else SURFACE_LIQUID_GLASS
  }

  fun normalizeButton(raw: String?): String {
    val clean = raw?.trim()?.lowercase().orEmpty()
    return if (buttonStyles.any { it.key == clean }) clean else BUTTON_LIQUID_GLASS
  }

  fun surfaceMeta(key: String?): UiSurfaceStyleMeta =
    surfaceStyles.firstOrNull { it.key == normalizeSurface(key) } ?: surfaceStyles.first()

  fun buttonMeta(key: String?): ButtonStyleMeta =
    buttonStyles.firstOrNull { it.key == normalizeButton(key) } ?: buttonStyles.first()
}
