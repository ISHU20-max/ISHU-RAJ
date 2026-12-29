package com.example.ui

import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared deterministic market price engine mirrored identically in `web/app.js`.
 * Guarantees the Android app and Web portal display the exact same live price
 * and chart history for any given `anchor` (Supabase `app_config.trade_price`)
 * and wall-clock second without extra database writes.
 */
object MarketPriceEngine {
  const val TICK_MS: Long = 2_200L
  const val HISTORY_POINTS: Int = 50

  fun currentTick(nowMs: Long = System.currentTimeMillis()): Long = nowMs / TICK_MS

  fun priceAtTick(anchorRaw: Double, tick: Long): Double {
    val anchor = anchorRaw.coerceAtLeast(1.0)
    val t = tick.toDouble()
    val macro = sin(t / 137.0) * 0.14
    val mid = sin(t / 37.0 + 1.3) * 0.08
    val swing = cos(t / 11.0 + 0.7) * 0.035
    val micro = sin(t / 3.7 + 2.1) * 0.014
    val wave = sin(t * 12.9898 + 78.233) * 43_758.5453
    val frac = ((wave % 1.0) + 1.0) % 1.0
    val jitter = (frac - 0.5) * 0.018
    val factor = (1.0 + macro + mid + swing + micro + jitter).coerceIn(0.55, 1.55)
    val raw = (anchor * factor).coerceAtLeast(1.0)
    return (raw * 100.0).roundToInt() / 100.0
  }

  fun currentPrice(anchorRaw: Double, nowMs: Long = System.currentTimeMillis()): Double =
    priceAtTick(anchorRaw, currentTick(nowMs))

  fun history(
    anchorRaw: Double,
    count: Int = HISTORY_POINTS,
    nowMs: Long = System.currentTimeMillis(),
  ): List<Double> {
    val endTick = currentTick(nowMs)
    val safeCount = count.coerceAtLeast(2)
    return List(safeCount) { idx ->
      val tick = endTick - (safeCount - 1 - idx)
      priceAtTick(anchorRaw, tick)
    }
  }
}
