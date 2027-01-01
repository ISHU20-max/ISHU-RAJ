package com.example.ui.screens.admin

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppConfig
import com.example.data.remote.ImageUploadResult
import com.example.ui.components.AnimatedLiquidSwitch
import com.example.ui.components.AnimatedPulseDot
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminPopupTab(
  config: AppConfig,
  isBusy: Boolean,
  onSave: (AppConfig) -> Unit,
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  var enabled by remember(config.popupEnabled) { mutableStateOf(config.popupEnabled) }
  var autoPopup by remember(config.popupMode) { mutableStateOf(config.popupMode != "manual") }
  var title by remember(config.popupTitle) { mutableStateOf(config.popupTitle) }
  var message by remember(config.popupMessage) { mutableStateOf(config.popupMessage) }
  var imageUrl by remember(config.popupImageUrl) { mutableStateOf(config.popupImageUrl) }
  var imageRatio by remember(config.popupImageRatio) { mutableStateOf(config.popupImageRatio.ifBlank { "16:9" }) }
  var linkUrl by remember(config.popupLinkUrl) { mutableStateOf(config.popupLinkUrl) }
  var linkLabel by remember(config.popupLinkLabel) { mutableStateOf(config.popupLinkLabel) }
  var seconds by remember(config.popupSeconds) { mutableStateOf(config.popupSeconds.toString()) }
  var validDays by remember { mutableStateOf("7") }

  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Text("Home Screen Pop-up Banner", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
    Text(
      "Show an announcement popup on Home, auto-closed after your chosen seconds and active for your chosen days.",
      style = MaterialTheme.typography.bodySmall,
      color = glass.mutedText,
    )
    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Enable Pop-up", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
        Text(if (enabled) "Visible on Home" else "Hidden from users", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
      }
      AnimatedLiquidSwitch(
        checked = enabled,
        onCheckedChange = { enabled = it },
        activeColor = SuccessGreen,
        testTag = "admin_popup_enable_switch",
      )
    }
    Spacer(Modifier.height(4.dp))
    AutoManualToggleRow(
      title = "Pop-up Delivery Mode",
      subtitle = if (autoPopup) "Auto-shows once when user opens Home" else "Manual (only on demand)",
      isAuto = autoPopup,
      onChange = { autoPopup = it },
      testTag = "admin_popup_mode_switch",
    )
    Spacer(Modifier.height(6.dp))
    AdminInput(title, { title = it }, "Pop-up Title")
    AdminInput(message, { message = it }, "Pop-up Message", singleLine = false)
    Spacer(Modifier.height(4.dp))
    AdminImageUrlAndUploadField(
      label = "Pop-up Banner Image (Optional)",
      imageUrl = imageUrl,
      onImageUrlChange = { imageUrl = it },
      ratios = ImageRatioSpecs.POPUP_BANNER,
      categoryPrefix = "popup",
      onUploadImage = onUploadImage,
      testTagPrefix = "admin_popup_image",
      initialRatio = imageRatio,
      onRatioChange = { imageRatio = it },
    )
    Spacer(Modifier.height(4.dp))
    AdminInput(
      value = linkUrl,
      onValueChange = { linkUrl = it.trim() },
      label = "Sponsor / Update Link URL (Optional, https://...)",
      keyboardType = KeyboardType.Uri,
    )
    AdminInput(
      value = linkLabel,
      onValueChange = { linkLabel = it },
      label = "Link Button Text (e.g. Join Update, Visit Sponsor)",
    )
    AdminInput(seconds, { seconds = it.filter { c -> c.isDigit() } }, "Display Duration (seconds, 2–120)", KeyboardType.Number)
    AdminInput(validDays, { validDays = it.filter { c -> c.isDigit() } }, "Active For How Many Days (0 = unlimited)", KeyboardType.Number)
    Spacer(Modifier.height(8.dp))
    GradientButton(
      text = if (isBusy) "Saving..." else "Save Pop-up Settings",
      isSuccess = true,
      isLoading = isBusy,
      enabled = !isBusy,
      onClick = {
        val days = validDays.toIntOrNull() ?: 0
        val expiresMs = if (days > 0) System.currentTimeMillis() + days * 86_400_000L else 0L
        onSave(
          config.copy(
            popupEnabled = enabled,
            popupMode = if (autoPopup) "auto" else "manual",
            popupTitle = title.trim().ifBlank { "Announcement" },
            popupMessage = message.trim(),
            popupImageUrl = imageUrl.trim(),
            popupImageRatio = imageRatio,
            popupLinkUrl = linkUrl.trim(),
            popupLinkLabel = linkLabel.trim(),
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
  val glass = LocalCoimaxGlass.current
  var msg by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Very top of Notify section: Supported Image Ratio Guide (default ratio first)
    ImageRatioGuideCard()

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Text("Send Today's Notification", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      Text(
        "Broadcast an alert to every user. Unread counts automatically appear in the red badge on the Home bell icon.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))
      AdminInput(msg, { msg = it }, "Notification Message", singleLine = false)
      Spacer(Modifier.height(10.dp))
      GradientButton(
        text = if (isBusy) "Sending..." else "Send Notification to All Users",
        isSuccess = true,
        isLoading = isBusy,
        enabled = !isBusy && msg.trim().length >= 3,
        onClick = {
          onBroadcast(msg.trim())
          msg = ""
        },
        testTag = "admin_broadcast_notify_button",
      )
    }
  }
}

@Composable
fun AdminFullConfigTab(
  config: AppConfig,
  isBusy: Boolean,
  onSave: (AppConfig) -> Unit,
  onCreditDueNow: () -> Unit,
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  var appName by remember(config.appName) { mutableStateOf(config.appName) }
  var appLogoUrl by remember(config.appLogoUrl) { mutableStateOf(config.appLogoUrl) }
  var webPortalUrl by remember(config.webPortalUrl) { mutableStateOf(config.webPortalUrl) }
  var upi by remember(config.upiId) { mutableStateOf(config.upiId) }
  var price by remember(config.tradePrice) { mutableStateOf(config.tradePrice.toString()) }
  var refBonus by remember(config.refBonus) { mutableStateOf(config.refBonus.toInt().toString()) }
  var minDep by remember(config.minDep) { mutableStateOf(config.minDep.toInt().toString()) }
  var maxDep by remember(config.maxDep) { mutableStateOf(config.maxDep.toInt().toString()) }
  var minWit by remember(config.minWit) { mutableStateOf(config.minWit.toInt().toString()) }
  var maxWit by remember(config.maxWit) { mutableStateOf(config.maxWit.toInt().toString()) }
  var support by remember(config.supportTg) { mutableStateOf(config.supportTg) }
  var payoutHour by remember(config.payoutHourIst) { mutableStateOf(config.payoutHourIst.toString()) }
  var payoutMinute by remember(config.payoutMinuteIst) { mutableStateOf(config.payoutMinuteIst.toString()) }

  // 6 Independent per-feature Auto / Manual toggles
  var payoutAuto by remember(config.payoutMode) { mutableStateOf(config.payoutMode != "manual") }
  var depositAuto by remember(config.depositMode) { mutableStateOf(config.depositMode == "auto") }
  var withdrawAuto by remember(config.withdrawMode) { mutableStateOf(config.withdrawMode == "auto") }
  var tradeAuto by remember(config.tradeMode) { mutableStateOf(config.tradeMode != "manual") }
  var popupAuto by remember(config.popupMode) { mutableStateOf(config.popupMode != "manual") }
  var notifyAuto by remember(config.notifyMode) { mutableStateOf(config.notifyMode != "manual") }
  var pgEnabled by remember(config.paymentGatewayEnabled) { mutableStateOf(config.paymentGatewayEnabled) }
  var pgUrl by remember(config.paymentGatewayUrl) { mutableStateOf(config.paymentGatewayUrl) }
  var pgLabel by remember(config.paymentGatewayLabel) { mutableStateOf(config.paymentGatewayLabel.ifBlank { "Pay Online (Card / UPI)" }) }
  var showDirectUpi by remember(config.showDirectUpiButton) { mutableStateOf(config.showDirectUpiButton) }
  var showUpiCopy by remember(config.showUpiIdCopy) { mutableStateOf(config.showUpiIdCopy) }
  var pgError by remember { mutableStateOf("") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Dedicated Per-Feature Auto / Manual Controls Card
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AnimatedPulseDot(color = SuccessBright, size = 7.dp)
        Text("Auto / Manual Controls", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Switch each module independently between Auto and Manual without affecting other modules.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))

      AutoManualToggleRow(
        title = "Plan Income Payout",
        subtitle = if (payoutAuto) "Automatic on schedule" else "Manual credit trigger",
        isAuto = payoutAuto,
        onChange = { payoutAuto = it },
        testTag = "toggle_payout_mode",
      )
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 6.dp))
      AutoManualToggleRow(
        title = "Deposit Approval",
        subtitle = if (depositAuto) "Auto-approve instantly (preview)" else "Manual admin review",
        isAuto = depositAuto,
        onChange = { depositAuto = it },
        testTag = "toggle_deposit_mode",
      )
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 6.dp))
      AutoManualToggleRow(
        title = "Withdrawal Approval",
        subtitle = if (withdrawAuto) "Auto-mark paid (preview)" else "Manual admin payout",
        isAuto = withdrawAuto,
        onChange = { withdrawAuto = it },
        testTag = "toggle_withdraw_mode",
      )
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 6.dp))
      AutoManualToggleRow(
        title = "Market Feed Mode",
        subtitle = if (tradeAuto) "Auto live market ticks (hidden from users)" else "Manual fixed rate (hidden from users)",
        isAuto = tradeAuto,
        onChange = { tradeAuto = it },
        testTag = "toggle_trade_mode",
      )
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 6.dp))
      AutoManualToggleRow(
        title = "Home Pop-up Banner",
        subtitle = if (popupAuto) "Auto-open on Home launch" else "Manual / paused",
        isAuto = popupAuto,
        onChange = { popupAuto = it },
        testTag = "toggle_popup_mode",
      )
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 6.dp))
      AutoManualToggleRow(
        title = "System Notifications",
        subtitle = if (notifyAuto) "Auto-send event alerts" else "Manual admin broadcasts only",
        isAuto = notifyAuto,
        onChange = { notifyAuto = it },
        testTag = "toggle_notify_mode",
      )
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Text("App Branding & Referral Web Portal", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      Text(
        "Name, logo, and referral website link update live immediately for all users.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(6.dp))
      AdminInput(appName, { appName = it }, "In-App Name")
      Spacer(Modifier.height(4.dp))
      AdminImageUrlAndUploadField(
        label = "App Logo (blank = default)",
        imageUrl = appLogoUrl,
        onImageUrlChange = { appLogoUrl = it },
        ratios = ImageRatioSpecs.APP_LOGO,
        categoryPrefix = "logo",
        onUploadImage = onUploadImage,
        testTagPrefix = "admin_logo_image",
      )
      Spacer(Modifier.height(4.dp))
      AdminInput(webPortalUrl, { webPortalUrl = it.trim() }, "Referral Website URL (e.g. https://your-site.netlify.app)")
      AdminInput(upi, { upi = it.trim() }, "Deposit UPI ID")
      AdminInput(support, { support = it.trim() }, "Support Telegram URL")
      AdminInput(price, { price = it }, "Base / Manual Market Rate (₹)", KeyboardType.Decimal)
      AdminInput(refBonus, { refBonus = it.filter { c -> c.isDigit() } }, "Referral Bonus (₹)", KeyboardType.Number)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(minDep, { minDep = it.filter { c -> c.isDigit() } }, "Min Dep (₹)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(maxDep, { maxDep = it.filter { c -> c.isDigit() } }, "Max Dep (₹)", KeyboardType.Number) }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(minWit, { minWit = it.filter { c -> c.isDigit() } }, "Min Wit (₹)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(maxWit, { maxWit = it.filter { c -> c.isDigit() } }, "Max Wit (₹)", KeyboardType.Number) }
      }

      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 8.dp))
      Text("Scheduled Payout Time (24h)", style = MaterialTheme.typography.labelLarge, color = glass.titleText)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f)) { AdminInput(payoutHour, { payoutHour = it.filter { c -> c.isDigit() }.take(2) }, "Hour (0–23)", KeyboardType.Number) }
        Box(Modifier.weight(1f)) { AdminInput(payoutMinute, { payoutMinute = it.filter { c -> c.isDigit() }.take(2) }, "Minute (0–59)", KeyboardType.Number) }
      }
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Payment Gateway Link", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
          Text(
            if (pgEnabled) "Visible in App & Website Deposit screen" else "Hidden (only UPI QR active)",
            style = MaterialTheme.typography.bodySmall,
            color = glass.mutedText,
          )
        }
        AnimatedLiquidSwitch(
          checked = pgEnabled,
          onCheckedChange = { pgEnabled = it; pgError = "" },
          testTag = "toggle_payment_gateway",
        )
      }
      Spacer(Modifier.height(6.dp))
      AdminInput(
        value = pgUrl,
        onValueChange = { pgUrl = it.trim(); pgError = "" },
        label = "Gateway URL (https://rzp.io/...)",
      )
      AdminInput(
        value = pgLabel,
        onValueChange = { pgLabel = it },
        label = "Button Label",
      )
      Text(
        "Paste any HTTPS payment link. Users pay online and submit their UTR / Payment ID for admin approval.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      if (pgError.isNotBlank()) {
        Spacer(Modifier.height(4.dp))
        Text(pgError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }

      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Pay Directly via UPI App", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
          Text(
            if (showDirectUpi) "Shown in App & Website Deposit screen" else "Hidden from users",
            style = MaterialTheme.typography.bodySmall,
            color = glass.mutedText,
          )
        }
        AnimatedLiquidSwitch(
          checked = showDirectUpi,
          onCheckedChange = { showDirectUpi = it },
          testTag = "toggle_show_direct_upi",
        )
      }
      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("UPI ID & Copy Box", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
          Text(
            if (showUpiCopy) "Shown in App & Website Deposit screen" else "Hidden from users",
            style = MaterialTheme.typography.bodySmall,
            color = glass.mutedText,
          )
        }
        AnimatedLiquidSwitch(
          checked = showUpiCopy,
          onCheckedChange = { showUpiCopy = it },
          testTag = "toggle_show_upi_copy",
        )
      }

      Spacer(Modifier.height(10.dp))
      GradientButton(
        text = if (isBusy) "Saving..." else "Save All App Settings",
        isSuccess = true,
        isLoading = isBusy,
        enabled = !isBusy,
        onClick = {
          val cleanPgUrl = pgUrl.trim()
          if (pgEnabled && !cleanPgUrl.startsWith("https://", ignoreCase = true)) {
            pgError = "Enter a valid https:// payment gateway link before turning ON."
            return@GradientButton
          }
          if (cleanPgUrl.isNotBlank() && !cleanPgUrl.startsWith("https://", ignoreCase = true)) {
            pgError = "Payment gateway link must start with https://"
            return@GradientButton
          }
          pgError = ""
          onSave(
            config.copy(
              appName = appName.trim().ifBlank { "Coimax" },
              appLogoUrl = appLogoUrl.trim(),
              webPortalUrl = webPortalUrl.trim(),
              upiId = upi.trim(),
              tradePrice = price.toDoubleOrNull() ?: config.tradePrice,
              tradeMode = if (tradeAuto) "auto" else "manual",
              refBonus = refBonus.toDoubleOrNull() ?: config.refBonus,
              minDep = minDep.toDoubleOrNull() ?: config.minDep,
              maxDep = maxDep.toDoubleOrNull() ?: config.maxDep,
              minWit = minWit.toDoubleOrNull() ?: config.minWit,
              maxWit = maxWit.toDoubleOrNull() ?: config.maxWit,
              supportTg = support.trim(),
              payoutMode = if (payoutAuto) "auto" else "manual",
              payoutHourIst = (payoutHour.toIntOrNull() ?: 0).coerceIn(0, 23),
              payoutMinuteIst = (payoutMinute.toIntOrNull() ?: 0).coerceIn(0, 59),
              depositMode = if (depositAuto) "auto" else "manual",
              withdrawMode = if (withdrawAuto) "auto" else "manual",
              popupMode = if (popupAuto) "auto" else "manual",
              notifyMode = if (notifyAuto) "auto" else "manual",
              paymentGatewayEnabled = pgEnabled,
              paymentGatewayUrl = cleanPgUrl,
              paymentGatewayLabel = pgLabel.trim().ifBlank { "Pay Online (Card / UPI)" },
              showDirectUpiButton = showDirectUpi,
              showUpiIdCopy = showUpiCopy,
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

@Composable
private fun AutoManualToggleRow(
  title: String,
  subtitle: String,
  isAuto: Boolean,
  onChange: (Boolean) -> Unit,
  testTag: String,
) {
  val glass = LocalCoimaxGlass.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isAuto) SuccessGreen.copy(alpha = 0.16f) else glass.chipBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = if (isAuto) "AUTO" else "MANUAL",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isAuto) SuccessGreen else glass.accentText,
          )
        }
      }
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = "Manual",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (!isAuto) FontWeight.ExtraBold else FontWeight.Normal),
        color = if (!isAuto) glass.accentText else glass.mutedText,
      )
      AnimatedLiquidSwitch(
        checked = isAuto,
        onCheckedChange = onChange,
        activeColor = SuccessGreen,
        inactiveColor = glass.accentBright.copy(alpha = if (glass.isDark) 0.35f else 0.45f),
        checkedIcon = Icons.Filled.AutoMode,
        uncheckedIcon = Icons.Filled.TouchApp,
        testTag = testTag,
      )
      Text(
        text = "Auto",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isAuto) FontWeight.ExtraBold else FontWeight.Normal),
        color = if (isAuto) SuccessGreen else glass.mutedText,
      )
    }
  }
}
