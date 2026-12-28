package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SurfaceWhite

@Immutable
data class NavBarStyleMeta(
  val id: Int,
  val name: String,
  val tag: String,
  val subtitle: String,
)

object CoimaxNavStyleCatalog {
  val styles: List<NavBarStyleMeta> = listOf(
    NavBarStyleMeta(1, "Liquid Glass", "HERO", "Floating refractive frosted dock & center orb"),
    NavBarStyleMeta(2, "Glassmorphism", "GLASS", "Smoked frosted pill with crisp rim glow"),
    NavBarStyleMeta(3, "Frosted Aurora", "GLOW", "Luminous capsule pill around active tab"),
    NavBarStyleMeta(4, "Accent Rim Glow", "BEAM", "Top neon rim beam shining on active tab"),
    NavBarStyleMeta(5, "Spring Lift", "SPRING", "Active icon lifts into floating glowing ring"),
    NavBarStyleMeta(6, "Prism Border", "PRISM", "Animated shimmering rainbow glass border"),
    NavBarStyleMeta(7, "Cursor Lens", "LENS", "Smooth gliding frosted glass lens pill"),
    NavBarStyleMeta(8, "Split Dock Pill", "SPLIT", "Main pill dock + detached glowing orb"),
    NavBarStyleMeta(9, "Dark Neon Lens", "NEON", "Obsidian smoked glass with neon halo lens"),
    NavBarStyleMeta(10, "Bounce Ring", "PULSE", "Animated concentric ring pulse on active"),
    NavBarStyleMeta(11, "Neon Wave", "WAVE", "Glowing curved indicator beam beneath tab"),
    NavBarStyleMeta(12, "Spotlight", "LIGHT", "Overhead spotlight cone onto active icon"),
    NavBarStyleMeta(13, "Floating Detached", "FLOAT", "Elevated white/dark pill with center CTA"),
    NavBarStyleMeta(14, "Center FAB", "FAB", "Sculpted bar with bold center Scratch FAB"),
    NavBarStyleMeta(15, "Minimal Clean", "CLEAN", "Crisp flat bar with tiny active dot"),
    NavBarStyleMeta(16, "Neumorphism", "SOFT", "Soft monochromatic embossed tactile dock"),
    NavBarStyleMeta(17, "Pill Highlight", "PILL", "Tinted vertical pill hugging icon & label"),
    NavBarStyleMeta(18, "Gradient Bold", "BOLD", "Vibrant full-gradient capsule nav dock"),
    NavBarStyleMeta(19, "Outline Icons", "LINE", "Minimal outlined icons + sleek underline"),
    NavBarStyleMeta(20, "iOS Dock Style", "IOS", "Translucent Apple-style rounded glass dock"),
  )

  fun meta(id: Int): NavBarStyleMeta = styles.firstOrNull { it.id == id.coerceIn(1, 20) } ?: styles.first()
}

@Composable
fun StyledCoimaxBottomNav(
  styleKey: Int,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
  isPreview: Boolean = false,
) {
  val styleId = styleKey.coerceIn(1, 20)
  val wrapperMod =
    if (isPreview) modifier.fillMaxWidth()
    else modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(
        start = if (styleId == 15) 0.dp else 12.dp,
        end = if (styleId == 15) 0.dp else 12.dp,
        bottom = if (styleId == 15) 0.dp else 8.dp,
        top = if (styleId in setOf(1, 5, 13, 14, 18)) 20.dp else 6.dp,
      )

  Box(modifier = wrapperMod, contentAlignment = Alignment.BottomCenter) {
    when (styleId) {
      1 -> FloatingOrbNavDock(currentRoute, onNavigate, isPreview, variant = "liquid_glass")
      8 -> SplitDockPillNav(currentRoute, onNavigate, isPreview)
      13 -> FloatingOrbNavDock(currentRoute, onNavigate, isPreview, variant = "floating")
      14 -> FloatingOrbNavDock(currentRoute, onNavigate, isPreview, variant = "center_fab")
      18 -> FloatingOrbNavDock(currentRoute, onNavigate, isPreview, variant = "gradient_bold")
      else -> UnifiedAnimatedNavDock(styleId, currentRoute, onNavigate, isPreview)
    }
  }
}

