package com.example.ui.screens.admin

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.GatewayConfigStatus
import com.example.ui.components.AnimatedLiquidSwitch
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminGatewayKeysCard(
  gatewayConfig: GatewayConfigStatus,
  isBusy: Boolean,
  isLiveBackend: Boolean,
  errorText: String,
  onSave: (
    providerName: String,
    apiBaseUrl: String,
    payinEnabled: Boolean,
    payoutEnabled: Boolean,
    payinKey: String,
    payoutKey: String,
    webhookSecret: String,
  ) -> Unit,
  onClearKeys: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  var providerName by remember(gatewayConfig.providerName) {
    mutableStateOf(gatewayConfig.providerName.ifBlank { "TTPay" })
  }
  var apiBaseUrl by remember(gatewayConfig.apiBaseUrl) {
    mutableStateOf(gatewayConfig.apiBaseUrl)
  }
  var payinEnabled by remember(gatewayConfig.payinEnabled) {
    mutableStateOf(gatewayConfig.payinEnabled)
  }
  var payoutEnabled by remember(gatewayConfig.payoutEnabled) {
    mutableStateOf(gatewayConfig.payoutEnabled)
  }

  // Write-only masked inputs: never prefilled with stored secrets
  var payinKeyInput by remember { mutableStateOf("") }
  var payoutKeyInput by remember { mutableStateOf("") }
  var webhookSecretInput by remember { mutableStateOf("") }
  var localError by remember { mutableStateOf("") }
  var showClearConfirm by remember { mutableStateOf(false) }

  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Key,
        contentDescription = null,
        tint = glass.accentPrimary,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = "Payment Gateway API Keys",
        style = MaterialTheme.typography.titleMedium,
        color = glass.titleText,
      )
    }
    Spacer(Modifier.height(4.dp))
    Text(
      text = "Keys are stored in a locked admin-only table on Supabase (never inside the APK or website). Leave a key blank to keep the existing saved key.",
      style = MaterialTheme.typography.bodySmall,
      color = glass.mutedText,
    )

    if (!isLiveBackend) {
      Spacer(Modifier.height(8.dp))
      Text(
        text = "Connect live Supabase backend and run upgrade_v2_10_gateway_keys.sql to manage server keys.",
        style = MaterialTheme.typography.bodySmall,
        color = DangerRed,
      )
    } else if (errorText.isNotBlank()) {
      Spacer(Modifier.height(8.dp))
      Text(
        text = errorText,
        style = MaterialTheme.typography.bodySmall,
        color = DangerRed,
      )
    }

    Spacer(Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      KeyStatusBadge(
        label = "Pay-in",
        isSaved = gatewayConfig.hasPayinKey,
        tail = gatewayConfig.payinKeyTail,
        modifier = Modifier.weight(1f),
      )
      KeyStatusBadge(
        label = "Pay-out",
        isSaved = gatewayConfig.hasPayoutKey,
        tail = gatewayConfig.payoutKeyTail,
        modifier = Modifier.weight(1f),
      )
      KeyStatusBadge(
        label = "Webhook",
        isSaved = gatewayConfig.hasWebhookSecret,
        tail = gatewayConfig.webhookSecretTail,
        modifier = Modifier.weight(1f),
      )
    }

    Spacer(Modifier.height(10.dp))
    GatewayPlainField(
      value = providerName,
      onValueChange = { providerName = it; localError = "" },
      label = "Provider Name (e.g. TTPay)",
      testTag = "gateway_provider_input",
    )
    Spacer(Modifier.height(6.dp))
    GatewayPlainField(
      value = apiBaseUrl,
      onValueChange = { apiBaseUrl = it.trim(); localError = "" },
      label = "API Base URL (https://ttpay.buzz/api/public)",
      keyboardType = KeyboardType.Uri,
      testTag = "gateway_base_url_input",
    )

    HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 8.dp))

    GatewaySecretField(
      value = payinKeyInput,
      onValueChange = { payinKeyInput = it; localError = "" },
      label = if (gatewayConfig.hasPayinKey) {
        "Replace Pay-in Key (saved ••••${gatewayConfig.payinKeyTail})"
      } else {
        "Pay-in API Key"
      },
      testTag = "gateway_payin_key_input",
    )
    Spacer(Modifier.height(6.dp))
    GatewaySecretField(
      value = payoutKeyInput,
      onValueChange = { payoutKeyInput = it; localError = "" },
      label = if (gatewayConfig.hasPayoutKey) {
        "Replace Pay-out Key (saved ••••${gatewayConfig.payoutKeyTail})"
      } else {
        "Pay-out API Key"
      },
      testTag = "gateway_payout_key_input",
    )
    Spacer(Modifier.height(6.dp))
    GatewaySecretField(
      value = webhookSecretInput,
      onValueChange = { webhookSecretInput = it; localError = "" },
      label = if (gatewayConfig.hasWebhookSecret) {
        "Replace Webhook Secret (saved ••••${gatewayConfig.webhookSecretTail})"
      } else {
        "Webhook Secret"
      },
      testTag = "gateway_webhook_secret_input",
    )

    HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Enable Pay-in Gateway", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
        Text(
          if (payinEnabled) "Active (requires docs endpoint setup)" else "Paused",
          style = MaterialTheme.typography.bodySmall,
          color = glass.mutedText,
        )
      }
      AnimatedLiquidSwitch(
        checked = payinEnabled,
        onCheckedChange = { payinEnabled = it },
        activeColor = SuccessGreen,
        testTag = "gateway_payin_switch",
      )
    }
    Spacer(Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Enable Pay-out Gateway", style = MaterialTheme.typography.titleSmall, color = glass.titleText)
        Text(
          if (payoutEnabled) "Active (requires docs endpoint setup)" else "Paused",
          style = MaterialTheme.typography.bodySmall,
          color = glass.mutedText,
        )
      }
      AnimatedLiquidSwitch(
        checked = payoutEnabled,
        onCheckedChange = { payoutEnabled = it },
        activeColor = SuccessGreen,
        testTag = "gateway_payout_switch",
      )
    }

    if (localError.isNotBlank()) {
      Spacer(Modifier.height(6.dp))
      Text(localError, style = MaterialTheme.typography.bodySmall, color = DangerRed)
    }

    Spacer(Modifier.height(10.dp))
    GradientButton(
      text = if (isBusy) "Saving..." else "Save API Settings",
      isSuccess = true,
      isLoading = isBusy,
      enabled = !isBusy && isLiveBackend,
      onClick = {
        val cleanUrl = apiBaseUrl.trim()
        if (cleanUrl.isNotBlank() && !cleanUrl.startsWith("https://", ignoreCase = true)) {
          localError = "API Base URL must start with https://"
          return@GradientButton
        }
        if ((payinEnabled || payoutEnabled) && cleanUrl.isBlank()) {
          localError = "Enter the https:// API Base URL before turning gateway ON."
          return@GradientButton
        }
        localError = ""
        val pIn = payinKeyInput.trim()
        val pOut = payoutKeyInput.trim()
        val wh = webhookSecretInput.trim()
        payinKeyInput = ""
        payoutKeyInput = ""
        webhookSecretInput = ""
        onSave(
          providerName.trim().ifBlank { "TTPay" },
          cleanUrl,
          payinEnabled,
          payoutEnabled,
          pIn,
          pOut,
          wh,
        )
      },
      testTag = "gateway_save_button",
    )

    Spacer(Modifier.height(8.dp))
    GradientButton(
      text = "Clear / Remove All Keys",
      isDanger = true,
      enabled = !isBusy && isLiveBackend && (
        gatewayConfig.hasPayinKey ||
          gatewayConfig.hasPayoutKey ||
          gatewayConfig.hasWebhookSecret ||
          gatewayConfig.payinEnabled ||
          gatewayConfig.payoutEnabled
      ),
      onClick = { showClearConfirm = true },
      testTag = "gateway_clear_button",
    )
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Remove All Gateway Keys?") },
      text = {
        Text(
          "This immediately wipes the saved Pay-in key, Pay-out key, and Webhook secret from Supabase and turns both gateway toggles OFF. You can add new keys anytime later.",
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearConfirm = false
            payinKeyInput = ""
            payoutKeyInput = ""
            webhookSecretInput = ""
            onClearKeys()
          },
          modifier = Modifier.testTag("gateway_clear_confirm_button"),
        ) {
          Text("Remove Keys", color = DangerRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun KeyStatusBadge(
  label: String,
  isSaved: Boolean,
  tail: String,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val bg = if (isSaved) SuccessGreen.copy(alpha = 0.14f) else glass.subtleBg
  val fg = if (isSaved) SuccessGreen else glass.mutedText
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(10.dp))
      .background(bg)
      .padding(horizontal = 6.dp, vertical = 6.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.titleText,
      )
      Text(
        text = if (isSaved) "••••${tail.ifBlank { "OK" }}" else "Not set",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = fg,
      )
    }
  }
}

