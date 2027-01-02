package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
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
  private val keyRememberMe = booleanPreferencesKey("remember_me")
  private val keyHideBalance = booleanPreferencesKey("hide_balance")
  private val keyDarkMode = booleanPreferencesKey("dark_mode")
  private val keyAdminHash = stringPreferencesKey("local_admin_hash")
  private val keyAdminSalt = stringPreferencesKey("local_admin_salt")
  private val keyEncAccessToken = stringPreferencesKey("enc_access_token")
  private val keyEncRefreshToken = stringPreferencesKey("enc_refresh_token")
  private val keyEncSupabaseUserId = stringPreferencesKey("enc_supabase_user_id")
  private val keyFcmToken = stringPreferencesKey("fcm_token")

  @Volatile var accessToken: String? = null
  @Volatile var refreshToken: String? = null
  @Volatile var supabaseUserId: String? = null
  @Volatile var sessionOnlyUserId: String? = null

  private fun avatarKey(userId: String) = stringPreferencesKey("avatar_$userId")
  private fun readNotifKey(userId: String) = stringSetPreferencesKey("read_notifs_$userId")
  private fun gatewayPhoneKey(userId: String) = stringPreferencesKey("gw_phone_$userId")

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

  suspend fun getRememberMe(): Boolean =
    context.coimaxPrefs.data.map { it[keyRememberMe] ?: true }.first()

  suspend fun setRememberMe(remember: Boolean) {
    context.coimaxPrefs.edit { it[keyRememberMe] = remember }
  }

  suspend fun saveSupabaseSession(
    token: String?,
    refresh: String?,
    userId: String,
    persist: Boolean = true,
  ) {
    accessToken = token
    refreshToken = refresh
    supabaseUserId = userId
    sessionOnlyUserId = userId
    context.coimaxPrefs.edit { prefs ->
      prefs[keyRememberMe] = persist
      if (persist) {
        val encToken = token?.takeIf { it.isNotBlank() }?.let(::encrypt)
        val encRefresh = refresh?.takeIf { it.isNotBlank() }?.let(::encrypt)
        val encUid = encrypt(userId)
        prefs[keyActiveUserId] = userId
        if (encToken != null) prefs[keyEncAccessToken] = encToken else prefs.remove(keyEncAccessToken)
        if (encRefresh != null) prefs[keyEncRefreshToken] = encRefresh else prefs.remove(keyEncRefreshToken)
        if (encUid != null) prefs[keyEncSupabaseUserId] = encUid else prefs.remove(keyEncSupabaseUserId)
      } else {
        prefs.remove(keyActiveUserId)
        prefs.remove(keyEncAccessToken)
        prefs.remove(keyEncRefreshToken)
        prefs.remove(keyEncSupabaseUserId)
      }
    }
  }

  suspend fun restoreSupabaseSession(): String? {
    val currentUid = supabaseUserId
    if (!currentUid.isNullOrBlank() && (!accessToken.isNullOrBlank() || !refreshToken.isNullOrBlank())) {
      return currentUid
    }
    val prefs = context.coimaxPrefs.data.first()
    if (prefs[keyRememberMe] == false) return null
    val token = decrypt(prefs[keyEncAccessToken])
    val refresh = decrypt(prefs[keyEncRefreshToken])
    val uid = decrypt(prefs[keyEncSupabaseUserId]) ?: prefs[keyActiveUserId]
    if (!uid.isNullOrBlank() && (!token.isNullOrBlank() || !refresh.isNullOrBlank())) {
      accessToken = token
      refreshToken = refresh
      supabaseUserId = uid
      return uid
    }
    return null
  }

  suspend fun getActiveUserId(): String? {
    val mem = sessionOnlyUserId
    if (!mem.isNullOrBlank()) return mem
    val prefs = context.coimaxPrefs.data.first()
    if (prefs[keyRememberMe] == false) return null
    return prefs[keyActiveUserId]
  }

  suspend fun setActiveUserId(userId: String?, persist: Boolean = true) {
    sessionOnlyUserId = userId
    context.coimaxPrefs.edit { prefs ->
      prefs[keyRememberMe] = persist
      if (userId.isNullOrBlank() || !persist) prefs.remove(keyActiveUserId)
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

  suspend fun getGatewayPhone(userId: String): String =
    context.coimaxPrefs.data.map { it[gatewayPhoneKey(userId)].orEmpty() }.first()

  suspend fun setGatewayPhone(userId: String, phone: String) {
    val clean = phone.filter { it.isDigit() }.takeLast(10)
    context.coimaxPrefs.edit { prefs ->
      if (clean.length == 10) prefs[gatewayPhoneKey(userId)] = clean
      else prefs.remove(gatewayPhoneKey(userId))
    }
  }

  suspend fun getFcmToken(): String =
    context.coimaxPrefs.data.map { it[keyFcmToken].orEmpty() }.first()

  suspend fun setFcmToken(token: String) {
    val clean = token.trim()
    context.coimaxPrefs.edit { prefs ->
      if (clean.length >= 20) prefs[keyFcmToken] = clean
      else prefs.remove(keyFcmToken)
    }
  }

  suspend fun getReadNotificationIds(userId: String): Set<String> =
    context.coimaxPrefs.data.map { it[readNotifKey(userId)].orEmpty() }.first()

  suspend fun markNotificationsRead(userId: String, ids: Collection<String>) {
    if (ids.isEmpty()) return
    context.coimaxPrefs.edit { prefs ->
      val current = prefs[readNotifKey(userId)].orEmpty()
      val merged = (current + ids).toList().takeLast(300).toSet()
      prefs[readNotifKey(userId)] = merged
    }
  }

  suspend fun getHideBalance(): Boolean =
    context.coimaxPrefs.data.map { it[keyHideBalance] ?: false }.first()

  suspend fun setHideBalance(hidden: Boolean) {
    context.coimaxPrefs.edit { it[keyHideBalance] = hidden }
  }

  suspend fun getDarkMode(): Boolean =
    context.coimaxPrefs.data.map { it[keyDarkMode] ?: false }.first()

  suspend fun setDarkMode(enabled: Boolean) {
    context.coimaxPrefs.edit { it[keyDarkMode] = enabled }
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
    refreshToken = null
    supabaseUserId = null
    sessionOnlyUserId = null
    context.coimaxPrefs.edit { prefs ->
      prefs.remove(keyActiveUserId)
      prefs.remove(keyEncAccessToken)
      prefs.remove(keyEncRefreshToken)
      prefs.remove(keyEncSupabaseUserId)
    }
  }

  private companion object {
    const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    const val KEY_ALIAS = "coimax_session_aes_key"
    const val AES_GCM = "AES/GCM/NoPadding"
  }
}
