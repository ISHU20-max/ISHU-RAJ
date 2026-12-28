package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BackendMode
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerBright
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LiquidGlassBorderBottom
import com.example.ui.theme.LiquidGlassBorderTop
import com.example.ui.theme.LiquidGlassBottom
import com.example.ui.theme.LiquidGlassSheen
import com.example.ui.theme.LiquidGlassTop
import com.example.ui.theme.LiquidNavBottom
import com.example.ui.theme.LiquidNavTop
import com.example.ui.theme.LiquidOrbAqua
import com.example.ui.theme.LiquidOrbMist
import com.example.ui.theme.LiquidOrbSky
import com.example.ui.theme.MistBgBottom
import com.example.ui.theme.MistBgTop
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.Sapphire
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.DangerSoftDark
import com.example.ui.theme.GoldSoftDark
import com.example.ui.theme.SuccessSoftDark

@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val a = glass.orbAlphaScale
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(glass.bgTop, glass.bgMid, glass.bgBottom))
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidOrbAqua.copy(alpha = (if (glass.isDark) 0.24f else 0.32f) * a), LiquidOrbAqua.copy(alpha = 0f)),
            center = Offset(size.width * 0.90f, size.height * 0.14f),
            radius = size.width * 0.62f,
          ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.90f, size.height * 0.14f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidOrbMist.copy(alpha = (if (glass.isDark) 0.16f else 0.24f) * a), LiquidOrbMist.copy(alpha = 0f)),
            center = Offset(size.width * 0.10f, size.height * 0.46f),
            radius = size.width * 0.56f,
          ),
        radius = size.width * 0.56f,
        center = Offset(size.width * 0.10f, size.height * 0.46f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(
              (if (glass.isDark) Color(0xFF374151) else LiquidOrbSky).copy(alpha = (if (glass.isDark) 0.48f else 0.10f) * a),
              Color.Transparent,
            ),
            center = Offset(size.width * 0.82f, size.height * 0.84f),
            radius = size.width * 0.62f,
          ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.82f, size.height * 0.84f),
      )
    }
    content()
  }
}

@Composable
fun CoimaxLogo(size: Dp = 48.dp, modifier: Modifier = Modifier, logoUrl: String = "") {
  val cd = stringResource(R.string.cd_brand_logo)
  val glass = LocalCoimaxGlass.current
  if (logoUrl.isNotBlank()) {
    Box(
      modifier = modifier
        .size(size)
        .clip(CircleShape)
        .background(if (glass.isDark) Color(0xFF1F2937) else SurfaceWhite)
        .border(1.5.dp, if (glass.isDark) SkyBright.copy(alpha = 0.55f) else SurfaceWhite.copy(alpha = 0.85f), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      AsyncImage(
        model = logoUrl,
        contentDescription = cd,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize().padding(3.dp).clip(CircleShape),
      )
    }
    return
  }
  Canvas(modifier = modifier.size(size).semantics { contentDescription = cd }) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = w * 0.47f

    drawCircle(
      brush = Brush.linearGradient(listOf(CyanGlow, SkyPrimary)),
      radius = r,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = SurfaceWhite,
      radius = w * 0.375f,
      center = Offset(cx, cy),
      style =
        Stroke(
          width = w * 0.025f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.035f, w * 0.042f)),
        ),
    )
    val arcR = w * 0.21f
    drawArc(
      color = SurfaceWhite,
      startAngle = 42f,
      sweepAngle = 276f,
      useCenter = false,
      topLeft = Offset(cx - arcR, cy - arcR),
      size = Size(arcR * 2f, arcR * 2f),
      style = Stroke(width = w * 0.105f, cap = StrokeCap.Round),
    )
    val tickW = w * 0.045f
    drawLine(SurfaceWhite, Offset(cx - w * 0.045f, w * 0.20f), Offset(cx - w * 0.045f, w * 0.31f), tickW, StrokeCap.Round)
    drawLine(SurfaceWhite, Offset(cx + w * 0.055f, w * 0.20f), Offset(cx + w * 0.055f, w * 0.31f), tickW, StrokeCap.Round)
    drawLine(SurfaceWhite, Offset(cx - w * 0.045f, w * 0.69f), Offset(cx - w * 0.045f, w * 0.80f), tickW, StrokeCap.Round)
    drawLine(SurfaceWhite, Offset(cx + w * 0.055f, w * 0.69f), Offset(cx + w * 0.055f, w * 0.80f), tickW, StrokeCap.Round)
  }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 24.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .shadow(
          elevation = if (glass.isDark) 10.dp else 14.dp,
          shape = shape,
          ambientColor = if (glass.isDark) CyanGlow.copy(alpha = 0.08f) else SkyPrimary.copy(alpha = 0.14f),
          spotColor = NavyDeep.copy(alpha = if (glass.isDark) 0.45f else 0.14f),
        )
        .clip(shape)
        .background(
          Brush.linearGradient(
            colors = listOf(glass.glassTop, glass.glassBottom),
            start = Offset(0f, 0f),
            end = Offset(600f, 900f),
          )
        )
        .border(
          width = 1.2.dp,
          brush = Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
          shape = shape,
        ),
  ) {
    // Subtle specular top-edge sheen
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(28.dp)
          .background(Brush.verticalGradient(listOf(glass.glassSheen, Color.Transparent))),
    )
    Column(modifier = Modifier.padding(16.dp), content = content)
  }
}

