package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SurfaceWhite

/** Glowing breathing dot for live market, unread badge, and active plans. */
@Composable
fun AnimatedPulseDot(
  color: Color = SuccessBright,
  size: Dp = 8.dp,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "pulse_dot")
  val scale by transition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.9f,
    animationSpec = infiniteRepeatable(
      animation = tween(1150, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse_scale",
  )
  val ringAlpha by transition.animateFloat(
    initialValue = 0.65f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1150, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse_alpha",
  )
  Box(modifier = modifier.size(size * 2f), contentAlignment = Alignment.Center) {
    Box(
      modifier = Modifier
        .size(size)
        .scale(scale)
        .alpha(ringAlpha)
        .clip(CircleShape)
        .background(color),
    )
    Box(
      modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .background(color),
    )
  }
}

/** Smooth 3-dot bouncing loader for splash, buttons, and async states. */
@Composable
fun AnimatedDotsLoader(
  color: Color = SurfaceWhite,
  dotSize: Dp = 7.dp,
  spacing: Dp = 5.dp,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "dots_loader")
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(spacing),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(3) { index ->
      val offsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
          animation = tween(420, delayMillis = index * 120, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_y_$index",
      )
      val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
          animation = tween(420, delayMillis = index * 120, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_a_$index",
      )
      Box(
        modifier = Modifier
          .offset(y = offsetY.dp)
          .size(dotSize)
          .alpha(alpha)
          .clip(CircleShape)
          .background(color),
      )
    }
  }
}

/** Translucent liquid shimmer bar for loading placeholders. */
@Composable
fun LiquidShimmerBar(
  modifier: Modifier = Modifier,
  height: Dp = 14.dp,
  cornerRadius: Dp = 8.dp,
) {
  val glass = LocalCoimaxGlass.current
  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = -1f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "shimmer_shift",
  )
  val base = if (glass.isDark) Color(0xFF1A3256) else Color(0xFFD7E9FA)
  val highlight = if (glass.isDark) Color(0xFF2B4F82) else Color(0xFFF3F9FF)
  Box(
    modifier = modifier
      .height(height)
      .clip(RoundedCornerShape(cornerRadius))
      .background(
        Brush.horizontalGradient(
          colorStops = arrayOf(
            0f to base,
            ((shift).coerceIn(0f, 1f)) to highlight,
            1f to base,
          )
        )
      ),
  )
}

/** Animated easing gradient progress bar (plans, countdowns, goals). */
@Composable
fun AnimatedGradientProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
  height: Dp = 8.dp,
  startColor: Color? = null,
  endColor: Color = SuccessBright,
) {
  val glass = LocalCoimaxGlass.current
  val effectiveStart = startColor ?: glass.accentBright
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
    label = "progress_bar",
  )
  val trackColor = if (glass.isDark) glass.subtleBg else glass.chipBg.copy(alpha = 0.85f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(RoundedCornerShape(height))
      .background(trackColor),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth(animatedProgress)
        .fillMaxHeight()
        .clip(RoundedCornerShape(height))
        .background(Brush.horizontalGradient(listOf(effectiveStart, endColor))),
    )
  }
}

/** Spring-driven liquid glass toggle control for Dark Mode & per-feature Auto/Manual switches. */
@Composable
fun AnimatedLiquidSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  activeColor: Color = SkyBright,
  inactiveColor: Color? = null,
  checkedIcon: ImageVector? = null,
  uncheckedIcon: ImageVector? = null,
  testTag: String? = null,
) {
  val glass = LocalCoimaxGlass.current
  val offBg = inactiveColor ?: if (glass.isDark) Color(0xFF1D3557) else Color(0xFFCBD5E1)
  val trackColor by animateColorAsState(
    targetValue = if (checked) activeColor else offBg,
    animationSpec = tween(260),
    label = "switch_track",
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 24.dp else 2.dp,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
    label = "switch_thumb",
  )
  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .minimumInteractiveComponentSize()
      .clickable(
        role = Role.Switch,
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = { onCheckedChange(!checked) },
      ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .width(52.dp)
        .height(30.dp)
        .clip(CircleShape)
        .background(trackColor)
        .border(
          width = 1.dp,
          color = if (checked) glass.accentGlow.copy(alpha = 0.65f) else glass.border,
          shape = CircleShape,
        ),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier = Modifier
          .offset(x = thumbOffset)
          .size(24.dp)
          .clip(CircleShape)
          .background(SurfaceWhite),
        contentAlignment = Alignment.Center,
      ) {
        val icon = if (checked) checkedIcon else uncheckedIcon
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) activeColor else glass.accentPrimary,
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }
  }
}

