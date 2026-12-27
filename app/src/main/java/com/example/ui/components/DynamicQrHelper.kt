package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.security.SecureRandom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DynamicQrHelper {
  private val rng = SecureRandom()
  private const val NOTE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

  /** Generates a unique random payment note tied to the user's UID so every UPI transfer is identifiable. */
  fun generatePaymentNote(userUid: String): String {
    val cleanUid = userUid.filter { it.isLetterOrDigit() }.uppercase().take(8).ifBlank { "USER" }
    val rand = buildString(5) {
      repeat(5) { append(NOTE_CHARS[rng.nextInt(NOTE_CHARS.length)]) }
    }
    return "CMX-$cleanUid-$rand"
  }

  /** Renders a crisp scannable QR bitmap for any UPI payload using ZXing pure-Java encoder. */
  fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
    if (content.isBlank()) return null
    return runCatching {
      val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 1,
        EncodeHintType.CHARACTER_SET to "UTF-8",
      )
      val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
      val width = matrix.width
      val height = matrix.height
      val pixels = IntArray(width * height)
      val dark = Color.rgb(4, 32, 77) // NavyMid brand tint, high scan contrast
      for (y in 0 until height) {
        val offset = y * width
        for (x in 0 until width) {
          pixels[offset + x] = if (matrix.get(x, y)) dark else Color.WHITE
        }
      }
      Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
      }
    }.getOrNull()
  }

  suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap, filenamePrefix: String = "Coimax_QR"): Boolean =
    withContext(Dispatchers.IO) {
      runCatching {
        val filename = "${filenamePrefix}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
          put(MediaStore.Images.Media.DISPLAY_NAME, filename)
          put(MediaStore.Images.Media.MIME_TYPE, "image/png")
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Coimax")
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
        try {
          resolver.openOutputStream(uri)?.use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) error("Compress failed")
          } ?: error("Open stream failed")
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
          }
          true
        } catch (e: Exception) {
          resolver.delete(uri, null, null)
          throw e
        }
      }.getOrDefault(false)
    }
}
