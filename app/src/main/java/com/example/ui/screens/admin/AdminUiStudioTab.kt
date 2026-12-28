package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppConfig
import com.example.ui.components.CoimaxNavStyleCatalog
import com.example.ui.components.CoimaxTab
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.LiquidGlassThemeToggle
import com.example.ui.components.NavBarStyleMeta
import com.example.ui.components.StyledCoimaxBottomNav
import com.example.ui.components.bounceScale
import com.example.ui.theme.ButtonStyleMeta
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.UiStyleCatalog
import com.example.ui.theme.UiSurfaceStyleMeta

@Composable
fun AdminUiStudioTab(
  config: AppConfig,
  isDark: Boolean,
  isBusy: Boolean,
  onToggleDarkMode: (() -> Unit)?,
  onSave: (AppConfig) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  var uiSurfaceStyle by remember(config.uiSurfaceStyle) { mutableStateOf(UiStyleCatalog.normalizeSurface(config.uiSurfaceStyle)) }
  var buttonStyle by remember(config.buttonStyle) { mutableStateOf(UiStyleCatalog.normalizeButton(config.buttonStyle)) }
  var navBarStyle by remember(config.navBarStyle) { mutableIntStateOf(config.navBarStyle.coerceIn(1, 20)) }
  var appThemeKey by remember(config.appThemeKey) { mutableStateOf(config.appThemeKey) }
  var buyButtonColorKey by remember(config.buyButtonColorKey) { mutableStateOf(config.buyButtonColorKey) }
  var priceBadgeColorKey by remember(config.priceBadgeColorKey) { mutableStateOf(config.priceBadgeColorKey) }
  var homeLayoutKey by remember(config.homeLayoutKey) { mutableIntStateOf(config.homeLayoutKey.coerceIn(1, 10)) }
  var actionLayoutKey by remember(config.actionLayoutKey) { mutableIntStateOf(config.actionLayoutKey.coerceIn(1, 10)) }
  var previewDark by remember(isDark) { mutableStateOf(isDark) }
  var previewNavRoute by remember { mutableStateOf(CoimaxTab.HOME.route) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Hero Studio Header + Figma 3D Liquid Glass Light/Dark Toggle
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
            Text("UI Studio & Themes", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
          }
          Spacer(Modifier.height(4.dp))
          Text(
            "Customize Liquid Glass, Glassmorphism, Claymorphism, Neomorphism, Minimalism, 20 Bottom Bars, Colors & Layouts.",
            style = MaterialTheme.typography.bodySmall,
            color = glass.mutedText,
          )
        }
        LiquidGlassThemeToggle(
          isDark = if (onToggleDarkMode != null) isDark else previewDark,
          onToggle = {
            if (onToggleDarkMode != null) onToggleDarkMode() else previewDark = !previewDark
          },
          testTag = "admin_studio_liquid_toggle",
        )
      }
    }

    // 1. UI Surface Aesthetic Styles (5 — Liquid Glass hero focus)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.Layers, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("UI Surface Style (5 Aesthetics)", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      val activeMeta = UiStyleCatalog.surfaceMeta(uiSurfaceStyle)
      Text(
        "Selected: ${activeMeta.name} — ${activeMeta.subtitle}",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        UiStyleCatalog.surfaceStyles.forEach { meta ->
          SurfaceStyleOptionCard(
            meta = meta,
            selected = uiSurfaceStyle == meta.key,
            onClick = { uiSurfaceStyle = meta.key },
          )
        }
      }
    }

    // 2. Button Aesthetic Styles (5 Premium Looks)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.SmartButton, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Button Aesthetic Style (5 Styles)", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      val btnMeta = UiStyleCatalog.buttonMeta(buttonStyle)
      Text(
        "Selected: ${btnMeta.name} — applies to Buy, Deposit, Withdraw & CTA buttons.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        UiStyleCatalog.buttonStyles.forEach { meta ->
          ButtonStyleOptionRow(
            meta = meta,
            selected = buttonStyle == meta.key,
            onClick = { buttonStyle = meta.key },
          )
        }
      }
    }

    // 3. Customizable Animated Bottom Navigation Bar Styles (20 Styles)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.ViewCarousel, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Bottom Navigation Styles (20)", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      val navMeta = CoimaxNavStyleCatalog.meta(navBarStyle)
      Text(
        "Selected: #${navMeta.id} ${navMeta.name} — tap the live preview tabs below to test animation!",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))

      // Live interactive mini bottom-nav preview box
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(
            Brush.verticalGradient(
              if (glass.isDark) listOf(Color(0xFF0B0F17), glass.bgMid)
              else listOf(glass.chipBg.copy(alpha = 0.65f), glass.subtleBg)
            )
          )
          .border(1.dp, glass.border, RoundedCornerShape(18.dp))
          .padding(horizontal = 8.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
      ) {
        StyledCoimaxBottomNav(
          styleKey = navBarStyle,
          currentRoute = previewNavRoute,
          onNavigate = { previewNavRoute = it },
          isPreview = true,
        )
      }

      Spacer(Modifier.height(10.dp))
      val rows = CoimaxNavStyleCatalog.styles.chunked(2)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { meta ->
              NavBarStyleOptionChip(
                meta = meta,
                selected = navBarStyle == meta.id,
                onClick = { navBarStyle = meta.id },
                modifier = Modifier.weight(1f),
              )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }
    }

    // 4. Moved existing Color Theme Section (26 App Themes, 10 Buy Button, 10 Price Badge)
    AdminColorThemeSection(
      selectedThemeKey = appThemeKey,
      onSelectTheme = { appThemeKey = it },
      selectedBuyButtonKey = buyButtonColorKey,
      onSelectBuyButton = { buyButtonColorKey = it },
      selectedPriceBadgeKey = priceBadgeColorKey,
      onSelectPriceBadge = { priceBadgeColorKey = it },
    )

    // 5. Moved existing Layout Customization Section (10 Home Layouts, 10 Action Layouts)
    AdminLayoutCustomizationSection(
      selectedHomeLayout = homeLayoutKey,
      onSelectHomeLayout = { homeLayoutKey = it },
      selectedActionLayout = actionLayoutKey,
      onSelectActionLayout = { actionLayoutKey = it },
    )

    // Save All UI Studio Settings CTA
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Text(
        "Apply to All Users",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.titleText,
      )
      Text(
        "Saves surface style, button style, bottom bar, app theme, buy/price colors & Home layouts globally.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))
      GradientButton(
        text = if (isBusy) "Applying UI Studio..." else "Save UI Studio & Themes",
        isSuccess = true,
        isLoading = isBusy,
        enabled = !isBusy,
        onClick = {
          onSave(
            config.copy(
              uiSurfaceStyle = uiSurfaceStyle,
              buttonStyle = buttonStyle,
              navBarStyle = navBarStyle.coerceIn(1, 20),
              appThemeKey = appThemeKey,
              buyButtonColorKey = buyButtonColorKey,
              priceBadgeColorKey = priceBadgeColorKey,
              homeLayoutKey = homeLayoutKey.coerceIn(1, 10),
              actionLayoutKey = actionLayoutKey.coerceIn(1, 10),
            )
          )
        },
        testTag = "admin_save_ui_studio_button",
      )
    }
  }
}

