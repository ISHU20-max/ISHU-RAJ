package com.example.data.local

import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object SecurityUtils {
  private const val ITERATIONS = 12_000
  private const val KEY_LENGTH_BITS = 256

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun hashSecret(secret: String, saltBase64: String): String {
    val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
    val spec = PBEKeySpec(secret.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
    val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
    val encoded = skf.generateSecret(spec).encoded
    return Base64.encodeToString(encoded, Base64.NO_WRAP)
  }

  fun verifySecret(secret: String, expectedHash: String, saltBase64: String): Boolean {
    val computed = hashSecret(secret, saltBase64)
    return constantTimeEquals(computed, expectedHash)
  }

  private fun constantTimeEquals(a: String, b: String): Boolean {
    if (a.length != b.length) return false
    var result = 0
    for (i in a.indices) {
      result = result or (a[i].code xor b[i].code)
    }
    return result == 0
  }

  fun generateUid(): String {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    val rng = SecureRandom()
    return buildString {
      append("CMX")
      repeat(8) { append(alphabet[rng.nextInt(alphabet.length)]) }
    }
  }

  fun generateReferralCode(): String {
    val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    val rng = SecureRandom()
    return buildString {
      append("RF")
      repeat(6) { append(alphabet[rng.nextInt(alphabet.length)]) }
    }
  }

  fun isValidEmail(value: String): Boolean =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(value.trim())

  fun isValidPhone(value: String): Boolean {
    val digits = value.replace(Regex("[\\s()-]"), "")
    return Regex("^\\+?[0-9]{10,15}$").matches(digits)
  }

  fun normalizeIdentifier(value: String): String {
    val trimmed = value.trim()
    if (isValidEmail(trimmed)) return trimmed.lowercase()
    val clean = trimmed.replace(Regex("[\\s()-]"), "")
    return when {
      Regex("^\\d{10}$").matches(clean) -> "+91$clean"
      Regex("^91\\d{10}$").matches(clean) -> "+$clean"
      else -> clean
    }
  }

  fun isValidUpi(value: String): Boolean {
    val v = value.trim()
    return v.length >= 5 && v.contains("@") && !v.contains(" ") && Regex("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+$").matches(v)
  }
}
