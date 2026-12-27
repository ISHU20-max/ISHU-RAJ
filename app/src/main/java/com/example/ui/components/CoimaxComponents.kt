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

@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(MistBgTop, MistBgBottom, IceBlue.copy(alpha = 0.72f)))
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidOrbAqua.copy(alpha = 0.42f), LiquidOrbAqua.copy(alpha = 0f)),
            center = Offset(size.width * 0.92f, size.height * 0.14f),
            radius = size.width * 0.62f,
          ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.92f, size.height * 0.14f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidOrbMist.copy(alpha = 0.28f), LiquidOrbMist.copy(alpha = 0f)),
            center = Offset(size.width * 0.08f, size.height * 0.46f),
            radius = size.width * 0.58f,
          ),
        radius = size.width * 0.58f,
        center = Offset(size.width * 0.08f, size.height * 0.46f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidOrbSky.copy(alpha = 0.26f), LiquidOrbSky.copy(alpha = 0f)),
            center = Offset(size.width * 0.85f, size.height * 0.82f),
            radius = size.width * 0.56f,
          ),
        radius = size.width * 0.56f,
        center = Offset(size.width * 0.85f, size.height * 0.82f),
      )
    }
    content()
  }
}

@Composable
fun CoimaxLogo(size: Dp = 48.dp, modifier: Modifier = Modifier, logoUrl: String = "") {
  val cd = stringResource(R.string.cd_brand_logo)
  if (logoUrl.isNotBlank()) {
    AsyncImage(
      model = logoUrl,
      contentDescription = cd,
      contentScale = ContentScale.Crop,
      modifier = modifier.size(size).clip(CircleShape).border(1.5.dp, SurfaceWhite.copy(alpha = 0.7f), CircleShape),
    )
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
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .shadow(
          elevation = 14.dp,
          shape = shape,
          ambientColor = SkyPrimary.copy(alpha = 0.14f),
          spotColor = NavyDeep.copy(alpha = 0.14f),
        )
        .clip(shape)
        .background(
          Brush.linearGradient(
            colors = listOf(LiquidGlassTop, LiquidGlassBottom),
            start = Offset(0f, 0f),
            end = Offset(600f, 900f),
          )
        )
        .border(
          width = 1.2.dp,
          brush = Brush.linearGradient(listOf(LiquidGlassBorderTop, LiquidGlassBorderBottom)),
          shape = shape,
        ),
  ) {
    // Subtle specular top-edge sheen
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(28.dp)
          .background(Brush.verticalGradient(listOf(LiquidGlassSheen, Color.Transparent))),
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
  isGold: Boolean = false,
  isDanger: Boolean = false,
  isSuccess: Boolean = false,
  testTag: String? = null,
) {
  val colors =
    when {
      !enabled -> listOf(TextMuted.copy(alpha = 0.4f), TextMuted.copy(alpha = 0.4f))
      isGold -> listOf(GoldAccent, GoldDeep)
      isDanger -> listOf(DangerBright, Color(0xFFB91C1C))
      isSuccess -> listOf(SuccessBright, SuccessGreen)
      else -> listOf(SkyBright, SkyPrimary, NavyMid)
    }
  val shape = RoundedCornerShape(16.dp)
  val interactionSource = remember { MutableInteractionSource() }
  Box(
    modifier =
      modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .fillMaxWidth()
        .height(50.dp)
        .shadow(
          elevation = if (enabled) 8.dp else 0.dp,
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
          enabled = enabled,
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
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge.copy(color = SurfaceWhite, fontSize = 15.sp),
    )
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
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
      Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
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
        Text(actionLabel, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = OceanBlue)
      }
    }
  }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
  val key = status.lowercase().trim()
  val (bg, fg, label) =
    when (key) {
      "pending", "processing" -> Triple(GoldSoftBg, GoldTextDark, "Pending")
      "approved", "confirmed", "success", "paid", "completed" -> Triple(SuccessSoft, SuccessGreen, "Approved")
      "rejected", "cancelled", "failed", "refunded" -> Triple(DangerSoft, DangerRed, "Rejected")
      else -> Triple(IceBlue, OceanBlue, status.replaceFirstChar { it.uppercase() })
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
    if (icon != null) {
      Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
    }
    Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
  }
}

@Composable
fun BackendStatusChip(mode: BackendMode, modifier: Modifier = Modifier) {
  val isLive = mode == BackendMode.SUPABASE_LIVE
  val bg = if (isLive) SuccessSoft else GoldSoftBg
  val fg = if (isLive) SuccessGreen else GoldTextDark
  val text = stringResource(if (isLive) R.string.supabase_connected_badge else R.string.preview_badge)
  Row(
    modifier = modifier.clip(RoundedCornerShape(20.dp)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
    Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg)
  }
}

@Composable
fun SubtleAdminFooter(
  backendMode: BackendMode,
  onOpenAdmin: () -> Unit,
  modifier: Modifier = Modifier,
) {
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
          .background(SurfaceWhite.copy(alpha = 0.72f))
          .border(1.dp, BorderSoft, RoundedCornerShape(20.dp))
          .clickable(role = Role.Button, onClick = onOpenAdmin)
          .padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.AdminPanelSettings,
        contentDescription = stringResource(R.string.cd_admin_panel),
        tint = OceanBlue,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = stringResource(R.string.admin_footer_label),
        style = MaterialTheme.typography.labelMedium,
        color = OceanBlue,
      )
    }
  }
}

@Composable
fun SupportFab(onClick: () -> Unit, modifier: Modifier = Modifier) {
  val cd = stringResource(R.string.cd_support)
  Surface(
    modifier =
      modifier
        .testTag("support_fab")
        .size(52.dp)
        .shadow(8.dp, CircleShape, spotColor = SuccessGreen.copy(alpha = 0.45f)),
    shape = CircleShape,
    color = Color.Transparent,
    border = BorderStroke(3.dp, SurfaceWhite),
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
            ambientColor = SkyPrimary.copy(alpha = 0.22f),
            spotColor = NavyDeep.copy(alpha = 0.22f),
          )
          .clip(dockShape)
          .background(Brush.verticalGradient(listOf(LiquidNavTop, LiquidNavBottom)))
          .border(
            width = 1.25.dp,
            brush = Brush.verticalGradient(listOf(LiquidGlassBorderTop, LiquidGlassBorderBottom)),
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
            // Reserve center gap; floating button is rendered above Surface so it is never clipped.
            Column(
              modifier = Modifier.weight(1f).padding(vertical = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Bottom,
            ) {
              Spacer(Modifier.height(30.dp))
              Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (scratchSelected) OceanBlue else TextMuted,
              )
            }
          } else {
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
                modifier =
                  Modifier.width(40.dp)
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
                  tint = if (selected) SurfaceWhite else TextMuted,
                  modifier = Modifier.size(20.dp),
                )
              }
              Text(
                text = stringResource(tab.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) OceanBlue else TextMuted,
              )
            }
          }
        }
      }
    }

    // Floating Scratch Card button rendered outside Surface so top edge, gradient, border, and clicks are intact.
    Box(
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset(y = (-16).dp)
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
          .border(
            width = 3.dp,
            color = SurfaceWhite,
            shape = CircleShape,
          )
          .clickable(role = Role.Tab) { onNavigate(CoimaxTab.SCRATCH.route) },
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
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
        .background(Brush.linearGradient(listOf(NavyDeep, Sapphire, SkyBright))),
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