@Composable
private fun SurfaceStyleOptionCard(
  meta: UiSurfaceStyleMeta,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val inter = remember { MutableInteractionSource() }
  val previewShape = when (meta.key) {
    UiStyleCatalog.SURFACE_CLAYMORPHISM -> RoundedCornerShape(18.dp)
    UiStyleCatalog.SURFACE_MINIMALISM -> RoundedCornerShape(6.dp)
    else -> RoundedCornerShape(14.dp)
  }
  val previewBg = when (meta.key) {
    UiStyleCatalog.SURFACE_LIQUID_GLASS -> Brush.linearGradient(listOf(glass.accentBright.copy(alpha = 0.36f), glass.accentGlow.copy(alpha = 0.22f)))
    UiStyleCatalog.SURFACE_GLASSMORPHISM -> Brush.linearGradient(listOf(Color(0xFF1F2937).copy(alpha = 0.72f), Color(0xFF0F172A).copy(alpha = 0.80f)))
    UiStyleCatalog.SURFACE_CLAYMORPHISM -> Brush.linearGradient(listOf(SurfaceWhite, lerp(SurfaceWhite, glass.accentGlow, 0.45f)))
    UiStyleCatalog.SURFACE_NEOMORPHISM -> Brush.linearGradient(if (glass.isDark) listOf(Color(0xFF232936), Color(0xFF171C24)) else listOf(Color(0xFFF1F5FA), Color(0xFFE0E6F0)))
    else -> Brush.verticalGradient(if (glass.isDark) listOf(Color(0xFF11161F), Color(0xFF11161F)) else listOf(SurfaceWhite, SurfaceWhite))
  }
  val previewBorder = when (meta.key) {
    UiStyleCatalog.SURFACE_MINIMALISM -> glass.divider
    UiStyleCatalog.SURFACE_GLASSMORPHISM -> Color.White.copy(alpha = 0.42f)
    UiStyleCatalog.SURFACE_CLAYMORPHISM -> SurfaceWhite
    else -> glass.glassBorderTop
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("admin_surface_${meta.key}")
      .bounceScale(inter, pressedScale = 0.97f)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) glass.chipBg else glass.subtleBg)
      .border(if (selected) 1.8.dp else 1.dp, if (selected) glass.accentPrimary else glass.border, RoundedCornerShape(16.dp))
      .clickable(interactionSource = inter, indication = null, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(width = 50.dp, height = 40.dp)
        .shadow(if (meta.key == UiStyleCatalog.SURFACE_MINIMALISM) 0.dp else 6.dp, previewShape)
        .clip(previewShape)
        .background(previewBg)
        .border(if (meta.key == UiStyleCatalog.SURFACE_CLAYMORPHISM) 1.8.dp else 1.1.dp, previewBorder, previewShape),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(width = 24.dp, height = 8.dp)
          .clip(CircleShape)
          .background(if (meta.key == UiStyleCatalog.SURFACE_GLASSMORPHISM) Color.White.copy(alpha = 0.55f) else glass.accentPrimary.copy(alpha = 0.72f)),
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(meta.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (meta.key == UiStyleCatalog.SURFACE_LIQUID_GLASS) glass.accentPrimary else glass.chipBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            meta.badge,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
            color = if (meta.key == UiStyleCatalog.SURFACE_LIQUID_GLASS) SurfaceWhite else glass.accentText,
          )
        }
      }
      Text(meta.subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }

    if (selected) {
      Box(
        modifier = Modifier.size(24.dp).clip(CircleShape).background(glass.accentPrimary),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(14.dp))
      }
    }
  }
}