/** Tactile spring bounce effect on press for buttons, tiles, and icons. */
fun Modifier.bounceScale(
  interactionSource: MutableInteractionSource,
  pressedScale: Float = 0.94f,
): Modifier = composed {
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed) pressedScale else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    label = "bounce_scale",
  )
  this.scale(scale)
}

/** Smooth vertical rolling transition for live numbers (wallet balance, market price, counts). */
@Composable
fun AnimatedCounterText(
  text: String,
  style: TextStyle = MaterialTheme.typography.displaySmall,
  color: Color = LocalCoimaxGlass.current.titleText,
  modifier: Modifier = Modifier,
) {
  AnimatedContent(
    targetState = text,
    transitionSpec = {
      (slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(220))) togetherWith
        (slideOutVertically(tween(180)) { -it / 3 } + fadeOut(tween(180)))
    },
    label = "counter_text",
    modifier = modifier,
  ) { value ->
    Text(text = value, style = style, color = color, maxLines = 1)
  }
}

/** Apple iOS Cupertino-style 12-spoke rotating activity indicator. */
@Composable
fun IosLoadingIndicator(
  modifier: Modifier = Modifier,
  color: Color = LocalCoimaxGlass.current.accentPrimary,
  size: Dp = 24.dp,
  spokeCount: Int = 12,
) {
  val transition = rememberInfiniteTransition(label = "ios_spinner")
  val stepProgress by transition.animateFloat(
    initialValue = 0f,
    targetValue = spokeCount.toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 900, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "ios_spinner_step",
  )
  val activeIndex = stepProgress.toInt() % spokeCount
  Canvas(modifier = modifier.size(size)) {
    val radius = this.size.minDimension / 2f
    val spokeLen = radius * 0.44f
    val spokeWidth = (this.size.minDimension * 0.088f).coerceAtLeast(1.8f)
    val startY = center.y - radius * 0.94f
    for (i in 0 until spokeCount) {
      val angle = i * (360f / spokeCount)
      val dist = ((activeIndex - i) + spokeCount) % spokeCount
      val alpha = (1f - (dist.toFloat() / spokeCount.toFloat()) * 0.82f).coerceIn(0.18f, 1f)
      rotate(degrees = angle, pivot = center) {
        drawLine(
          color = color.copy(alpha = alpha),
          start = Offset(center.x, startY),
          end = Offset(center.x, startY + spokeLen),
          strokeWidth = spokeWidth,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}

/**
 * Displays balance crisply when visible, and applies a frosted Liquid Glass blur mask
 * (with subtle shimmer wave) instead of dots when hidden.
 */
@Composable
fun LiquidGlassBlurBalance(
  balanceText: String,
  hidden: Boolean,
  style: TextStyle = MaterialTheme.typography.displaySmall,
  color: Color = LocalCoimaxGlass.current.titleText,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val blurRadius by animateDpAsState(
    targetValue = if (hidden) 14.dp else 0.dp,
    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
    label = "balance_blur",
  )
  val veilAlpha by animateFloatAsState(
    targetValue = if (hidden) 1f else 0f,
    animationSpec = tween(durationMillis = 280),
    label = "balance_veil",
  )
  val transition = rememberInfiniteTransition(label = "glass_blur_shimmer")
  val shimmerShift by transition.animateFloat(
    initialValue = -0.35f,
    targetValue = 1.35f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "blur_shimmer_shift",
  )
  val supportsNativeBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

  Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
    AnimatedCounterText(
      text = balanceText,
      style = style,
      color = if (hidden && !supportsNativeBlur) color.copy(alpha = 0.08f) else color,
      modifier = if (supportsNativeBlur && blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier,
    )
    if (veilAlpha > 0.01f) {
      val pillShape = RoundedCornerShape(14.dp)
      Box(
        modifier = Modifier
          .matchParentSize()
          .alpha(veilAlpha)
          .clip(pillShape)
          .background(
            Brush.horizontalGradient(
              colorStops = arrayOf(
                0f to (if (glass.isDark) glass.glassTop.copy(alpha = 0.62f) else SurfaceWhite.copy(alpha = 0.56f)),
                shimmerShift.coerceIn(0.05f, 0.95f) to glass.accentGlow.copy(alpha = if (glass.isDark) 0.28f else 0.42f),
                1f to (if (glass.isDark) glass.glassBottom.copy(alpha = 0.66f) else glass.chipBg.copy(alpha = 0.58f)),
              )
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(glass.glassBorderTop, glass.accentGlow.copy(alpha = 0.35f))),
            shape = pillShape,
          ),
      ) {
        if (!supportsNativeBlur) {
          // Soft frosted liquid glass bars fallback for Android 11 and below
          Row(
            modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(18.dp, 26.dp, 14.dp, 30.dp, 20.dp).forEach { w ->
              Box(
                modifier = Modifier
                  .width(w)
                  .height(14.dp)
                  .clip(RoundedCornerShape(7.dp))
                  .background(glass.mutedText.copy(alpha = 0.26f)),
              )
            }
          }
        }
      }
    }
  }
}

/** Animated wallet badge showing golden coins smoothly flowing into the wallet. */
@Composable
fun AnimatedMoneyWalletIcon(
  modifier: Modifier = Modifier,
  size: Dp = 66.dp,
) {
  val glass = LocalCoimaxGlass.current
  val transition = rememberInfiniteTransition(label = "wallet_money_flow")
  val p1 by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "coin_p1",
  )
  val p2 by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, delayMillis = 630, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "coin_p2",
  )
  val p3 by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, delayMillis = 1260, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "coin_p3",
  )
  val walletBob by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wallet_bob",
  )
  val impactBump =
    (if (p1 > 0.78f) sin(((p1 - 0.78f) / 0.22f) * PI).toFloat() else 0f) +
      (if (p2 > 0.78f) sin(((p2 - 0.78f) / 0.22f) * PI).toFloat() else 0f) +
      (if (p3 > 0.78f) sin(((p3 - 0.78f) / 0.22f) * PI).toFloat() else 0f)
  val iconScale = 1f + (impactBump.coerceAtMost(1f) * 0.12f)
  val iconShiftY = impactBump.coerceAtMost(1f) * 2.5f

  Box(
    modifier = modifier
      .size(size)
      .shadow(12.dp, CircleShape, spotColor = glass.accentPrimary.copy(alpha = 0.36f))
      .clip(CircleShape)
      .background(
        Brush.radialGradient(
          listOf(
            if (glass.isDark) glass.chipBg else SurfaceWhite,
            glass.accentGlow.copy(alpha = if (glass.isDark) 0.48f else 0.72f),
          )
        )
      )
      .border(1.4.dp, Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.85f), glass.accentBright.copy(alpha = 0.45f))), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    // Flowing golden coins arcing smoothly down into the wallet slot
    Canvas(modifier = Modifier.matchParentSize()) {
      val w = this.size.width
      val h = this.size.height
      val coins = listOf(
        Triple(p1, 0.30f, 0.085f),
        Triple(p2, 0.50f, 0.098f),
        Triple(p3, 0.70f, 0.082f),
      )
      coins.forEach { (progress, startXFrac, radFrac) ->
        val t = progress.coerceIn(0f, 1f)
        val x = w * (startXFrac + (0.50f - startXFrac) * t)
        val y = h * (0.04f + 0.52f * t * t)
        val fadeIn = (t / 0.18f).coerceIn(0f, 1f)
        val fadeOut = ((1f - t) / 0.18f).coerceIn(0f, 1f)
        val alpha = (fadeIn * fadeOut).coerceIn(0f, 1f)
        val coinR = w * radFrac * (1f - 0.18f * t)
        if (alpha > 0.04f) {
          // Outer golden glow
          drawCircle(
            color = GoldLight.copy(alpha = alpha * 0.45f),
            radius = coinR * 1.45f,
            center = Offset(x, y),
          )
          // Coin body
          drawCircle(
            brush = Brush.radialGradient(listOf(GoldLight, GoldAccent)),
            radius = coinR,
            center = Offset(x, y),
            alpha = alpha,
          )
          // Tiny highlight arc inside coin
          drawCircle(
            color = SurfaceWhite.copy(alpha = alpha * 0.85f),
            radius = coinR * 0.35f,
            center = Offset(x - coinR * 0.25f, y - coinR * 0.25f),
          )
        }
      }
      // Subtle ambient shimmer wave ring around the wallet
      val ringR = w * (0.34f + 0.14f * walletBob)
      val ringAlpha = (1f - walletBob) * 0.22f
      drawCircle(
        color = glass.accentBright.copy(alpha = ringAlpha),
        radius = ringR,
        center = center,
      )
    }

    Icon(
      imageVector = Icons.Filled.AccountBalanceWallet,
      contentDescription = "Wallet",
      tint = if (glass.isDark) glass.accentGlow else glass.accentPrimary,
      modifier = Modifier
        .offset(y = (5f + iconShiftY).dp)
        .scale(iconScale)
        .size(size * 0.44f),
    )
  }
}

