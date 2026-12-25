package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.coimaxPrefs by preferencesDataStore(name = "coimax_session")

class SessionPreferences(private val context: Context) {
  private val keyActiveUserId = stringPreferencesKey("active_user_id")
  private val keyHideBalance = booleanPreferencesKey("hide_balance")
  private val keyAdminHash = stringPreferencesKey("local_admin_hash")
  private val keyAdminSalt = stringPreferencesKey("local_admin_salt")
  private val keyEncAccessToken = stringPreferencesKey("enc_access_token")
  private val keyEncSupabaseUserId = stringPreferencesKey("enc_supabase_user_id")

  @Volatile var accessToken: String? = null
  @Volatile var supabaseUserId: String? = null

  private fun avatarKey(userId: String) = stringPreferencesKey("avatar_$userId")

  private fun getOrCreateKey(): SecretKey? = runCatching {
    val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
    val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
    if (existing != null) return@runCatching existing
    val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
    val spec =
      KeyGenParameterSpec.Builder(
        KEY_ALIAS,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .build()
    gen.init(spec)
    gen.generateKey()
  }.getOrNull()

  private fun encrypt(plain: String): String? = runCatching {
    val key = getOrCreateKey() ?: return@runCatching null
    val cipher = Cipher.getInstance(AES_GCM)
    cipher.init(Cipher.ENCRYPT_MODE, key)
    val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
    val ct = Base64.encodeToString(cipher.doFinal(plain.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
    "$iv:$ct"
  }.getOrNull()

  private fun decrypt(encoded: String?): String? {
    if (encoded.isNullOrBlank()) return null
    val parts = encoded.split(':', limit = 2)
    if (parts.size != 2) return null
    return runCatching {
      val key = getOrCreateKey() ?: return@runCatching null
      val iv = Base64.decode(parts[0], Base64.NO_WRAP)
      val ct = Base64.decode(parts[1], Base64.NO_WRAP)
      val cipher = Cipher.getInstance(AES_GCM)
      cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
      String(cipher.doFinal(ct), Charsets.UTF_8)
    }.getOrNull()
  }

  suspend fun saveSupabaseSession(token: String?, userId: String) {
    accessToken = token
    supabaseUserId = userId
    val encToken = token?.takeIf { it.isNotBlank() }?.let(::encrypt)
    val encUid = encrypt(userId)
    context.coimaxPrefs.edit { prefs ->
      prefs[keyActiveUserId] = userId
      if (encToken != null) prefs[keyEncAccessToken] = encToken else prefs.remove(keyEncAccessToken)
      if (encUid != null) prefs[keyEncSupabaseUserId] = encUid else prefs.remove(keyEncSupabaseUserId)
    }
  }

  suspend fun restoreSupabaseSession(): String? {
    val currentUid = supabaseUserId
    if (!currentUid.isNullOrBlank() && !accessToken.isNullOrBlank()) return currentUid
    val prefs = context.coimaxPrefs.data.first()
    val token = decrypt(prefs[keyEncAccessToken])
    val uid = decrypt(prefs[keyEncSupabaseUserId])
    if (!token.isNullOrBlank() && !uid.isNullOrBlank()) {
      accessToken = token
      supabaseUserId = uid
      return uid
    }
    return null
  }

  suspend fun getActiveUserId(): String? =
    context.coimaxPrefs.data.map { it[keyActiveUserId] }.first()

  suspend fun setActiveUserId(userId: String?) {
    context.coimaxPrefs.edit { prefs ->
      if (userId.isNullOrBlank()) prefs.remove(keyActiveUserId)
      else prefs[keyActiveUserId] = userId
    }
  }

  suspend fun getAvatarUri(userId: String): String =
    context.coimaxPrefs.data.map { it[avatarKey(userId)].orEmpty() }.first()

  suspend fun setAvatarUri(userId: String, uri: String) {
    context.coimaxPrefs.edit { prefs ->
      if (uri.isBlank()) prefs.remove(avatarKey(userId))
      else prefs[avatarKey(userId)] = uri
    }
  }

  suspend fun getHideBalance(): Boolean =
    context.coimaxPrefs.data.map { it[keyHideBalance] ?: false }.first()

  suspend fun setHideBalance(hidden: Boolean) {
    context.coimaxPrefs.edit { it[keyHideBalance] = hidden }
  }

  suspend fun getAdminCredential(): Pair<String, String>? {
    val prefs = context.coimaxPrefs.data.first()
    val hash = prefs[keyAdminHash] ?: return null
    val salt = prefs[keyAdminSalt] ?: return null
    return hash to salt
  }

  suspend fun saveAdminCredential(hash: String, salt: String) {
    context.coimaxPrefs.edit {
      it[keyAdminHash] = hash
      it[keyAdminSalt] = salt
    }
  }

  suspend fun clearSession() {
    accessToken = null
    supabaseUserId = null
    context.coimaxPrefs.edit { prefs ->
      prefs.remove(keyActiveUserId)
      prefs.remove(keyEncAccessToken)
      prefs.remove(keyEncSupabaseUserId)
    }
  }

  private companion object {
    const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val KEY_ALIAS = "coimax_session_aes_key"
    const val AES_GCM = "AES/GCM/NoPadding"
  }
}