@Composable
fun GradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isLoading: Boolean = false,
  isGold: Boolean = false,
  isDanger: Boolean = false,
  isSuccess: Boolean = false,
  testTag: String? = null,
) {
  val colors =
    when {
      !enabled && !isLoading -> listOf(TextMuted.copy(alpha = 0.4f), TextMuted.copy(alpha = 0.4f))
      isGold -> listOf(GoldAccent, GoldDeep)
      isDanger -> listOf(DangerBright, Color(0xFFB91C1C))
      isSuccess -> listOf(SuccessBright, SuccessGreen)
      else -> listOf(SkyBright, SkyPrimary, NavyDeep)
    }
  val shape = RoundedCornerShape(16.dp)
  val interactionSource = remember { MutableInteractionSource() }
  Box(
    modifier =
      modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .bounceScale(interactionSource, pressedScale = 0.96f)
        .fillMaxWidth()
        .height(50.dp)
        .shadow(
          elevation = if (enabled || isLoading) 8.dp else 0.dp,
          shape = shape,
          spotColor = colors.first().copy(alpha = 0.38f),
        )
        .clip(shape)
        .background(Brush.linearGradient(colors))
        .border(
          width = 1.dp,
          brush =
            Brush.verticalGradient(
              listOf(SurfaceWhite.copy(alpha = if (enabled) 0.55f else 0.15f), Color.Transparent)
            ),
          shape = shape,
        )
        .clickable(
          enabled = enabled && !isLoading,
          role = Role.Button,
          interactionSource = interactionSource,
          indication = ripple(color = SurfaceWhite),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Liquid glass capsule top highlight
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .height(22.dp)
          .background(Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.24f), Color.Transparent))),
    )
    if (isLoading) {
      AnimatedDotsLoader(color = SurfaceWhite, dotSize = 7.dp, spacing = 6.dp)
    } else {
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite, fontSize = 15.sp),
      )
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val glass = LocalCoimaxGlass.current
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier.width(4.dp)
            .height(18.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(SkyBright)
      )
      Spacer(Modifier.width(10.dp))
      Text(title, style = MaterialTheme.typography.titleMedium, color = glass.titleText)
    }
    if (actionLabel != null && onAction != null) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onAction)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(actionLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = glass.accentText)
      }
    }
  }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  val key = status.lowercase().trim()
  val (bg, fg, label) =
    when (key) {
      "pending", "processing" -> Triple(if (glass.isDark) GoldSoftDark else GoldSoftBg, if (glass.isDark) GoldAccent else GoldTextDark, "Pending")
      "approved", "confirmed", "success", "paid", "completed" -> Triple(if (glass.isDark) SuccessSoftDark else SuccessSoft, if (glass.isDark) SuccessBright else SuccessGreen, "Approved")
      "rejected", "cancelled", "failed", "refunded" -> Triple(if (glass.isDark) DangerSoftDark else DangerSoft, if (glass.isDark) DangerBright else DangerRed, "Rejected")
      else -> Triple(glass.chipBg, glass.accentText, status.replaceFirstChar { it.uppercase() })
    }
  val icon =
    when (key) {
      "pending", "processing" -> Icons.Filled.Schedule
      "approved", "confirmed", "success", "paid", "completed" -> Icons.Filled.CheckCircle
      "rejected", "cancelled", "failed", "refunded" -> Icons.Filled.Cancel
      else -> null
    }
  Row(
    modifier = modifier.clip(RoundedCornerShape(20.dp)).background(bg).padding(horizontal = 9.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    if (key == "pending" || key == "processing") {
      AnimatedPulseDot(color = fg, size = 5.dp)
    } else if (icon != null) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
    }
    Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
  }
}

