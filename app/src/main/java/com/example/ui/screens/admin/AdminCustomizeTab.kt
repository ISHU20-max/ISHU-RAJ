package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.DividerLight
import com.example.ui.theme.IceBlue
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@Composable
fun AdminPopupTab(
  config: AppConfig,
  isBusy: Boolean,
  onSave: (AppConfig) -> Unit,
) {
  var enabled by remember(config.popupEnabled) { mutableStateOf(config.popupEnabled) }
  var title by remember(config.popupTitle) { mutableStateOf(config.popupTitle) }
  var message by remember(config.popupMessage) { mutableStateOf(config.popupMessage) }
  var imageUrl by remember(config.popupImageUrl) { mutableStateOf(config.popupImageUrl) }
  var seconds by remember(config.popupSeconds) { mutableStateOf(config.popupSeconds.toString()) }
  var validDays by remember { mutableStateOf("7") }

  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Text("Home Screen Pop-up Banner", style = MaterialTheme.typography.titleMedium, color = NavyMid)
    Text("Show an announcement popup on Home, auto-closed after your chosen seconds and active for your chosen days.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
    Spacer(Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("Enable Pop-up", style = MaterialTheme.typography.titleSmall, color = NavyMid)
      Switch(checked = enabled, onCheckedChange = { enabled = it })
    }
    AdminInput(title, { title = it }, "Pop-up Title")
    AdminInput(message, { message = it }, "Pop-up Message", singleLine = false)
    AdminInput(imageUrl, { imageUrl = it.trim() }, "Optional Banner Image URL (https://...)")
    AdminInput(seconds, { seconds = it.filter { c -> c.isDigit() } }, "Display Duration (seconds, 2–120)", KeyboardType.Number)
    AdminInput(validDays, { validDays = it.filter { c -> c.isDigit() } }, "Active For How Many Days (0 = unlimited)", KeyboardType.Number)
    Spacer(Modifier.height(8.dp))
    GradientButton(
      text = if (isBusy) "Saving..." else "Save Pop-up Settings",
      isSuccess = true,
      enabled = !isBusy,
      onClick = {
        val days = validDays.toIntOrNull() ?: 0
        val expiresMs = if (days > 0) System.currentTimeMillis() + days * 86_400_000L else 0L
        onSave(
          config.copy(
            popupEnabled = enabled,
            popupTitle = title.trim().ifBlank { "Announcement" },
            popupMessage = message.trim(),
            popupImageUrl = imageUrl.trim(),
            popupSeconds = (seconds.toIntOrNull() ?: 8).coerceIn(2, 120),
            popupExpiresAtMs = expiresMs,
          )
        )
      },
      testTag = "admin_save_popup_button",
    )
  }
}

@Composable
fun AdminNotifyTab(
  isBusy: Boolean,
  onBroadcast: (String) -> Unit,
) {
  var msg by remember { mutableStateOf("") }

  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Text("Send Today's Notification", style = MaterialTheme.typography.titleMedium, color = NavyMid)
    Text("Broadcast an alert to every user. Unread counts automatically appear in the red badge on the Home bell icon.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
    Spacer(Modifier.height(10.dp))
    AdminInput(msg, { msg = it }, "Notification Message", singleLine = false)
    Spacer(Modifier.height(10.dp))
    GradientButton(
      text = if (isBusy) "Sending..." else "Send Notification to All Users",
      isSuccess = true,
      enabled = !isBusy && msg.trim().length >= 3,
      onClick = {
        onBroadcast(msg.trim())
        msg = ""
      },
      testTag = "admin_broadcast_notify_button",
    )
  }
}