@Composable
private fun FloatingOrbNavDock(
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  isPreview: Boolean,
  variant: String,
) {
  val glass = LocalCoimaxGlass.current
  val scratchSelected = currentRoute == CoimaxTab.SCRATCH.route
  val isGradientBold = variant == "gradient_bold"
  val isFloatingWhite = variant == "floating"
  val isCenterFab = variant == "center_fab"
  val dockShape = RoundedCornerShape(if (isCenterFab) 22.dp else 28.dp)

  val dockBgBrush = when {
    isGradientBold -> Brush.horizontalGradient(listOf(glass.accentDeep, glass.accentPrimary, glass.accentBright))
    isFloatingWhite && !glass.isDark -> Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.96f), SurfaceWhite.copy(alpha = 0.92f)))
    else -> Brush.verticalGradient(listOf(glass.navTop, glass.navBottom))
  }
  val dockBorderBrush = when {
    isGradientBold -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f)))
    else -> Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
  }

  Box(modifier = Modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(
          elevation = if (isPreview) 6.dp else 18.dp,
          shape = dockShape,
          ambientColor = if (isGradientBold) glass.accentPrimary.copy(alpha = 0.42f) else glass.accentPrimary.copy(alpha = 0.22f),
          spotColor = glass.accentDeep.copy(alpha = if (glass.isDark) 0.55f else 0.22f),
        )
        .clip(dockShape)
        .background(dockBgBrush)
        .border(1.25.dp, dockBorderBrush, dockShape),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CoimaxTab.entries.forEach { tab ->
          val selected = currentRoute == tab.route
          if (tab == CoimaxTab.SCRATCH) {
            Column(
              modifier = Modifier.weight(1f).padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Bottom,
            ) {
              Spacer(Modifier.height(if (isPreview) 22.dp else 28.dp))
              Text(
                text = stringResource(tab.labelRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = if (isPreview) 9.sp else 10.5.sp,
                  fontWeight = if (scratchSelected) FontWeight.ExtraBold else FontWeight.Medium,
                ),
                color = if (isGradientBold) SurfaceWhite.copy(alpha = if (scratchSelected) 1f else 0.82f)
                else if (scratchSelected) glass.accentText else glass.mutedText,
              )
            }
          } else {
            val tabInteraction = remember { MutableInteractionSource() }
            val iconScale by animateFloatAsState(
              targetValue = if (selected) 1.14f else 1f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
              label = "orb_scale_${tab.route}",
            )
            val iconLift by animateDpAsState(
              targetValue = if (selected) (-2).dp else 0.dp,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
              label = "orb_lift_${tab.route}",
            )
            val pillW by animateDpAsState(
              targetValue = if (selected) 46.dp else 32.dp,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
              label = "orb_pill_${tab.route}",
            )
            val fgColor = when {
              isGradientBold -> if (selected) SurfaceWhite else SurfaceWhite.copy(alpha = 0.72f)
              selected -> if (isFloatingWhite || isCenterFab) glass.accentPrimary else SurfaceWhite
              else -> glass.mutedText
            }
            Column(
              modifier = Modifier
                .then(if (!isPreview) Modifier.testTag("nav_${tab.route}") else Modifier)
                .weight(1f)
                .bounceScale(tabInteraction, pressedScale = 0.88f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .clickable(
                  role = Role.Tab,
                  interactionSource = tabInteraction,
                  indication = ripple(bounded = true, color = glass.accentBright),
                ) { onNavigate(tab.route) }
                .padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box(
                modifier = Modifier
                  .width(if (isPreview) pillW * 0.8f else pillW)
                  .height(if (isPreview) 24.dp else 30.dp)
                  .offset(y = iconLift)
                  .clip(RoundedCornerShape(12.dp))
                  .then(
                    when {
                      selected && isGradientBold -> Modifier.background(Color.White.copy(alpha = 0.24f))
                      selected && !isFloatingWhite && !isCenterFab -> Modifier
                        .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = glass.accentPrimary.copy(alpha = 0.45f))
                        .background(Brush.linearGradient(listOf(glass.accentBright, glass.accentPrimary)))
                      selected -> Modifier.background(glass.chipBg.copy(alpha = 0.75f))
                      else -> Modifier
                    }
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                  contentDescription = stringResource(tab.labelRes),
                  tint = fgColor,
                  modifier = Modifier.size(((if (isPreview) 16f else 20f) * iconScale).dp),
                )
              }
              Text(
                text = stringResource(tab.labelRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = if (isPreview) 9.sp else 10.5.sp,
                  fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                ),
                color = if (isGradientBold) SurfaceWhite.copy(alpha = if (selected) 1f else 0.78f)
                else if (selected) glass.accentText else glass.mutedText,
              )
            }
          }
        }
      }
    }

    val scratchInteraction = remember { MutableInteractionSource() }
    val scratchScale by animateFloatAsState(
      targetValue = if (scratchSelected) 1.08f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "scratch_orb_scale",
    )
    val orbBaseSize = if (isPreview) 42.dp else if (isCenterFab) 60.dp else 56.dp
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .offset(y = if (isPreview) (-12).dp else (-18).dp)
        .bounceScale(scratchInteraction, pressedScale = 0.86f)
        .then(if (!isPreview) Modifier.testTag("nav_${CoimaxTab.SCRATCH.route}") else Modifier)
        .size(orbBaseSize)
        .scale(scratchScale)
        .shadow(
          elevation = if (isPreview) 6.dp else 14.dp,
          shape = CircleShape,
          ambientColor = if (scratchSelected) GoldDeep.copy(alpha = 0.5f) else glass.accentPrimary.copy(alpha = 0.45f),
          spotColor = if (scratchSelected) GoldAccent.copy(alpha = 0.6f) else glass.accentDeep.copy(alpha = 0.48f),
        )
        .clip(CircleShape)
        .background(
          when {
            scratchSelected -> Brush.verticalGradient(listOf(GoldAccent, GoldDeep))
            isGradientBold -> Brush.verticalGradient(listOf(SurfaceWhite, lerp(SurfaceWhite, glass.accentGlow, 0.25f)))
            else -> Brush.verticalGradient(listOf(glass.accentBright, glass.accentPrimary, glass.accentDeep))
          }
        )
        .border(if (isPreview) 2.dp else 3.dp, if (isGradientBold && !scratchSelected) glass.accentBright else SurfaceWhite, CircleShape)
        .clickable(
          role = Role.Tab,
          interactionSource = scratchInteraction,
          indication = null,
        ) { onNavigate(CoimaxTab.SCRATCH.route) },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = CoimaxTab.SCRATCH.iconSelected,
        contentDescription = stringResource(CoimaxTab.SCRATCH.labelRes),
        tint = if (isGradientBold && !scratchSelected) glass.accentPrimary else SurfaceWhite,
        modifier = Modifier.size(if (isPreview) 20.dp else 25.dp),
      )
    }
  }
}