@Composable
fun BackendStatusChip(mode: BackendMode, modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  val isLive = mode == BackendMode.SUPABASE_LIVE
  val bg = if (isLive) (if (glass.isDark) SuccessSoftDark else SuccessSoft) else (if (glass.isDark) GoldSoftDark else GoldSoftBg)
  val fg = if (isLive) (if (glass.isDark) SuccessBright else SuccessGreen) else (if (glass.isDark) GoldAccent else GoldTextDark)
  val text = stringResource(if (isLive) R.string.supabase_connected_badge else R.string.preview_badge)
  Row(
    modifier = modifier.clip(RoundedCornerShape(20.dp)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    AnimatedPulseDot(color = fg, size = 5.dp)
    Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg)
  }
}

@Composable
fun SubtleAdminFooter(
  backendMode: BackendMode,
  onOpenAdmin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  Column(
    modifier = modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    BackendStatusChip(mode = backendMode)
    Row(
      modifier =
        Modifier.testTag("open_admin_footer")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(20.dp))
          .background(glass.glassTop)
          .border(1.dp, glass.border, RoundedCornerShape(20.dp))
          .clickable(role = Role.Button, onClick = onOpenAdmin)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.AdminPanelSettings,
        contentDescription = stringResource(R.string.cd_admin_panel),
        tint = glass.accentText,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = stringResource(R.string.admin_footer_label),
        style = MaterialTheme.typography.labelMedium,
        color = glass.accentText,
      )
    }
  }
}

@Composable
fun SupportFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
  val cd = stringResource(R.string.cd_support)
  val interactionSource = remember { MutableInteractionSource() }
  Surface(
    modifier =
      modifier
        .testTag("support_fab")
        .bounceScale(interactionSource, pressedScale = 0.90f)
        .size(52.dp)
        .shadow(8.dp, CircleShape, spotColor = SuccessGreen.copy(alpha = 0.45f)),
    shape = CircleShape,
    color = Color.Transparent,
    border = BorderStroke(3.dp, SurfaceWhite),
    interactionSource = interactionSource,
    onClick = onClick,
  ) {
    Box(
      modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(SuccessBright, SuccessGreen))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(Icons.Filled.HeadsetMic, contentDescription = cd, tint = SurfaceWhite, modifier = Modifier.size(22.dp))
    }
  }
}

