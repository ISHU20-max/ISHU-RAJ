package com.example.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.local.SessionPreferences
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

data class ImageUploadResult(
  val uriOrUrl: String,
  val uploadedToCloud: Boolean,
  val message: String,
)

/**
 * Compresses a gallery-picked image (zero-permission Photo Picker URI), saves a persistent copy
 * inside app internal storage so it always loads reliably, and uploads to Supabase Storage public
 * bucket `coimax-media` when configured so every user across devices sees the updated image.
 */
object ImageUploadHelper {
  const val BUCKET_NAME = "coimax-media"
  private const val MAX_DIMENSION = 1280
  private const val JPEG_QUALITY = 84

  private val httpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(20, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .build()
  }

  suspend fun processAndUploadImage(
    context: Context,
    sourceUri: Uri,
    categoryPrefix: String,
    supabaseClient: SupabaseClient,
    sessionPrefs: SessionPreferences,
    targetRatio: String? = null,
  ): Result<ImageUploadResult> = withContext(Dispatchers.IO) {
    runCatching {
      val safePrefix = categoryPrefix.lowercase().replace(Regex("[^a-z0-9_-]"), "_").ifBlank { "img" }
      val jpegBytes = decodeAndCompressToJpeg(context, sourceUri, targetRatio)
        ?: error("Could not read this image. Please choose a JPG, PNG, or WebP photo.")

      val uploadsDir = File(context.filesDir, "uploads").apply { mkdirs() }
      val fileName = "${safePrefix}_${System.currentTimeMillis()}.jpg"
      val localFile = File(uploadsDir, fileName)
      FileOutputStream(localFile).use { it.write(jpegBytes) }
      val localUri = Uri.fromFile(localFile).toString()

      if (supabaseClient.isConfigured) {
        val objectPath = "$safePrefix/$fileName"
        val uploadUrl = "${supabaseClient.supabaseUrl}/storage/v1/object/$BUCKET_NAME/$objectPath"
        val reqBuilder = Request.Builder()
          .url(uploadUrl)
          .post(jpegBytes.toRequestBody("image/jpeg".toMediaType()))
          .header("apikey", supabaseClient.supabaseAnonKey)
          .header("x-upsert", "true")
          .header("Content-Type", "image/jpeg")

        val token = sessionPrefs.accessToken
        if (!token.isNullOrBlank()) {
          reqBuilder.header("Authorization", "Bearer $token")
        } else if (supabaseClient.supabaseAnonKey.startsWith("eyJ")) {
          reqBuilder.header("Authorization", "Bearer ${supabaseClient.supabaseAnonKey}")
        }

        val cloudOk = runCatching {
          httpClient.newCall(reqBuilder.build()).execute().use { resp -> resp.isSuccessful }
        }.getOrDefault(false)

        if (cloudOk) {
          val publicUrl = "${supabaseClient.supabaseUrl}/storage/v1/object/public/$BUCKET_NAME/$objectPath"
          return@runCatching ImageUploadResult(
            uriOrUrl = publicUrl,
            uploadedToCloud = true,
            message = "Image uploaded to cloud! Visible to all users.",
          )
        }
        return@runCatching ImageUploadResult(
          uriOrUrl = localUri,
          uploadedToCloud = false,
          message = "Saved on this device. Create public bucket '$BUCKET_NAME' in Supabase Storage so all users see it.",
        )
      }

      ImageUploadResult(
        uriOrUrl = localUri,
        uploadedToCloud = false,
        message = "Image saved on device for preview.",
      )
    }
  }

  fun parseAspectRatio(ratio: String?): Float? {
    if (ratio.isNullOrBlank()) return null
    val parts = ratio.trim().split(":")
    if (parts.size != 2) return null
    val w = parts[0].toFloatOrNull() ?: return null
    val h = parts[1].toFloatOrNull() ?: return null
    if (w <= 0f || h <= 0f) return null
    return w / h
  }

  private fun decodeAndCompressToJpeg(
    context: Context,
    uri: Uri,
    targetRatio: String? = null,
  ): ByteArray? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sample = 1
    while (bounds.outWidth / sample > MAX_DIMENSION || bounds.outHeight / sample > MAX_DIMENSION) {
      sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    val rawBitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
      ?: return null

    val ratioFloat = parseAspectRatio(targetRatio)
    val croppedBitmap = if (ratioFloat != null) cropToAspectRatio(rawBitmap, ratioFloat) else rawBitmap
    val scaledBitmap = scaleDownIfNeeded(croppedBitmap, MAX_DIMENSION)
    val out = ByteArrayOutputStream()
    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
    if (scaledBitmap !== croppedBitmap && scaledBitmap !== rawBitmap) scaledBitmap.recycle()
    if (croppedBitmap !== rawBitmap) croppedBitmap.recycle()
    rawBitmap.recycle()
    return out.toByteArray()
  }

  private fun cropToAspectRatio(bitmap: Bitmap, targetAspect: Float): Bitmap {
    val srcW = bitmap.width
    val srcH = bitmap.height
    if (srcW <= 0 || srcH <= 0) return bitmap
    val srcAspect = srcW.toFloat() / srcH.toFloat()
    if (kotlin.math.abs(srcAspect - targetAspect) < 0.02f) return bitmap

    return if (srcAspect > targetAspect) {
      val cropW = (srcH * targetAspect).toInt().coerceIn(1, srcW)
      val x = ((srcW - cropW) / 2).coerceAtLeast(0)
      Bitmap.createBitmap(bitmap, x, 0, cropW, srcH)
    } else {
      val cropH = (srcW / targetAspect).toInt().coerceIn(1, srcH)
      val y = ((srcH - cropH) / 2).coerceAtLeast(0)
      Bitmap.createBitmap(bitmap, 0, y, srcW, cropH)
    }
  }

  private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDim && h <= maxDim) return bitmap
    val ratio = minOf(maxDim.toFloat() / w.toFloat(), maxDim.toFloat() / h.toFloat())
    val targetW = (w * ratio).toInt().coerceAtLeast(1)
    val targetH = (h * ratio).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
  }
}