@Composable
private fun SplitDockPillNav(
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  isPreview: Boolean,
) {
  val glass = LocalCoimaxGlass.current
  val mainTabs = remember { listOf(CoimaxTab.HOME, CoimaxTab.PLANS, CoimaxTab.TEAM, CoimaxTab.PROFILE) }
  val scratchSelected = currentRoute == CoimaxTab.SCRATCH.route

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Left frosted pill housing 4 main tabs
    Row(
      modifier = Modifier
        .weight(1f)
        .shadow(
          elevation = if (isPreview) 4.dp else 14.dp,
          shape = CircleShape,
          spotColor = glass.accentDeep.copy(alpha = 0.35f),
        )
        .clip(CircleShape)
        .background(Brush.verticalGradient(listOf(glass.navTop, glass.navBottom)))
        .border(1.2.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), CircleShape)
        .padding(horizontal = 6.dp, vertical = if (isPreview) 4.dp else 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      mainTabs.forEach { tab ->
        val selected = currentRoute == tab.route
        val inter = remember { MutableInteractionSource() }
        Column(
          modifier = Modifier
            .then(if (!isPreview) Modifier.testTag("nav_${tab.route}") else Modifier)
            .weight(1f)
            .bounceScale(inter, pressedScale = 0.88f)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .then(
              if (selected) Modifier
                .background(Brush.linearGradient(listOf(glass.accentBright.copy(alpha = 0.28f), glass.accentPrimary.copy(alpha = 0.18f))))
                .border(1.dp, glass.accentBright.copy(alpha = 0.72f), CircleShape)
              else Modifier
            )
            .clickable(role = Role.Tab, interactionSource = inter, indication = ripple(color = glass.accentBright)) {
              onNavigate(tab.route)
            }
            .padding(vertical = if (isPreview) 4.dp else 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
          Icon(
            imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
            contentDescription = stringResource(tab.labelRes),
            tint = if (selected) glass.accentText else glass.mutedText,
            modifier = Modifier.size(if (isPreview) 16.dp else 20.dp),
          )
          Text(
            text = stringResource(tab.labelRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = if (isPreview) 8.5.sp else 10.sp,
              fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            ),
            color = if (selected) glass.accentText else glass.mutedText,
          )
        }
      }
    }

    // Detached right glowing Scratch orb
    val orbInter = remember { MutableInteractionSource() }
    val orbSize = if (isPreview) 44.dp else 58.dp
    Box(
      modifier = Modifier
        .then(if (!isPreview) Modifier.testTag("nav_${CoimaxTab.SCRATCH.route}") else Modifier)
        .bounceScale(orbInter, pressedScale = 0.86f)
        .size(orbSize)
        .shadow(if (isPreview) 5.dp else 14.dp, CircleShape, spotColor = if (scratchSelected) GoldAccent else glass.accentPrimary)
        .clip(CircleShape)
        .background(
          if (scratchSelected) Brush.verticalGradient(listOf(GoldAccent, GoldDeep))
          else Brush.verticalGradient(listOf(glass.navTop, glass.accentPrimary.copy(alpha = 0.35f)))
        )
        .border(1.4.dp, if (scratchSelected) SurfaceWhite else glass.accentBright.copy(alpha = 0.85f), CircleShape)
        .clickable(role = Role.Tab, interactionSource = orbInter, indication = ripple(color = SurfaceWhite)) {
          onNavigate(CoimaxTab.SCRATCH.route)
        },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = CoimaxTab.SCRATCH.iconSelected,
        contentDescription = stringResource(CoimaxTab.SCRATCH.labelRes),
        tint = if (scratchSelected) SurfaceWhite else glass.accentText,
        modifier = Modifier.size(if (isPreview) 18.dp else 24.dp),
      )
    }
  }
}

