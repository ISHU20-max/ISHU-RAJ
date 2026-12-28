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
            colors = listOf(glass.accentBright.copy(alpha = (if (glass.isDark) 0.24f else 0.30f) * a), glass.accentBright.copy(alpha = 0f)),
            center = Offset(size.width * 0.90f, size.height * 0.14f),
            radius = size.width * 0.62f,
          ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.90f, size.height * 0.14f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glass.accentGlow.copy(alpha = (if (glass.isDark) 0.16f else 0.24f) * a), glass.accentGlow.copy(alpha = 0f)),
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
              glass.headerEnd.copy(alpha = (if (glass.isDark) 0.42f else 0.12f) * a),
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
        .background(if (glass.isDark) glass.chipBg else SurfaceWhite)
        .border(1.5.dp, if (glass.isDark) glass.accentBright.copy(alpha = 0.55f) else SurfaceWhite.copy(alpha = 0.85f), CircleShape),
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
      brush = Brush.linearGradient(listOf(glass.accentGlow, glass.accentPrimary)),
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
  val surface = glass.uiSurfaceStyle
  val isClay = surface == com.example.ui.theme.UiStyleCatalog.SURFACE_CLAYMORPHISM
  val isNeo = surface == com.example.ui.theme.UiStyleCatalog.SURFACE_NEOMORPHISM
  val isMin = surface == com.example.ui.theme.UiStyleCatalog.SURFACE_MINIMALISM
  val isGlassMorph = surface == com.example.ui.theme.UiStyleCatalog.SURFACE_GLASSMORPHISM
  val isLiquid = !isClay && !isNeo && !isMin && !isGlassMorph

  val effectiveRadius = when {
    isClay -> (cornerRadius + 6.dp).coerceAtMost(32.dp)
    isMin -> (cornerRadius - 6.dp).coerceAtLeast(10.dp)
    else -> cornerRadius
  }
  val shape = RoundedCornerShape(effectiveRadius)

  val bgBrush = when {
    isMin -> Brush.verticalGradient(
      if (glass.isDark) listOf(Color(0xFF12161E), Color(0xFF12161E))
      else listOf(SurfaceWhite, SurfaceWhite)
    )
    isNeo -> Brush.linearGradient(
      if (glass.isDark) listOf(Color(0xFF202632), Color(0xFF171B24))
      else listOf(Color(0xFFF1F5FA), Color(0xFFE3E9F2)),
      start = Offset(0f, 0f),
      end = Offset(700f, 900f),
    )
    isClay -> Brush.linearGradient(
      if (glass.isDark) listOf(
        androidx.compose.ui.graphics.lerp(Color(0xFF232C3C), glass.accentDeep, 0.35f),
        androidx.compose.ui.graphics.lerp(Color(0xFF171D29), glass.accentDeep, 0.28f),
      ) else listOf(
        SurfaceWhite,
        androidx.compose.ui.graphics.lerp(SurfaceWhite, glass.chipBg, 0.72f),
      ),
      start = Offset(0f, 0f),
      end = Offset(600f, 800f),
    )
    isGlassMorph -> Brush.linearGradient(
      colors = listOf(
        glass.glassTop.copy(alpha = if (glass.isDark) 0.56f else 0.72f),
        glass.glassBottom.copy(alpha = if (glass.isDark) 0.42f else 0.58f),
      ),
      start = Offset(0f, 0f),
      end = Offset(600f, 900f),
    )
    else -> Brush.linearGradient(
      colors = listOf(glass.glassTop, glass.glassBottom),
      start = Offset(0f, 0f),
      end = Offset(600f, 900f),
    )
  }

  val borderBrush = when {
    isMin -> Brush.verticalGradient(listOf(glass.divider, glass.divider))
    isNeo -> Brush.linearGradient(
      if (glass.isDark) listOf(Color.White.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.48f))
      else listOf(SurfaceWhite, Color(0xFFCBD5E1).copy(alpha = 0.65f))
    )
    isClay -> Brush.verticalGradient(
      if (glass.isDark) listOf(Color.White.copy(alpha = 0.22f), glass.accentDeep.copy(alpha = 0.55f))
      else listOf(SurfaceWhite, glass.accentPrimary.copy(alpha = 0.16f))
    )
    isGlassMorph -> Brush.linearGradient(
      listOf(Color.White.copy(alpha = if (glass.isDark) 0.34f else 0.90f), glass.accentBright.copy(alpha = 0.22f))
    )
    else -> Brush.linearGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
  }

  val elev = when {
    isMin -> 0.dp
    isClay -> if (glass.isDark) 18.dp else 20.dp
    isNeo -> if (glass.isDark) 10.dp else 12.dp
    isGlassMorph -> if (glass.isDark) 8.dp else 10.dp
    else -> if (glass.isDark) 12.dp else 16.dp
  }

  Box(
    modifier =
      modifier
        .shadow(
          elevation = elev,
          shape = shape,
          ambientColor = when {
            isClay -> glass.accentPrimary.copy(alpha = if (glass.isDark) 0.32f else 0.24f)
            isNeo -> if (glass.isDark) Color.Black.copy(alpha = 0.65f) else Color(0xFF94A3B8).copy(alpha = 0.32f)
            else -> if (glass.isDark) glass.accentGlow.copy(alpha = 0.16f) else glass.accentPrimary.copy(alpha = 0.16f)
          },
          spotColor = when {
            isClay -> glass.accentDeep.copy(alpha = if (glass.isDark) 0.65f else 0.28f)
            isNeo -> if (glass.isDark) Color.Black.copy(alpha = 0.72f) else Color(0xFF64748B).copy(alpha = 0.30f)
            else -> glass.accentDeep.copy(alpha = if (glass.isDark) 0.48f else 0.16f)
          },
        )
        .clip(shape)
        .background(bgBrush)
        .border(
          width = when {
            isClay -> 2.dp
            isNeo -> 1.6.dp
            isMin -> 1.dp
            else -> 1.25.dp
          },
          brush = borderBrush,
          shape = shape,
        ),
  ) {
    if (isLiquid || isGlassMorph || isClay) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(if (isClay) 36.dp else 30.dp)
            .background(
              Brush.verticalGradient(
                listOf(
                  if (isClay) SurfaceWhite.copy(alpha = if (glass.isDark) 0.14f else 0.78f)
                  else glass.glassSheen,
                  Color.Transparent,
                )
              )
            ),
      )
    }
    if (isLiquid) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(14.dp)
          .background(Brush.verticalGradient(listOf(Color.Transparent, glass.accentGlow.copy(alpha = if (glass.isDark) 0.08f else 0.10f)))),
      )
    }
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
  isBuyButton: Boolean = false,
  testTag: String? = null,
) {
  val glass = LocalCoimaxGlass.current
  val btnStyle = glass.buttonStyle
  val isClay = btnStyle == com.example.ui.theme.UiStyleCatalog.BUTTON_CLAY_3D
  val isNeonRim = btnStyle == com.example.ui.theme.UiStyleCatalog.BUTTON_NEON_RIM
  val isNeumorph = btnStyle == com.example.ui.theme.UiStyleCatalog.BUTTON_NEUMORPH
  val isFlat = btnStyle == com.example.ui.theme.UiStyleCatalog.BUTTON_MINIMAL_FLAT

  val colors =
    when {
      !enabled && !isLoading -> listOf(TextMuted.copy(alpha = 0.4f), TextMuted.copy(alpha = 0.4f))
      isBuyButton -> listOf(glass.buyBtnStart, glass.buyBtnEnd)
      isGold -> listOf(GoldAccent, GoldDeep)
      isDanger -> listOf(DangerBright, Color(0xFFB91C1C))
      isSuccess -> listOf(SuccessBright, SuccessGreen)
      else -> listOf(glass.accentBright, glass.accentPrimary, glass.accentDeep)
    }
  val primaryTone = colors.first()
  val active = enabled || isLoading
  val bgBrush = when {
    !active -> Brush.linearGradient(colors)
    isNeonRim -> Brush.verticalGradient(listOf(Color(0xE8131A26), Color(0xF00B0F17)))
    isFlat -> Brush.linearGradient(listOf(colors.last(), colors.last()))
    isNeumorph -> Brush.linearGradient(
      if (glass.isDark) listOf(Color(0xFF252D3B), Color(0xFF1A202B))
      else listOf(Color(0xFFF3F6FB), Color(0xFFE1E8F2))
    )
    else -> Brush.linearGradient(colors)
  }
  val textColor =
    when {
      !active -> SurfaceWhite
      isNeonRim -> if (isBuyButton) glass.buyBtnStart else primaryTone
      isNeumorph -> if (isBuyButton) glass.buyBtnEnd else if (isDanger) DangerRed else if (isSuccess) SuccessGreen else if (isGold) GoldDeep else glass.accentText
      isBuyButton -> glass.buyBtnText
      else -> SurfaceWhite
    }
  val borderBrush = when {
    !active -> Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.15f), Color.Transparent))
    isNeonRim -> Brush.horizontalGradient(listOf(primaryTone, colors.last(), primaryTone))
    isNeumorph -> Brush.linearGradient(
      if (glass.isDark) listOf(Color.White.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.55f))
      else listOf(SurfaceWhite, Color(0xFFCBD5E1))
    )
    isClay -> Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.85f), colors.last().copy(alpha = 0.35f)))
    isFlat -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    else -> Brush.verticalGradient(listOf(if (isBuyButton) glass.buyBtnBorder else SurfaceWhite.copy(alpha = 0.58f), Color.Transparent))
  }
  val shape = when {
    isClay -> RoundedCornerShape(26.dp)
    isFlat -> RoundedCornerShape(12.dp)
    isNeumorph -> RoundedCornerShape(18.dp)
    else -> RoundedCornerShape(16.dp)
  }
  val elev = when {
    !active || isFlat -> 0.dp
    isClay -> 14.dp
    isNeonRim -> 10.dp
    isNeumorph -> 8.dp
    else -> 8.dp
  }
  val interactionSource = remember { MutableInteractionSource() }
  Box(
    modifier =
      modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .bounceScale(interactionSource, pressedScale = 0.96f)
        .fillMaxWidth()
        .height(50.dp)
        .shadow(
          elevation = elev,
          shape = shape,
          spotColor = primaryTone.copy(alpha = if (isClay || isNeonRim) 0.52f else 0.38f),
        )
        .clip(shape)
        .background(bgBrush)
        .border(
          width = if (isNeonRim || isClay || isNeumorph) 1.6.dp else if (isBuyButton) 1.2.dp else 1.dp,
          brush = borderBrush,
          shape = shape,
        )
        .clickable(
          enabled = enabled && !isLoading,
          role = Role.Button,
          interactionSource = interactionSource,
          indication = ripple(color = textColor),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (!isFlat && !isNeonRim && !isNeumorph) {
      Box(
        modifier =
          Modifier.align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(if (isClay) 26.dp else 22.dp)
            .background(
              Brush.verticalGradient(
                listOf(SurfaceWhite.copy(alpha = if (isClay) 0.42f else 0.24f), Color.Transparent)
              )
            ),
      )
    }
    if (isLoading) {
      IosLoadingIndicator(color = textColor, size = 22.dp)
    } else {
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
          color = textColor,
          fontSize = 15.sp,
          fontWeight = FontWeight.ExtraBold,
        ),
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
            .background(glass.accentBright)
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
  StyledCoimaxBottomNav(
    styleKey = glass.navBarStyle,
    currentRoute = currentRoute,
    onNavigate = onNavigate,
    modifier = modifier,
  )
}

@Composable
fun GradientOceanHeader(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val headerGradient = Brush.linearGradient(listOf(glass.headerStart, glass.headerMid, glass.headerEnd))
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
            colors = listOf(glass.accentGlow.copy(alpha = 0.36f), Color.Transparent),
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
