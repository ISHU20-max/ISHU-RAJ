package com.example.ui

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

object CoimaxFormat {
  val IST: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
  private val inr = NumberFormat.getNumberInstance(Locale("en", "IN"))

  fun rupee(amount: Double): String = "₹${inr.format(amount.roundToLong())}"

  fun rupeeDecimal(amount: Double): String = "₹${String.format(Locale.US, "%.2f", amount)}"

  fun price(amount: Double): String = String.format(Locale.US, "%.1f", amount)

  fun dateTime(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).apply {
      timeZone = IST
    }.format(Date(epochMs))
  }

  fun todayKey(): String = todayKeyIst()

  fun todayKeyIst(timeMs: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
      timeZone = IST
    }.format(Date(timeMs))

  fun startOfDayIstMs(timeMs: Long): Long =
    Calendar.getInstance(IST).apply {
      timeInMillis = timeMs
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis

  fun secondsUntilMidnightIst(nowMs: Long = System.currentTimeMillis()): Long {
    val nextMidnight =
      Calendar.getInstance(IST).apply {
        timeInMillis = nowMs
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    return ((nextMidnight.timeInMillis - nowMs) / 1_000L).coerceAtLeast(0L)
  }

  fun parseIsoToMs(iso: String?): Long {
    if (iso.isNullOrBlank()) return System.currentTimeMillis()
    val cleaned = iso.trim().replace(' ', 'T')
    // Strip fractional seconds down to milliseconds or remove them cleanly while preserving timezone suffix.
    val tzMatch = Regex("(Z|[+-]\\d{2}:?\\d{2})$", RegexOption.IGNORE_CASE).find(cleaned)
    val tzPart = tzMatch?.value.orEmpty()
    val datePartRaw = if (tzMatch != null) cleaned.removeSuffix(tzPart) else cleaned
    val dotIdx = datePartRaw.indexOf('.')
    val dateNoFrac = if (dotIdx >= 0) datePartRaw.substring(0, dotIdx) else datePartRaw
    val fracMs =
      if (dotIdx >= 0) {
        datePartRaw.substring(dotIdx + 1).take(3).padEnd(3, '0')
      } else {
        "000"
      }
    val offsetNormalized =
      when {
        tzPart.isEmpty() || tzPart.equals("Z", ignoreCase = true) -> "+0000"
        tzPart.contains(':') -> tzPart.replace(":", "")
        tzPart.length == 3 -> "${tzPart}00"
        else -> tzPart
      }
    val candidate = "${dateNoFrac}.${fracMs}${offsetNormalized}"
    return runCatching {
      SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
      }.parse(candidate)?.time
    }.getOrNull() ?: runCatching {
      SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = IST
      }.parse(dateNoFrac.take(10))?.time
    }.getOrNull() ?: System.currentTimeMillis()
  }

  fun formatIsoUtc(epochMs: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
      timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(epochMs))

  fun formatCountdown(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0L)
    val h = s / 3600L
    val m = (s % 3600L) / 60L
    val sec = s % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, sec)
  }
}