@Composable
fun AdminFullConfigTab(
  config: AppConfig,
  isBusy: Boolean,
  onSave: (AppConfig) -> Unit,
  onCreditDueNow: () -> Unit,
) {
  var appName by remember(config.appName) { mutableStateOf(config.appName) }
  var appLogoUrl by remember(config.appLogoUrl) { mutableStateOf(config.appLogoUrl) }
  var upi by remember(config.upiId) { mutableStateOf(config.upiId) }
  var price by remember(config.tradePrice) { mutableStateOf(config.tradePrice.toString()) }
  var tradeMode by remember(config.tradeMode) { mutableStateOf(config.tradeMode) }
  var refBonus by remember(config.refBonus) { mutableStateOf(config.refBonus.toInt().toString()) }
  var minDep by remember(config.minDep) { mutableStateOf(config.minDep.toInt().toString()) }
  var maxDep by remember(config.maxDep) { mutableStateOf(config.maxDep.toInt().toString()) }
  var minWit by remember(config.minWit) { mutableStateOf(config.minWit.toInt().toString()) }
  var maxWit by remember(config.maxWit) { mutableStateOf(config.maxWit.toInt().toString()) }
  var support by remember(config.supportTg) { mutableStateOf(config.supportTg) }
  var payoutMode by remember(config.payoutMode) { mutableStateOf(config.payoutMode) }
  var payoutHour by remember(config.payoutHourIst) { mutableStateOf(config.payoutHourIst.toString()) }
  var payoutMinute by remember(config.payoutMinuteIst) { mutableStateOf(config.payoutMinuteIst.toString()) }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Text("App Branding & Customization", style = MaterialTheme.typography.titleMedium, color = NavyMid)
      Text("In-app header name & logo update live immediately for all users.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
      Spacer(Modifier.height(6.dp))
      AdminInput(appName, { appName = it }, "In-App Name")
      AdminInput(appLogoUrl, { appLogoUrl = it.trim() }, "In-App Logo URL (blank = default)")
      AdminInput(upi, { upi = it.trim() }, "Deposit UPI ID")
      AdminInput(support, { support = it.trim() }, "Support Telegram URL")
      Spacer(Modifier.height(6.dp))
      Text("Trade Mode", style = MaterialTheme.typography.labelLarge, color = NavyMid)
      Spacer(Modifier.height(4.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("auto" to "Auto Live", "manual" to "Manual Fixed").forEach { (key, label) ->
          val sel = tradeMode == key
          Box(
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
              .background(if (sel) SuccessGreen else IceBlue).clickable { tradeMode = key }.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) SurfaceWhite else OceanBlue)
          }
        }
      }
      Spacer(Modifier.height(4.dp))
      AdminInput(price, { price = it }, "Base / Manual Trade Price (₹)", KeyboardType.Decimal)
      AdminInput(refBonus, { refBonus = it.filter { c -> c.isDigit() } }, "Referral Bonus (₹)", KeyboardType.Number)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(minDep, { minDep = it.filter { c -> c.isDigit() } }, "Min Dep (₹)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(maxDep, { maxDep = it.filter { c -> c.isDigit() } }, "Max Dep (₹)", KeyboardType.Number) }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(minWit, { minWit = it.filter { c -> c.isDigit() } }, "Min Wit (₹)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(maxWit, { maxWit = it.filter { c -> c.isDigit() } }, "Max Wit (₹)", KeyboardType.Number) }
      }

      HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 8.dp))
      Text("Plan Income Payout Timing", style = MaterialTheme.typography.labelLarge, color = NavyMid)
      Spacer(Modifier.height(4.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("auto" to "Automatic", "manual" to "Manual Trigger").forEach { (key, label) ->
          val sel = payoutMode == key
          Box(
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
              .background(if (sel) NavyMid else IceBlue).clickable { payoutMode = key }.padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) SurfaceWhite else OceanBlue)
          }
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(payoutHour, { payoutHour = it.filter { c -> c.isDigit() }.take(2) }, "Hour (0–23)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(payoutMinute, { payoutMinute = it.filter { c -> c.isDigit() }.take(2) }, "Minute (0–59)", KeyboardType.Number) }
      }
      Spacer(Modifier.height(8.dp))
      GradientButton(
        text = if (isBusy) "Saving..." else "Save All App Settings",
        isSuccess = true,
        enabled = !isBusy,
        onClick = {
          onSave(
            config.copy(
              appName = appName.trim().ifBlank { "Coimax" },
              appLogoUrl = appLogoUrl.trim(),
              upiId = upi.trim(),
              tradePrice = price.toDoubleOrNull() ?: config.tradePrice,
              tradeMode = tradeMode,
              refBonus = refBonus.toDoubleOrNull() ?: config.refBonus,
              minDep = minDep.toDoubleOrNull() ?: config.minDep,
              maxDep = maxDep.toDoubleOrNull() ?: config.maxDep,
              minWit = minWit.toDoubleOrNull() ?: config.minWit,
              maxWit = maxWit.toDoubleOrNull() ?: config.maxWit,
              supportTg = support.trim(),
              payoutMode = payoutMode,
              payoutHourIst = (payoutHour.toIntOrNull() ?: 0).coerceIn(0, 23),
              payoutMinuteIst = (payoutMinute.toIntOrNull() ?: 0).coerceIn(0, 59),
            )
          )
        },
        testTag = "admin_save_config_button",
      )
      Spacer(Modifier.height(8.dp))
      GradientButton(
        text = "Credit Due Plan Income Now",
        isGold = true,
        enabled = !isBusy,
        onClick = onCreditDueNow,
        testTag = "admin_credit_due_button",
      )
    }
  }
}
