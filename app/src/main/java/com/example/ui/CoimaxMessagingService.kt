package com.example.ui

import com.example.data.local.SessionPreferences
import com.example.data.remote.RegisterPushTokenRpc
import com.example.data.remote.SupabaseClient
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CoimaxMessagingService : FirebaseMessagingService() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    AdminAlertHelper.ensureChannel(applicationContext)
  }

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    val clean = token.trim()
    if (clean.length < 20) return
    val prefs = SessionPreferences(applicationContext)
    serviceScope.launch {
      prefs.setFcmToken(clean)
      prefs.restoreSupabaseSession()
      val client = SupabaseClient(prefs)
      if (client.isConfigured && !prefs.accessToken.isNullOrBlank()) {
        runCatching {
          client.api?.registerAdminPushToken(RegisterPushTokenRpc(token = clean, platform = "android"))
        }
      }
    }
  }

  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)
    val title = remoteMessage.notification?.title
      ?: remoteMessage.data["title"]
      ?: "Coimax Admin Alert"
    val body = remoteMessage.notification?.body
      ?: remoteMessage.data["body"]
      ?: return
    val idSeed = remoteMessage.data["notification_id"]
      ?: remoteMessage.messageId
      ?: System.currentTimeMillis().toString()
    AdminAlertHelper.showAlert(applicationContext, idSeed, title, body)
  }
}