/**
 * Figma-inspired 3D Liquid Glass Light/Dark capsule toggle switch with translucent
 * overhanging refractive glass lens knob, glowing sun/moon icon, and inline label.
 */
@Composable
fun LiquidGlassThemeToggle(
  isDark: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  val knobOffset by animateDpAsState(
    targetValue = if (isDark) 58.dp else 0.dp,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
    label = "lg_toggle_knob_x",
  )
  val trackBg by animateColorAsState(
    targetValue = if (isDark) Color(0xFF1A1C22) else Color(0xFFB4B9C2),
    animationSpec = tween(280),
    label = "lg_toggle_track",
  )
  val labelColor by animateColorAsState(
    targetValue = if (isDark) Color(0xFFAEB4BE) else SurfaceWhite,
    animationSpec = tween(240),
    label = "lg_toggle_label",
  )
  val interactionSource = remember { MutableInteractionSource() }

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .minimumInteractiveComponentSize()
      .bounceScale(interactionSource, pressedScale = 0.94f)
      .width(114.dp)
      .height(50.dp)
      .clickable(
        role = Role.Switch,
        interactionSource = interactionSource,
        indication = null,
        onClick = onToggle,
      ),
    contentAlignment = Alignment.CenterStart,
  ) {
    // Inner frosted capsule track
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp)
        .height(36.dp)
        .shadow(
          elevation = if (isDark) 6.dp else 4.dp,
          shape = CircleShape,
          ambientColor = if (isDark) Color.Black.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.5f),
          spotColor = if (isDark) Color.Black.copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.45f),
        )
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF121418), trackBg, Color(0xFF282C35))
            else listOf(Color(0xFF9EA4AE), trackBg, Color(0xFFD5DAE1))
          )
        )
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(
            if (isDark) listOf(Color.White.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.55f))
            else listOf(Color.Black.copy(alpha = 0.10f), Color.White.copy(alpha = 0.75f))
          ),
          shape = CircleShape,
        ),
    ) {
      // Inline "Light" / "Dark" label tucked opposite the glass lens knob
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight()
          .padding(horizontal = 16.dp),
        contentAlignment = if (isDark) Alignment.CenterStart else Alignment.CenterEnd,
      ) {
        AnimatedContent(
          targetState = isDark,
          transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
          label = "lg_toggle_text",
        ) { dark ->
          Text(
            text = if (dark) "Dark" else "Light",
            style = MaterialTheme.typography.labelLarge.copy(
              fontSize = 13.5.sp,
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.2.sp,
            ),
            color = labelColor,
          )
        }
      }
    }

    // Overhanging 3D Liquid Glass Lens Knob
    Box(
      modifier = Modifier
        .offset(x = knobOffset)
        .size(width = 56.dp, height = 48.dp)
        .shadow(
          elevation = if (isDark) 12.dp else 10.dp,
          shape = RoundedCornerShape(26.dp),
          ambientColor = if (isDark) Color.Black.copy(alpha = 0.75f) else Color(0xFF64748B).copy(alpha = 0.35f),
          spotColor = if (isDark) Color.Black.copy(alpha = 0.85f) else Color(0xFF475569).copy(alpha = 0.40f),
        )
        .clip(RoundedCornerShape(26.dp))
        .background(
          Brush.linearGradient(
            if (isDark) listOf(
              Color(0xCC3B4049),
              Color(0xB821252D),
              Color(0xD6353A44),
            ) else listOf(
              Color(0xD8FFFFFF),
              Color(0x9EA8B0BC),
              Color(0xC8F1F5F9),
            ),
            start = Offset(0f, 0f),
            end = Offset(120f, 120f),
          )
        )
        .border(
          width = 1.25.dp,
          brush = Brush.verticalGradient(
            if (isDark) listOf(
              Color.White.copy(alpha = 0.38f),
              Color.White.copy(alpha = 0.08f),
              Color.White.copy(alpha = 0.24f),
            ) else listOf(
              Color.White.copy(alpha = 0.96f),
              Color.White.copy(alpha = 0.30f),
              Color.White.copy(alpha = 0.88f),
            )
          ),
          shape = RoundedCornerShape(26.dp),
        ),
      contentAlignment = Alignment.Center,
    ) {
      // Soft refractive inner capsule highlight + glowing Sun or Crescent Moon
      Canvas(modifier = Modifier.matchParentSize()) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Top refractive crescent sheen
        drawRoundRect(
          brush = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = if (isDark) 0.22f else 0.65f), Color.Transparent)
          ),
          topLeft = Offset(w * 0.14f, h * 0.08f),
          size = Size(w * 0.72f, h * 0.38f),
          cornerRadius = CornerRadius(h * 0.3f, h * 0.3f),
        )

        // Glowing halo behind icon
        drawCircle(
          brush = Brush.radialGradient(
            listOf(
              Color.White.copy(alpha = if (isDark) 0.42f else 0.82f),
              Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = h * 0.38f,
          ),
          radius = h * 0.38f,
          center = Offset(cx, cy),
        )

        if (isDark) {
          // Crisp glowing crescent moon
          val moonR = h * 0.19f
          drawCircle(color = SurfaceWhite, radius = moonR, center = Offset(cx, cy))
          drawCircle(
            color = Color(0xFF282C35),
            radius = moonR * 0.82f,
            center = Offset(cx + moonR * 0.44f, cy - moonR * 0.28f),
          )
        } else {
          // Crisp glowing sun with 8 radial rays
          val sunR = h * 0.115f
          drawCircle(color = SurfaceWhite, radius = sunR, center = Offset(cx, cy))
          val rayIn = sunR * 1.45f
          val rayOut = sunR * 2.05f
          for (i in 0 until 8) {
            val angleRad = i * (PI / 4.0)
            drawLine(
              color = SurfaceWhite,
              start = Offset(cx + (cos(angleRad) * rayIn).toFloat(), cy + (sin(angleRad) * rayIn).toFloat()),
              end = Offset(cx + (cos(angleRad) * rayOut).toFloat(), cy + (sin(angleRad) * rayOut).toFloat()),
              strokeWidth = 2.6f,
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }
  }
}

