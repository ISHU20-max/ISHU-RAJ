package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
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
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerBright
import com.example.ui.theme.DangerRed
import com.example.ui.theme.IceBlue
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onToggleTradeMode: (Boolean) -> Unit,
  onBack: () -> Unit,
  onTrade: (Boolean, Int) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val user = state.user
  val price = state.currentPrice
  var candles by remember { mutableStateOf(false) }
  var qtyText by remember { mutableStateOf("1") }
  var investText by remember { mutableStateOf("") }
  val qty = qtyText.toIntOrNull()?.coerceAtLeast(0) ?: 0
  val pnl = state.totalPnL
  val isAutoMode = state.isAutoTradeMode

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
        SectionHeader(title = "Trade", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(6.dp))
      }
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            // Auto vs Manual Trade mode switch
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Surface(
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("trade_mode_auto"),
                shape = RoundedCornerShape(12.dp),
                color = if (isAutoMode) SuccessGreen else IceBlue,
                onClick = { onToggleTradeMode(true) },
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Filled.AutoMode, contentDescription = null, tint = if (isAutoMode) SurfaceWhite else OceanBlue, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.size(5.dp))
                  Text("Auto Live", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp), color = if (isAutoMode) SurfaceWhite else OceanBlue)
                }
              }
              Surface(
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("trade_mode_manual"),
                shape = RoundedCornerShape(12.dp),
                color = if (!isAutoMode) NavyMid else IceBlue,
                onClick = { onToggleTradeMode(false) },
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(Icons.Filled.TouchApp, contentDescription = null, tint = if (!isAutoMode) SurfaceWhite else OceanBlue, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.size(5.dp))
                  Text("Manual Price", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp), color = if (!isAutoMode) SurfaceWhite else OceanBlue)
                }
              }
            }

            Spacer(Modifier.height(10.dp))
            Text(
              text = if (isAutoMode) "Auto Live Market Feed" else "Manual Fixed Rate (Admin Controlled)",
              style = MaterialTheme.typography.labelLarge,
              color = if (isAutoMode) SuccessGreen else OceanBlue,
            )
            Spacer(Modifier.height(2.dp))
            Text(text = "₹${CoimaxFormat.price(price)}", style = MaterialTheme.typography.displaySmall, color = NavyMid)
            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              SegButton("Line", !candles, Modifier.weight(1f).testTag("chart_line_tab")) { candles = false }
              SegButton("Candles", candles, Modifier.weight(1f).testTag("chart_candles_tab")) { candles = true }
            }

            Spacer(Modifier.height(10.dp))
            TradeChart(
              prices = state.priceHistory,
              candles = candles,
              modifier = Modifier.fillMaxWidth().height(164.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(InputBg, IceBlue)))
                .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
                .padding(8.dp),
            )

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
              TradeMetric("Balance", CoimaxFormat.rupee(user?.balance ?: 0.0), NavyMid)
              TradeMetric("Coins", "${user?.coinQty ?: 0}", NavyMid)
              TradeMetric(
                "P/L",
                "${if (pnl >= 0) "+" else "−"}${CoimaxFormat.rupee(kotlin.math.abs(pnl))}",
                if (pnl < 0) DangerRed else SuccessGreen,
              )
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("1", "5", "10", "Max").forEach { chip ->
                val maxQty = floor((user?.balance ?: 0.0) / max(0.01, price)).toInt().coerceAtLeast(1)
                val target = if (chip == "Max") maxQty.toString() else chip
                val selected = qtyText == target
                Surface(
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("qty_chip_${chip.lowercase()}"),
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) NavyMid else IceBlue,
                  onClick = { qtyText = target; investText = "" },
                ) {
                  Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(chip, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (selected) SurfaceWhite else OceanBlue)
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
                color = IceBlue,
                onClick = { qtyText = max(1, qty - 1).toString() },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.cd_decrease_qty), tint = OceanBlue)
                }
              }
              OutlinedTextField(
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(6) },
                label = { Text("Qty") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
                modifier = Modifier.weight(1f).testTag("trade_qty_input"),
              )
              Surface(
                modifier = Modifier.size(48.dp).testTag("qty_plus_button"),
                shape = RoundedCornerShape(12.dp),
                color = IceBlue,
                onClick = { qtyText = (qty + 1).toString() },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_increase_qty), tint = OceanBlue)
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
              label = { Text("Invest ₹ (auto-calculates quantity)") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              shape = RoundedCornerShape(12.dp),
              colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
              modifier = Modifier.fillMaxWidth().testTag("trade_invest_input"),
            )

            Spacer(Modifier.height(8.dp))
            val avgTxt =
              if ((user?.coinQty ?: 0) > 0) " · Avg ₹${CoimaxFormat.price((user?.coinCost ?: 0.0) / max(1, user?.coinQty ?: 1))}"
              else ""
            Text("$qty coins ≈ ₹${CoimaxFormat.price(qty * price)}$avgTxt", style = MaterialTheme.typography.bodySmall, color = TextMuted)

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              GradientButton(
                text = "Buy",
                isSuccess = true,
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
                color = if ((user?.coinQty ?: 0) > 0) OceanBlue else TextMuted,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SegButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  Box(
    modifier = modifier.height(44.dp).clip(RoundedCornerShape(12.dp))
      .background(if (selected) Brush.linearGradient(listOf(SkyPrimary, NavyMid)) else Brush.linearGradient(listOf(IceBlue, IceBlue)))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (selected) SurfaceWhite else OceanBlue)
  }
}

@Composable
private fun TradeMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = color)
  }
}

@Composable
private fun TradeChart(prices: List<Double>, candles: Boolean, modifier: Modifier = Modifier) {
  val cd = stringResource(R.string.cd_trade_chart)
  val series = if (prices.size >= 2) prices else listOf(100.0, 100.0)
  Canvas(modifier = modifier.semantics { contentDescription = cd }) {
    val lo = series.minOrNull() ?: 0.0
    val hi = series.maxOrNull() ?: 1.0
    val range = max(0.5, hi - lo)
    val w = size.width
    val h = size.height
    val topPad = h * 0.1f
    val bottomPad = h * 0.12f
    val usableH = h - topPad - bottomPad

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
      drawPath(fillPath, brush = Brush.verticalGradient(listOf(SkyBright.copy(alpha = 0.34f), SkyBright.copy(alpha = 0.0f))))
      drawPath(linePath, brush = Brush.horizontalGradient(listOf(SkyBright, SkyPrimary)), style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
      val lastY = yFor(series.last())
      drawCircle(SkyPrimary, radius = 8f, center = Offset(w, lastY))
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
