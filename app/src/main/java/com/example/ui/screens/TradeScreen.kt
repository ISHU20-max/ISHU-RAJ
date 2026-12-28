package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedPulseDot
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.bounceScale
import com.example.ui.theme.DangerBright
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DangerSoftDark
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SurfaceWhite
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
  onTrade: (Boolean, Int) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val user = state.user
  val price = state.currentPrice
  var candles by remember { mutableStateOf(false) }
  var qtyText by remember { mutableStateOf("1") }
  var investText by remember { mutableStateOf("") }
  val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 0
  val pnl = state.totalPnL

  val series = if (state.priceHistory.size >= 2) state.priceHistory else listOf(price, price)
  val firstPrice = series.first().coerceAtLeast(0.01)
  val changePct = ((price - firstPrice) / firstPrice) * 100.0
  val isUp = changePct >= 0.0
  val highPrice = series.maxOrNull() ?: price
  val lowPrice = series.minOrNull() ?: price

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
    ) {
      item {
        SectionHeader(title = "Market", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(6.dp))
      }
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            // Clean Market Status Header (zero admin/control terminology)
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (glass.isDark) SuccessSoftDark else SuccessSoft)
                  .padding(horizontal = 10.dp, vertical = 5.dp),
              ) {
                AnimatedPulseDot(color = if (glass.isDark) SuccessBright else SuccessGreen, size = 6.dp)
                Text(
                  text = "LIVE MARKET",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp),
                  color = if (glass.isDark) SuccessBright else SuccessGreen,
                )
              }

              val changeBg =
                if (isUp) (if (glass.isDark) SuccessSoftDark else SuccessSoft)
                else (if (glass.isDark) DangerSoftDark else DangerSoft)
              val changeFg =
                if (isUp) (if (glass.isDark) SuccessBright else SuccessGreen)
                else (if (glass.isDark) DangerBright else DangerRed)

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                  .clip(RoundedCornerShape(12.dp))
                  .background(changeBg)
                  .padding(horizontal = 10.dp, vertical = 5.dp),
              ) {
                Icon(
                  imageVector = if (isUp) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                  contentDescription = null,
                  tint = changeFg,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "${if (isUp) "+" else "−"}${"%.2f".format(abs(changePct))}%",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = changeFg,
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Text(
              text = "CMX / INR Index",
              style = MaterialTheme.typography.labelMedium,
              color = glass.mutedText,
            )
            AnimatedCounterText(
              text = "₹${CoimaxFormat.price(price)}",
              style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
              color = glass.titleText,
            )

            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(glass.subtleBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              MiniMarketStat("24h High", "₹${CoimaxFormat.price(highPrice)}", if (glass.isDark) SuccessBright else SuccessGreen)
              MiniMarketStat("24h Low", "₹${CoimaxFormat.price(lowPrice)}", if (glass.isDark) DangerBright else DangerRed)
              MiniMarketStat("Open", "₹${CoimaxFormat.price(firstPrice)}", glass.titleText)
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              SegButton("Line", !candles, Modifier.weight(1f).testTag("chart_line_tab")) { candles = false }
              SegButton("Candles", candles, Modifier.weight(1f).testTag("chart_candles_tab")) { candles = true }
            }

            val chartIsProfit = if ((user?.coinQty ?: 0) > 0) pnl >= 0.0 else isUp
            val chartBorderColor = if (chartIsProfit) SuccessBright.copy(alpha = 0.35f) else DangerBright.copy(alpha = 0.35f)
            Spacer(Modifier.height(10.dp))
            TradeChart(
              prices = series,
              candles = candles,
              isProfit = chartIsProfit,
              isDark = glass.isDark,
              modifier = Modifier.fillMaxWidth().height(176.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  Brush.verticalGradient(
                    if (glass.isDark) {
                      if (chartIsProfit) listOf(Color(0xFF071F17), Color(0xFF0B2E22))
                      else listOf(Color(0xFF220B10), Color(0xFF331018))
                    } else {
                      if (chartIsProfit) listOf(Color(0xFFF0FDF4), glass.chipBg)
                      else listOf(Color(0xFFFEF2F2), glass.chipBg)
                    }
                  )
                )
                .border(1.dp, chartBorderColor, RoundedCornerShape(16.dp))
                .padding(8.dp),
            )

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
              TradeMetric("Balance", CoimaxFormat.rupee(user?.balance ?: 0.0), glass.titleText)
              TradeMetric("Holdings", "${user?.coinQty ?: 0}", glass.titleText)
              TradeMetric(
                "P/L",
                "${if (pnl >= 0) "+" else "−"}${CoimaxFormat.rupee(abs(pnl))}",
                if (pnl < 0) (if (glass.isDark) DangerBright else DangerRed) else (if (glass.isDark) SuccessBright else SuccessGreen),
              )
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("1", "5", "10", "Max").forEach { chip ->
                val maxQty = floor((user?.balance ?: 0.0) / max(0.01, price)).toInt().coerceAtLeast(1)
                val target = if (chip == "Max") maxQty.toString() else chip
                val selected = qtyText == target
                val chipInteraction = remember { MutableInteractionSource() }
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .bounceScale(chipInteraction)
                    .testTag("qty_chip_${chip.lowercase()}"),
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) (if (glass.isDark) glass.accentBright else glass.accentDeep) else glass.chipBg,
                  interactionSource = chipInteraction,
                  onClick = { qtyText = target; investText = "" },
                ) {
                  Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                      chip,
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                      color = if (selected) (if (glass.isDark) Color(0xFF071529) else SurfaceWhite) else glass.accentText,
                    )
                  }
                }
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                modifier = Modifier.size(48.dp).testTag("qty_minus_button"),
                shape = RoundedCornerShape(12.dp),
                color = glass.chipBg,
                onClick = { qtyText = max(1, qty - 1).toString() },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_decrease_qty), tint = glass.accentText)
                }
              }
              OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("Qty") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  unfocusedContainerColor = glass.inputBg,
                  focusedContainerColor = glass.inputBg,
                  unfocusedBorderColor = glass.border,
                  focusedBorderColor = glass.accentPrimary,
                  focusedTextColor = glass.titleText,
                  unfocusedTextColor = glass.titleText,
                ),
                modifier = Modifier.weight(1f).testTag("trade_qty_input"),
              )
              Surface(
                modifier = Modifier.size(48.dp).testTag("qty_plus_button"),
                shape = RoundedCornerShape(12.dp),
                color = glass.chipBg,
                onClick = { qtyText = (qty + 1).toString() },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_increase_qty), tint = glass.accentText)
                }
              }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
              value = investText,
              onValueChange = { raw ->
                investText = raw.filter { ch -> ch.isDigit() }.take(8)
                val amt = investText.toDoubleOrNull() ?: 0.0
                if (amt > 0 && price > 0) qtyText = floor(amt / price).toInt().coerceAtLeast(1).toString()
              },
              label = { Text("Invest ₹ (calculates quantity)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(12.dp),
              colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = glass.inputBg,
                focusedContainerColor = glass.inputBg,
                unfocusedBorderColor = glass.border,
                focusedBorderColor = glass.accentPrimary,
                focusedTextColor = glass.titleText,
                unfocusedTextColor = glass.titleText,
              ),
              modifier = Modifier.fillMaxWidth().testTag("trade_invest_input"),
            )

            Spacer(Modifier.height(8.dp))
            val avgTxt =
              if ((user?.coinQty ?: 0) > 0) " · Avg ₹${CoimaxFormat.price((user?.coinCost ?: 0.0) / max(1, user?.coinQty ?: 1))}"
              else ""
            Text("$qty coins ≈ ₹${CoimaxFormat.price(qty * price)}$avgTxt", style = MaterialTheme.typography.bodySmall, color = glass.mutedText)

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              GradientButton(
                text = "Buy",
                isBuyButton = true,
                isLoading = state.isBusy,
                enabled = !state.isBusy && qty >= 1,
                onClick = { onTrade(true, qty) },
                modifier = Modifier.weight(1f),
                testTag = "trade_buy_button",
              )
              GradientButton(
                text = "Sell",
                isDanger = true,
                enabled = !state.isBusy && qty >= 1 && (user?.coinQty ?: 0) > 0,
                onClick = { onTrade(false, qty) },
                modifier = Modifier.weight(1f),
                testTag = "trade_sell_button",
              )
            }
            Spacer(Modifier.height(6.dp))
            Box(
              modifier = Modifier.testTag("trade_sell_all_button").minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !state.isBusy && (user?.coinQty ?: 0) > 0) { onTrade(false, user?.coinQty ?: 0) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                "Sell All (${user?.coinQty ?: 0})",
                style = MaterialTheme.typography.labelLarge,
                color = if ((user?.coinQty ?: 0) > 0) glass.accentText else glass.mutedText,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniMarketStat(label: String, value: String, valueColor: Color) {
  val glass = LocalCoimaxGlass.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = valueColor)
  }
}