@Composable
private fun GatewayPlainField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  testTag: String,
) {
  val glass = LocalCoimaxGlass.current
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(14.dp),
    colors = OutlinedTextFieldDefaults.colors(
      unfocusedContainerColor = glass.inputBg,
      focusedContainerColor = glass.inputBg,
      unfocusedBorderColor = glass.border,
      focusedBorderColor = glass.accentPrimary,
      focusedTextColor = glass.titleText,
      unfocusedTextColor = glass.titleText,
    ),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
private fun GatewaySecretField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  testTag: String,
) {
  val glass = LocalCoimaxGlass.current
  var visible by remember { mutableStateOf(false) }
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
    trailingIcon = {
      IconButton(onClick = { visible = !visible }) {
        Icon(
          imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
          contentDescription = if (visible) "Hide key" else "Show key",
          tint = glass.mutedText,
          modifier = Modifier.size(18.dp),
        )
      }
    },
    shape = RoundedCornerShape(14.dp),
    colors = OutlinedTextFieldDefaults.colors(
      unfocusedContainerColor = glass.inputBg,
      focusedContainerColor = glass.inputBg,
      unfocusedBorderColor = glass.border,
      focusedBorderColor = glass.accentPrimary,
      focusedTextColor = glass.titleText,
      unfocusedTextColor = glass.titleText,
    ),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  )
}
