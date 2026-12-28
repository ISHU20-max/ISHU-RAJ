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
import com.example.ui.theme.CyanGlow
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
  startColor: Color = SkyBright,
  endColor: Color = SuccessBright,
) {
  val glass = LocalCoimaxGlass.current
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
    label = "progress_bar",
  )
  val trackColor = if (glass.isDark) Color(0xFF1A3358) else Color(0xFFDCECFB)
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
        .background(Brush.horizontalGradient(listOf(startColor, endColor))),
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
          color = if (checked) CyanGlow.copy(alpha = 0.65f) else glass.border,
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
            tint = if (checked) activeColor else SkyPrimary,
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
