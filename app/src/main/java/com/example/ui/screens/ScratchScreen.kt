package com.example.ui.screens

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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.IceBlue
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScratchScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
  onClaimScratch: (onWon: (Int) -> Unit, onFail: () -> Unit) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val cardsLeft = state.availableScratchCards
  val nextReward = state.nextScratchReward
  val strokes = remember { mutableStateListOf<Offset>() }
  var revealed by remember { mutableStateOf(false) }
  var lastWon by remember { mutableIntStateOf(0) }

  LaunchedEffect(cardsLeft) {
    if (cardsLeft > 0 && revealed && lastWon == 0) {
      strokes.clear()
      revealed = false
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
            Text(text = "Available cards: $cardsLeft", style = MaterialTheme.typography.titleMedium, color = NavyMid)

            Box(
              modifier = Modifier.testTag("scratch_card_area").width(276.dp).height(160.dp)
                .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = SkyPrimary.copy(alpha = 0.25f))
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(IceBlue, CyanGlow))),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = if (lastWon > 0) "+₹$lastWon" else if (cardsLeft > 0) "+₹$nextReward" else "₹0",
                  style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = if (lastWon > 0 || cardsLeft > 0) SuccessGreen else TextMuted,
                )
                Text(
                  text = if (lastWon > 0) "Credited to balance" else if (cardsLeft > 0) "Scratch reward" else "Come back tomorrow",
                  style = MaterialTheme.typography.bodySmall,
                  color = OceanBlue,
                )
              }

              if (cardsLeft > 0 && !revealed) {
                Box(
                  modifier = Modifier.fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .pointerInput(cardsLeft) {
                      detectDragGestures { change, _ ->
                        change.consume()
                        strokes.add(change.position)
                        if (strokes.size > 28 && !revealed) {
                          revealed = true
                          onClaimScratch(
                            { won -> lastWon = won },
                            { revealed = false; strokes.clear() },
                          )
                        }
                      }
                    },
                  contentAlignment = Alignment.Center,
                ) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(brush = Brush.linearGradient(listOf(OceanBlue, NavyMid)))
                    strokes.forEach { pt ->
                      drawCircle(color = Color.Transparent, radius = 34f, center = pt, blendMode = BlendMode.Clear)
                    }
                  }
                  if (strokes.size < 10) {
                    Text("Scratch Here", style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), color = SurfaceWhite)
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
              color = if (lastWon > 0) SuccessGreen else TextMuted,
              textAlign = TextAlign.Center,
            )

            if (cardsLeft > 0 && revealed) {
              GradientButton(
                text = "Next Scratch Card ($cardsLeft left)",
                isSuccess = true,
                onClick = { strokes.clear(); revealed = false; lastWon = 0 },
                testTag = "next_scratch_button",
              )
            } else if (cardsLeft > 0 && !revealed) {
              GradientButton(
                text = "Quick Reveal",
                isSuccess = true,
                onClick = {
                  revealed = true
                  onClaimScratch({ won -> lastWon = won }, { revealed = false; strokes.clear() })
                },
                testTag = "quick_reveal_button",
              )
            }
          }
        }
      }
    }
  }
}