@Composable
private fun SegButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val glass = LocalCoimaxGlass.current
  Box(
    modifier = modifier.height(44.dp).clip(RoundedCornerShape(12.dp))
      .background(
        if (selected) Brush.linearGradient(listOf(glass.accentBright, glass.accentDeep))
        else Brush.linearGradient(listOf(glass.chipBg, glass.chipBg))
      )
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (selected) SurfaceWhite else glass.accentText)
  }
}

@Composable
private fun TradeMetric(label: String, value: String, color: Color) {
  val glass = LocalCoimaxGlass.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = color)
  }
}

@Composable
private fun TradeChart(
  prices: List<Double>,
  candles: Boolean,
  isProfit: Boolean,
  isDark: Boolean,
  modifier: Modifier = Modifier,
) {
  val cd = stringResource(R.string.cd_trade_chart)
  val series = if (prices.size >= 2) prices else listOf(100.0, 100.0)
  val linePrimary = if (isProfit) (if (isDark) SuccessBright else SuccessGreen) else (if (isDark) DangerBright else DangerRed)
  val lineGlow = if (isProfit) SuccessBright else DangerBright
  val pulseTransition = rememberInfiniteTransition(label = "chart_pulse")
  val pulseRadius by pulseTransition.animateFloat(
    initialValue = 8f,
    targetValue = 20f,
    animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Restart),
    label = "chart_r",
  )
  val pulseAlpha by pulseTransition.animateFloat(
    initialValue = 0.55f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Restart),
    label = "chart_a",
  )
  val gridColor = if (isDark) Color(0x22FFFFFF) else Color(0x180B2545)

  Canvas(modifier = modifier.semantics { contentDescription = cd }) {
    val lo = series.minOrNull() ?: 0.0
    val hi = series.maxOrNull() ?: 1.0
    val range = max(0.5, hi - lo)
    val w = size.width
    val h = size.height
    val topPad = h * 0.12f
    val bottomPad = h * 0.12f
    val usableH = h - topPad - bottomPad

    // Subtle horizontal gridlines
    for (g in 0..3) {
      val gy = topPad + (usableH / 3f) * g
      drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1.5f)
    }

    fun yFor(v: Double): Float = (topPad + usableH * (1.0 - (v - lo) / range)).toFloat()

    if (!candles) {
      val stepX = w / max(1, series.size - 1).toFloat()
      val linePath = Path()
      val fillPath = Path()
      series.forEachIndexed { idx, v ->
        val x = idx * stepX
        val y = yFor(v)
        if (idx == 0) {
          linePath.moveTo(x, y)
          fillPath.moveTo(x, h)
          fillPath.lineTo(x, y)
        } else {
          linePath.lineTo(x, y)
          fillPath.lineTo(x, y)
        }
      }
      fillPath.lineTo(w, h)
      fillPath.close()
      drawPath(
        fillPath,
        brush = Brush.verticalGradient(listOf(lineGlow.copy(alpha = 0.36f), lineGlow.copy(alpha = 0.0f))),
      )
      drawPath(
        linePath,
        brush = Brush.horizontalGradient(listOf(lineGlow, linePrimary)),
        style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      val lastY = yFor(series.last())
      drawCircle(lineGlow.copy(alpha = pulseAlpha), radius = pulseRadius, center = Offset(w, lastY))
      drawCircle(linePrimary, radius = 8f, center = Offset(w, lastY))
      drawCircle(SurfaceWhite, radius = 4f, center = Offset(w, lastY))
    } else {
      val chunks = series.chunked(3).filter { it.isNotEmpty() }
      val slot = w / max(1, chunks.size).toFloat()
      val bodyW = (slot * 0.56f).coerceIn(6f, 22f)
      chunks.forEachIndexed { i, group ->
        val open = group.first()
        val close = group.last()
        val high = group.maxOrNull() ?: close
        val low = group.minOrNull() ?: close
        val col = if (close >= open) SuccessBright else DangerBright
        val cx = i * slot + slot / 2f
        drawLine(col, Offset(cx, yFor(high)), Offset(cx, yFor(low)), strokeWidth = 3f, cap = StrokeCap.Round)
        val topY = min(yFor(open), yFor(close))
        val botY = max(yFor(open), yFor(close))
        drawRoundRect(col, Offset(cx - bodyW / 2f, topY), Size(bodyW, max(4f, botY - topY)), CornerRadius(3f, 3f))
      }
    }
  }
}