@Composable
private fun UnifiedAnimatedNavDock(
  styleId: Int,
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  isPreview: Boolean,
) {
  val glass = LocalCoimaxGlass.current
  val tabs = CoimaxTab.entries
  val activeIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

  val isDarkGlass = styleId in setOf(3, 4, 5, 6, 7, 9, 10, 11, 12)
  val isNeumorph = styleId == 16
  val isMinimalFlat = styleId == 15
  val isPrism = styleId == 6
  val isNeonWave = styleId == 11
  val isRimGlow = styleId == 4
  val isCursorLens = styleId == 7
  val isAurora = styleId == 3
  val isDarkNeonLens = styleId == 9
  val isBounceRing = styleId == 10
  val isSpotlight = styleId == 12
  val isSpringLift = styleId == 5
  val isPillHighlight = styleId == 17
  val isOutline = styleId == 19
  val isIosDock = styleId == 20

  val infinite = rememberInfiniteTransition(label = "nav_fx")
  val prismAngle by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
    label = "prism_angle",
  )
  val pulseScale by infinite.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.45f,
    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Restart),
    label = "bounce_pulse",
  )
  val pulseAlpha by infinite.animateFloat(
    initialValue = 0.55f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Restart),
    label = "bounce_alpha",
  )

  val shape = when {
    isMinimalFlat -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    isIosDock -> RoundedCornerShape(30.dp)
    isNeumorph -> RoundedCornerShape(26.dp)
    else -> RoundedCornerShape(32.dp)
  }

  val bgBrush = when {
    isDarkNeonLens -> Brush.verticalGradient(listOf(Color(0xF00B131C), Color(0xF2060B11)))
    isDarkGlass -> Brush.verticalGradient(
      listOf(
        lerp(Color(0xFF141824), glass.accentDeep, 0.25f).copy(alpha = 0.94f),
        lerp(Color(0xFF0A0D14), glass.accentDeep, 0.18f).copy(alpha = 0.96f),
      )
    )
    isNeumorph -> Brush.linearGradient(
      if (glass.isDark) listOf(Color(0xFF1E242E), Color(0xFF171C24))
      else listOf(Color(0xFFF0F4F9), Color(0xFFE1E7EF))
    )
    isMinimalFlat -> Brush.verticalGradient(
      if (glass.isDark) listOf(Color(0xFF0F131A), Color(0xFF0F131A))
      else listOf(SurfaceWhite, SurfaceWhite)
    )
    else -> Brush.verticalGradient(listOf(glass.navTop, glass.navBottom))
  }

  val borderColor = when {
    isNeumorph -> if (glass.isDark) Color.White.copy(alpha = 0.08f) else SurfaceWhite.copy(alpha = 0.95f)
    isMinimalFlat -> glass.divider
    isDarkGlass -> Color.White.copy(alpha = 0.16f)
    else -> glass.glassBorderTop
  }

  val activeTint = when {
    isDarkGlass -> if (isDarkNeonLens) glass.accentGlow else SurfaceWhite
    else -> glass.accentPrimary
  }
  val inactiveTint = when {
    isDarkGlass -> Color.White.copy(alpha = 0.50f)
    else -> glass.mutedText
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxWidth()
      .shadow(
        elevation = if (isMinimalFlat) 2.dp else if (isPreview) 5.dp else 16.dp,
        shape = shape,
        ambientColor = if (isDarkGlass) glass.accentGlow.copy(alpha = 0.28f) else glass.accentPrimary.copy(alpha = 0.18f),
        spotColor = if (isPrism || isDarkNeonLens) glass.accentBright.copy(alpha = 0.45f) else glass.accentDeep.copy(alpha = 0.26f),
      )
      .clip(shape)
      .background(bgBrush)
      .then(
        if (!isPrism) Modifier.border(if (isNeumorph) 1.5.dp else 1.15.dp, borderColor, shape)
        else Modifier
      ),
  ) {
    val barWidthDp = maxWidth
    val tabWidthDp = barWidthDp / tabs.size.toFloat()
    val slideX by animateDpAsState(
      targetValue = tabWidthDp * activeIndex,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
      label = "nav_slide_x",
    )

    // Animated Prism Sweep Border overlay
    if (isPrism) {
      Canvas(modifier = Modifier.matchParentSize()) {
        rotate(degrees = prismAngle, pivot = center) {
          drawRoundRect(
            brush = Brush.sweepGradient(
              listOf(glass.accentBright, GoldAccent, Color(0xFF38BDF8), Color(0xFFC084FC), glass.accentBright)
            ),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f),
          )
        }
      }
    }

    // Gliding Indicator Layers (Cursor Lens, Spotlight, Rim Glow, Neon Wave)
    if (isCursorLens || isIosDock) {
      Box(
        modifier = Modifier
          .offset(x = slideX + 4.dp, y = if (isPreview) 4.dp else 6.dp)
          .width((tabWidthDp - 8.dp).coerceAtLeast(24.dp))
          .height(if (isPreview) 40.dp else 52.dp)
          .clip(RoundedCornerShape(if (isIosDock) 18.dp else 22.dp))
          .background(
            if (isDarkGlass) Color.White.copy(alpha = 0.16f)
            else glass.chipBg.copy(alpha = 0.85f)
          )
          .border(1.dp, if (isDarkGlass) Color.White.copy(alpha = 0.25f) else glass.glassBorderTop, RoundedCornerShape(if (isIosDock) 18.dp else 22.dp)),
      )
    }

    if (isRimGlow) {
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = slideX + (tabWidthDp * 0.18f))
          .width(tabWidthDp * 0.64f)
          .height(3.dp)
          .clip(CircleShape)
          .background(Brush.horizontalGradient(listOf(Color.Transparent, glass.accentGlow, SurfaceWhite, glass.accentGlow, Color.Transparent))),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = slideX)
          .width(tabWidthDp)
          .height(if (isPreview) 36.dp else 44.dp)
          .background(Brush.verticalGradient(listOf(glass.accentBright.copy(alpha = 0.30f), Color.Transparent))),
      )
    }

    if (isSpotlight) {
      Canvas(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = slideX)
          .width(tabWidthDp)
          .height(if (isPreview) 48.dp else 62.dp),
      ) {
        val path = Path().apply {
          moveTo(size.width * 0.30f, 0f)
          lineTo(size.width * 0.70f, 0f)
          lineTo(size.width * 0.96f, size.height)
          lineTo(size.width * 0.04f, size.height)
          close()
        }
        drawPath(
          path = path,
          brush = Brush.verticalGradient(listOf(glass.accentGlow.copy(alpha = 0.34f), Color.Transparent)),
        )
      }
    }

    if (isNeonWave) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .offset(x = slideX + (tabWidthDp * 0.22f), y = (-2).dp)
          .width(tabWidthDp * 0.56f)
          .height(3.5.dp)
          .shadow(8.dp, CircleShape, spotColor = glass.accentGlow)
          .clip(CircleShape)
          .background(Brush.horizontalGradient(listOf(glass.accentBright, glass.accentGlow, glass.accentBright))),
      )
    }

    // Tab Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = if (isPreview) 5.dp else 7.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      tabs.forEach { tab ->
        val selected = currentRoute == tab.route
        val inter = remember { MutableInteractionSource() }
        val tint by animateColorAsState(if (selected) activeTint else inactiveTint, tween(200), label = "nt_${tab.route}")
        val liftDp by animateDpAsState(
          targetValue = if (selected && isSpringLift) (if (isPreview) (-10).dp else (-18).dp) else if (selected) (-2).dp else 0.dp,
          animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
          label = "nl_${tab.route}",
        )
        val scaleVal by animateFloatAsState(
          targetValue = if (selected) 1.12f else 1f,
          animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
          label = "ns_${tab.route}",
        )

        Column(
          modifier = Modifier
            .then(if (!isPreview) Modifier.testTag("nav_${tab.route}") else Modifier)
            .weight(1f)
            .bounceScale(inter, pressedScale = 0.88f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .then(
              when {
                selected && isAurora -> Modifier
                  .background(Brush.verticalGradient(listOf(glass.accentBright.copy(alpha = 0.55f), glass.accentPrimary.copy(alpha = 0.35f))))
                  .border(1.2.dp, SurfaceWhite.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                selected && isPillHighlight -> Modifier.background(glass.chipBg)
                selected && isNeumorph -> Modifier
                  .background(if (glass.isDark) Color(0xFF141820) else Color(0xFFE0E6EE))
                  .border(1.dp, if (glass.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                else -> Modifier
              }
            )
            .clickable(
              role = Role.Tab,
              interactionSource = inter,
              indication = ripple(bounded = true, color = glass.accentBright),
            ) { onNavigate(tab.route) }
            .padding(vertical = if (isPreview) 4.dp else 5.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Box(
            modifier = Modifier
              .offset(y = liftDp)
              .size(if (isPreview) 24.dp else 32.dp),
            contentAlignment = Alignment.Center,
          ) {
            if (selected && isBounceRing) {
              Box(
                modifier = Modifier
                  .size(if (isPreview) 22.dp else 28.dp)
                  .scale(pulseScale)
                  .alpha(pulseAlpha)
                  .clip(CircleShape)
                  .border(2.dp, glass.accentGlow, CircleShape),
              )
            }
            if (selected && (isSpringLift || isDarkNeonLens)) {
              Box(
                modifier = Modifier
                  .matchParentSize()
                  .shadow(10.dp, CircleShape, spotColor = glass.accentGlow)
                  .clip(CircleShape)
                  .background(
                    if (isDarkNeonLens) Brush.radialGradient(listOf(glass.accentBright.copy(alpha = 0.35f), glass.accentPrimary.copy(alpha = 0.10f)))
                    else Brush.verticalGradient(listOf(glass.accentBright, glass.accentPrimary))
                  )
                  .border(1.4.dp, if (isDarkNeonLens) glass.accentGlow else SurfaceWhite.copy(alpha = 0.85f), CircleShape),
              )
            }
            val iconVec = if (isOutline) tab.iconUnselected else if (selected) tab.iconSelected else tab.iconUnselected
            Icon(
              imageVector = iconVec,
              contentDescription = stringResource(tab.labelRes),
              tint = if (selected && isSpringLift) SurfaceWhite else tint,
              modifier = Modifier.size(((if (isPreview) 15f else 20f) * scaleVal).dp),
            )
          }

          Text(
            text = stringResource(tab.labelRes),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = if (isPreview) 8.5.sp else 10.sp,
              fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            ),
            color = tint,
          )

          if (isMinimalFlat && selected) {
            Box(Modifier.size(4.dp).clip(CircleShape).background(glass.accentPrimary))
          } else if (isOutline && selected) {
            Box(Modifier.width(16.dp).height(2.5.dp).clip(CircleShape).background(glass.accentPrimary))
          }
        }
      }
    }
  }
}
