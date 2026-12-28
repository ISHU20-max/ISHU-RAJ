package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import kotlin.math.abs
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScratchScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
  onClaimScratch: (onWon: (Int) -> Unit, onFail: () -> Unit) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val cardsLeft = state.availableScratchCards

  val activePath = remember { Path() }
  val coveredCells = remember { mutableSetOf<Int>() }
  var lastPoint by remember { mutableStateOf<Offset?>(null) }
  var drawTick by remember { mutableIntStateOf(0) }
  var cardSize by remember { mutableStateOf(IntSize(1, 1)) }
  var isDragging by remember { mutableStateOf(false) }
  var touchPoint by remember { mutableStateOf(Offset.Unspecified) }
  var lastHapticTime by remember { mutableLongStateOf(0L) }

  var revealed by remember { mutableStateOf(false) }
  var lastWon by remember { mutableIntStateOf(0) }

  // Target squish values driven by touch, smoothly interpolated via spring physics
  var targetScaleX by remember { mutableFloatStateOf(1f) }
  var targetScaleY by remember { mutableFloatStateOf(1f) }
  var targetRotX by remember { mutableFloatStateOf(0f) }
  var targetRotY by remember { mutableFloatStateOf(0f) }
  var targetDriftX by remember { mutableFloatStateOf(0f) }
  var targetDriftY by remember { mutableFloatStateOf(0f) }

  val squishSpec = if (isDragging) {
    spring<Float>(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
  } else {
    spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
  }

  val scaleX by animateFloatAsState(targetValue = targetScaleX, animationSpec = squishSpec, label = "scratch_sx")
  val scaleY by animateFloatAsState(targetValue = targetScaleY, animationSpec = squishSpec, label = "scratch_sy")
  val rotX by animateFloatAsState(targetValue = targetRotX, animationSpec = squishSpec, label = "scratch_rx")
  val rotY by animateFloatAsState(targetValue = targetRotY, animationSpec = squishSpec, label = "scratch_ry")
  val driftX by animateFloatAsState(targetValue = targetDriftX, animationSpec = squishSpec, label = "scratch_dx")
  val driftY by animateFloatAsState(targetValue = targetDriftY, animationSpec = squishSpec, label = "scratch_dy")
  val glowAlpha by animateFloatAsState(
    targetValue = if (isDragging) 1f else 0f,
    animationSpec = tween(if (isDragging) 90 else 220),
    label = "scratch_glow",
  )

  val foilAlpha = remember { Animatable(1f) }
  val prizeScale = remember { Animatable(1f) }

  fun releaseSquish() {
    isDragging = false
    targetScaleX = 1f
    targetScaleY = 1f
    targetRotX = 0f
    targetRotY = 0f
    targetDriftX = 0f
    targetDriftY = 0f
  }

  fun resetScratchSurface() {
    activePath.reset()
    coveredCells.clear()
    lastPoint = null
    drawTick++
    revealed = false
    lastWon = 0
    touchPoint = Offset.Unspecified
    releaseSquish()
    scope.launch { foilAlpha.snapTo(1f) }
    scope.launch { prizeScale.snapTo(1f) }
  }

  fun bouncePrizePop(peak: Float = 1.1f) {
    scope.launch {
      prizeScale.animateTo(
        targetValue = peak,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
      )
      prizeScale.animateTo(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      )
    }
  }

  fun triggerReveal() {
    if (revealed) return
    revealed = true
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    releaseSquish()
    scope.launch { foilAlpha.animateTo(0f, tween(380)) }
    scope.launch {
      prizeScale.snapTo(0.86f)
      bouncePrizePop(1.09f)
    }
    onClaimScratch(
      { won ->
        lastWon = won
        bouncePrizePop(1.13f)
      },
      { resetScratchSurface() },
    )
  }

  fun updateSquishAt(pos: Offset, delta: Offset) {
    val w = cardSize.width.coerceAtLeast(1).toFloat()
    val h = cardSize.height.coerceAtLeast(1).toFloat()
    val nx = ((pos.x / w) - 0.5f).coerceIn(-0.5f, 0.5f) * 2f
    val ny = ((pos.y / h) - 0.5f).coerceIn(-0.5f, 0.5f) * 2f

    // Directional squash-and-stretch like soft foam / liquid glass cushion
    val dragBias = ((abs(delta.x) - abs(delta.y)) / 48f).coerceIn(-0.035f, 0.035f)
    targetScaleX = (0.962f + dragBias).coerceIn(0.92f, 1.015f)
    targetScaleY = (0.962f - dragBias).coerceIn(0.92f, 1.015f)
    targetRotY = nx * 7.5f
    targetRotX = -ny * 7.5f
    targetDriftX = nx * 10f
    targetDriftY = ny * 8f
  }

  fun maybeHaptic(minIntervalMs: Long = 65L) {
    val now = System.currentTimeMillis()
    if (now - lastHapticTime > minIntervalMs) {
      lastHapticTime = now
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  fun markCoverage(pos: Offset) {
    val w = cardSize.width.coerceAtLeast(1).toFloat()
    val h = cardSize.height.coerceAtLeast(1).toFloat()
    val cols = 8
    val rows = 5
    val c = ((pos.x / w) * cols).toInt().coerceIn(0, cols - 1)
    val r = ((pos.y / h) * rows).toInt().coerceIn(0, rows - 1)
    coveredCells.add(r * cols + c)
    if (coveredCells.size >= 14 && !revealed) {
      triggerReveal()
    }
  }

  LaunchedEffect(cardsLeft) {
    if (cardsLeft > 0 && revealed && lastWon == 0) {
      resetScratchSurface()
    }
  }

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      item {
        SectionHeader(title = "Scratch Card", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(12.dp))
      }
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 24.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Available cards: $cardsLeft",
              style = MaterialTheme.typography.titleMedium,
              color = glass.titleText,
            )

            Box(
              modifier = Modifier
                .testTag("scratch_card_area")
                .width(276.dp)
                .height(160.dp)
                .onSizeChanged { cardSize = it }
                .graphicsLayer {
                  this.scaleX = scaleX
                  this.scaleY = scaleY
                  rotationX = rotX
                  rotationY = rotY
                  translationX = driftX
                  translationY = driftY
                  cameraDistance = 12f * density
                }
                .shadow(
                  elevation = if (isDragging) 16.dp else 10.dp,
                  shape = RoundedCornerShape(22.dp),
                  spotColor = glass.accentPrimary.copy(alpha = 0.30f),
                )
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(glass.chipBg, glass.accentGlow.copy(alpha = if (glass.isDark) 0.35f else 0.72f)))),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                  this.scaleX = prizeScale.value
                  this.scaleY = prizeScale.value
                },
              ) {
                Text(
                  text = if (lastWon > 0) "+₹$lastWon" else if (revealed && cardsLeft > 0) "..." else if (cardsLeft > 0) "?" else "₹0",
                  style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (lastWon > 0 || cardsLeft > 0) SuccessGreen else glass.mutedText,
                )
                Text(
                  text = if (lastWon > 0) "Credited to balance" else if (revealed && cardsLeft > 0) "Revealing prize..." else if (cardsLeft > 0) "Scratch to reveal" else "Come back tomorrow",
                  style = MaterialTheme.typography.bodySmall,
                  color = glass.accentText,
                )
              }

              if (cardsLeft > 0 && foilAlpha.value > 0.01f) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                      alpha = foilAlpha.value
                      compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .pointerInput(cardsLeft) {
                      detectDragGestures(
                        onDragStart = { start ->
                          if (revealed) return@detectDragGestures
                          isDragging = true
                          touchPoint = start
                          lastPoint = start
                          activePath.moveTo(start.x, start.y)
                          activePath.lineTo(start.x + 0.5f, start.y + 0.5f)
                          drawTick++
                          updateSquishAt(start, Offset.Zero)
                          markCoverage(start)
                          maybeHaptic(70L)
                        },
                        onDrag = { change, dragAmount ->
                          change.consume()
                          if (revealed) return@detectDragGestures
                          val pos = change.position
                          touchPoint = pos
                          val prev = lastPoint
                          if (prev != null) {
                            val mid = Offset((prev.x + pos.x) * 0.5f, (prev.y + pos.y) * 0.5f)
                            activePath.lineTo(mid.x, mid.y)
                          } else {
                            activePath.moveTo(pos.x, pos.y)
                          }
                          activePath.lineTo(pos.x, pos.y)
                          lastPoint = pos
                          drawTick++
                          updateSquishAt(pos, dragAmount)
                          markCoverage(pos)
                          maybeHaptic(65L)
                        },
                        onDragEnd = {
                          lastPoint = null
                          releaseSquish()
                        },
                        onDragCancel = {
                          lastPoint = null
                          releaseSquish()
                        },
                      )
                    },
                  contentAlignment = Alignment.Center,
                ) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_EXPRESSION")
                    drawTick
                    drawRect(
                      brush = Brush.linearGradient(
                        listOf(glass.accentPrimary, glass.accentDeep, glass.accentPrimary.copy(alpha = 0.92f)),
                      ),
                    )
                    // Subtle metallic sheen across the scratch foil
                    drawRect(
                      brush = Brush.linearGradient(
                        colors = listOf(
                          Color.Transparent,
                          SurfaceWhite.copy(alpha = 0.16f),
                          Color.Transparent,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.9f, size.height),
                      ),
                    )
                    // Continuous rounded stroke erases cleanly without dotted gaps
                    drawPath(
                      path = activePath,
                      color = Color.Transparent,
                      style = Stroke(
                        width = 82f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                      ),
                      blendMode = BlendMode.Clear,
                    )
                    // Soft cushion glow that follows the user's finger while dragging
                    if (glowAlpha > 0.02f && touchPoint != Offset.Unspecified) {
                      drawCircle(
                        brush = Brush.radialGradient(
                          colors = listOf(
                            SurfaceWhite.copy(alpha = 0.24f * glowAlpha),
                            Color.Transparent,
                          ),
                          center = touchPoint,
                          radius = 96f,
                        ),
                        radius = 96f,
                        center = touchPoint,
                      )
                    }
                  }
                  if (coveredCells.size < 4 && !revealed) {
                    Text(
                      text = "Scratch Here",
                      style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                      color = SurfaceWhite,
                    )
                  }
                }
              }
            }

            Text(
              text = when {
                lastWon > 0 -> "Congratulations! You won ₹$lastWon!"
                cardsLeft > 0 -> "Drag your finger across the card to reveal your prize."
                else -> "No scratch cards left today. Buy a plan to unlock a bonus card."
              },
              style = MaterialTheme.typography.bodyMedium,
              color = if (lastWon > 0) (if (glass.isDark) SuccessBright else SuccessGreen) else glass.mutedText,
              textAlign = TextAlign.Center,
            )

            if (cardsLeft > 0 && revealed) {
              GradientButton(
                text = "Next Scratch Card ($cardsLeft left)",
                isSuccess = true,
                onClick = { resetScratchSurface() },
                testTag = "next_scratch_button",
              )
            } else if (cardsLeft > 0 && !revealed) {
              GradientButton(
                text = "Quick Reveal",
                isSuccess = true,
                onClick = { triggerReveal() },
                testTag = "quick_reveal_button",
              )
            }
          }
        }
      }
    }
  }
}