@Composable
private fun ButtonStyleOptionRow(
  meta: ButtonStyleMeta,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val inter = remember { MutableInteractionSource() }
  val chipShape = when (meta.key) {
    UiStyleCatalog.BUTTON_CLAY_3D -> RoundedCornerShape(20.dp)
    UiStyleCatalog.BUTTON_MINIMAL_FLAT -> RoundedCornerShape(6.dp)
    else -> RoundedCornerShape(10.dp)
  }
  val chipBg = when (meta.key) {
    UiStyleCatalog.BUTTON_NEON_RIM -> Brush.verticalGradient(listOf(Color(0xFF131A26), Color(0xFF0A0E15)))
    UiStyleCatalog.BUTTON_NEUMORPH -> Brush.linearGradient(if (glass.isDark) listOf(Color(0xFF252D3B), Color(0xFF1A202B)) else listOf(Color(0xFFF3F6FB), Color(0xFFE0E7F2)))
    UiStyleCatalog.BUTTON_MINIMAL_FLAT -> Brush.linearGradient(listOf(glass.accentPrimary, glass.accentPrimary))
    else -> Brush.linearGradient(listOf(glass.accentBright, glass.accentPrimary))
  }
  val chipTextColor = when (meta.key) {
    UiStyleCatalog.BUTTON_NEON_RIM -> glass.accentBright
    UiStyleCatalog.BUTTON_NEUMORPH -> glass.accentText
    else -> SurfaceWhite
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("admin_btn_style_${meta.key}")
      .bounceScale(inter, pressedScale = 0.97f)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .background(if (selected) glass.chipBg else glass.subtleBg)
      .border(if (selected) 1.6.dp else 1.dp, if (selected) glass.accentPrimary else glass.border, RoundedCornerShape(14.dp))
      .clickable(interactionSource = inter, indication = null, onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .size(width = 66.dp, height = 30.dp)
        .shadow(if (meta.key == UiStyleCatalog.BUTTON_MINIMAL_FLAT) 0.dp else 5.dp, chipShape)
        .clip(chipShape)
        .background(chipBg)
        .border(
          width = if (meta.key == UiStyleCatalog.BUTTON_NEON_RIM || meta.key == UiStyleCatalog.BUTTON_CLAY_3D) 1.4.dp else 0.8.dp,
          color = if (meta.key == UiStyleCatalog.BUTTON_NEON_RIM) glass.accentBright else SurfaceWhite.copy(alpha = 0.65f),
          shape = chipShape,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Text("BUY", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold), color = chipTextColor)
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(meta.name, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
      Text(meta.subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }

    if (selected) {
      Box(
        modifier = Modifier.size(22.dp).clip(CircleShape).background(glass.accentPrimary),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(13.dp))
      }
    }
  }
}

@Composable
private fun NavBarStyleOptionChip(
  meta: NavBarStyleMeta,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val inter = remember { MutableInteractionSource() }
  Column(
    modifier = modifier
      .testTag("admin_nav_style_${meta.id}")
      .bounceScale(inter, pressedScale = 0.96f)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .background(if (selected) glass.chipBg else glass.subtleBg)
      .border(if (selected) 1.8.dp else 1.dp, if (selected) glass.accentPrimary else glass.border, RoundedCornerShape(14.dp))
      .clickable(interactionSource = inter, indication = null, onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 9.dp),
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        "#${meta.id} · ${meta.tag}",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold),
        color = if (selected) glass.accentPrimary else glass.mutedText,
      )
      if (selected) {
        Icon(Icons.Filled.Check, contentDescription = null, tint = glass.accentPrimary, modifier = Modifier.size(14.dp))
      }
    }
    Text(
      meta.name,
      style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
      color = glass.titleText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      meta.subtitle,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
      color = glass.mutedText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