enum class CoimaxTab(
  val route: String,
  val labelRes: Int,
  val iconSelected: ImageVector,
  val iconUnselected: ImageVector,
) {
  HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
  PLANS("plans", R.string.nav_plans, Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
  SCRATCH("scratch", R.string.nav_scratch, Icons.Filled.ConfirmationNumber, Icons.Filled.ConfirmationNumber),
  TEAM("team", R.string.nav_team, Icons.Filled.Groups, Icons.Outlined.Groups),
  PROFILE("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun CoimaxBottomNav(
  currentRoute: String?,
  onNavigate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val scratchSelected = currentRoute == CoimaxTab.SCRATCH.route
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(start = 12.dp, end = 12.dp, bottom = 8.dp, top = 22.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    val dockShape = RoundedCornerShape(28.dp)
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .shadow(
            elevation = 18.dp,
            shape = dockShape,
            ambientColor = if (glass.isDark) CyanGlow.copy(alpha = 0.14f) else SkyPrimary.copy(alpha = 0.22f),
            spotColor = NavyDeep.copy(alpha = if (glass.isDark) 0.55f else 0.22f),
          )
          .clip(dockShape)
          .background(Brush.verticalGradient(listOf(glass.navTop, glass.navBottom)))
          .border(
            width = 1.25.dp,
            brush = Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
            shape = dockShape,
          ),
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
              Spacer(Modifier.height(30.dp))
              Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (scratchSelected) glass.accentText else glass.mutedText,
              )
            }
          } else {
            val iconScale = animateFloatAsState(
              targetValue = if (selected) 1.1f else 1f,
              animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
              label = "tab_scale_${tab.route}",
            )
            Column(
              modifier =
                Modifier.testTag("nav_${tab.route}")
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(role = Role.Tab) { onNavigate(tab.route) }
                  .padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box(
                modifier = Modifier.width(40.dp)
                  .height(30.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .then(
                    if (selected) Modifier.background(Brush.linearGradient(listOf(SkyBright, OceanBlue)))
                    else Modifier
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                  contentDescription = stringResource(tab.labelRes),
                  tint = if (selected) SurfaceWhite else glass.mutedText,
                  modifier = Modifier.size((20f * iconScale.value).dp),
                )
              }
              Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) glass.accentText else glass.mutedText,
              )
            }
          }
        }
      }
    }

    val scratchInteraction = remember { MutableInteractionSource() }
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset(y = (-16).dp)
          .bounceScale(scratchInteraction, pressedScale = 0.90f)
          .testTag("nav_${CoimaxTab.SCRATCH.route}")
          .size(56.dp)
          .shadow(
            elevation = 12.dp,
            shape = CircleShape,
            ambientColor = if (scratchSelected) GoldDeep.copy(alpha = 0.45f) else SkyPrimary.copy(alpha = 0.4f),
            spotColor = if (scratchSelected) GoldAccent.copy(alpha = 0.55f) else NavyMid.copy(alpha = 0.45f),
          )
          .clip(CircleShape)
          .background(
            brush =
              if (scratchSelected) Brush.verticalGradient(listOf(GoldAccent, GoldDeep))
              else Brush.verticalGradient(listOf(SkyBright, SkyPrimary, NavyMid))
          )
          .border(width = 3.dp, color = SurfaceWhite, shape = CircleShape)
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
        tint = SurfaceWhite,
        modifier = Modifier.size(25.dp),
      )
    }
  }
}

@Composable
fun GradientOceanHeader(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val headerGradient =
    if (glass.isDark) {
      Brush.linearGradient(listOf(Color(0xFF05070B), Color(0xFF1F2937), Color(0xFF374151)))
    } else {
      Brush.linearGradient(listOf(NavyDeep, Sapphire, SkyBright))
    }
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
        .background(headerGradient),
  ) {
    Canvas(modifier = Modifier.matchParentSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(CyanGlow.copy(alpha = 0.36f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.18f),
            radius = size.width * 0.48f,
          ),
        radius = size.width * 0.48f,
        center = Offset(size.width * 0.88f, size.height * 0.18f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(SurfaceWhite.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.14f, size.height * 0.78f),
            radius = size.width * 0.42f,
          ),
        radius = size.width * 0.42f,
        center = Offset(size.width * 0.14f, size.height * 0.78f),
      )
    }
    Column(modifier = Modifier.fillMaxWidth(), content = content)
  }
}
