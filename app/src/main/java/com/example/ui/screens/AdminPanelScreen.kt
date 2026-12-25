package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.BackendMode
import com.example.data.model.RequestStatus
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.BackendStatusChip
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerLight
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceTint
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@Composable
fun AdminPanelScreen(
  state: CoimaxUiState,
  onBack: () -> Unit,
  onPrepare: () -> Unit,
  onClaimOrUnlock: (String) -> Unit,
  onLock: () -> Unit,
  onRefresh: () -> Unit,
  onReviewDeposit: (String, Boolean) -> Unit,
  onReviewWithdraw: (String, Boolean) -> Unit,
  onUpdateConfig: (AppConfig) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var passcode by remember { mutableStateOf("") }

  LaunchedEffect(Unit) { onPrepare() }

  Column(modifier = Modifier.fillMaxSize()) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 8.dp))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SurfaceWhite)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(20.dp))
          Text("Admin Panel", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = SurfaceWhite)
        }
        if (state.isAdminUnlocked) {
          IconButton(onClick = onRefresh, modifier = Modifier.testTag("admin_refresh_button")) {
            Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = SurfaceWhite)
          }
        } else {
          Spacer(Modifier.size(48.dp))
        }
      }
      Spacer(Modifier.height(10.dp))
    }

    if (!state.isAdminUnlocked) {
      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = SkyPrimary, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(10.dp))
            Text(
              text =
                when {
                  state.backendMode == BackendMode.SUPABASE_LIVE -> "Server Admin Check"
                  state.adminNeedsSetup -> "Set Admin Passcode"
                  else -> "Unlock Admin Panel"
                },
              style = MaterialTheme.typography.titleLarge,
              color = NavyMid,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text =
                when {
                  state.backendMode == BackendMode.SUPABASE_LIVE ->
                    "Access is verified server-side via Supabase RLS (profiles.role = 'admin')."
                  state.adminNeedsSetup ->
                    "First-time preview setup: create a local passcode (min 6 chars, stored PBKDF2-hashed)."
                  else ->
                    "Enter your admin passcode to manage deposits, withdrawals, and live config."
                },
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            if (state.backendMode == BackendMode.LOCAL_PREVIEW) {
              OutlinedTextField(
                value = passcode,
                onValueChange = { passcode = it },
                label = { Text(if (state.adminNeedsSetup) "Create passcode" else "Admin passcode") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
                modifier = Modifier.fillMaxWidth().testTag("admin_passcode_input"),
              )
              if (state.adminError.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(state.adminError, style = MaterialTheme.typography.bodySmall, color = DangerRed)
              }
              Spacer(Modifier.height(12.dp))
              GradientButton(
                text = if (state.adminNeedsSetup) "Claim & Enter Admin" else "Unlock Panel",
                enabled = !state.isBusy,
                onClick = { onClaimOrUnlock(passcode) },
                testTag = "admin_unlock_button",
              )
            } else {
              if (state.adminError.isNotBlank()) {
                Text(state.adminError, style = MaterialTheme.typography.bodySmall, color = DangerRed, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
              }
              GradientButton(text = "Retry Verification", onClick = onPrepare, testTag = "admin_retry_button")
            }
          }
        }
      }
      return@Column
    }

    // Tabs row
    val tabs = listOf("Overview", "Deposits", "Withdraws", "Config")
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        val selected = selectedTab == idx
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .background(if (selected) Brush.linearGradient(listOf(SkyPrimary, NavyMid)) else Brush.linearGradient(listOf(IceBlue, IceBlue)))
              .clickable { selectedTab = idx }
              .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = if (selected) SurfaceWhite else OceanBlue)
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (selectedTab) {
        0 -> {
          item {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("System Status", style = MaterialTheme.typography.titleMedium, color = NavyMid)
                BackendStatusChip(mode = state.backendMode)
              }
              Spacer(Modifier.height(8.dp))
              Text("Supabase URL: ${state.supabaseUrlDisplay}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
              if (state.backendMode == BackendMode.LOCAL_PREVIEW) {
                Spacer(Modifier.height(6.dp))
                Text(
                  "Add SUPABASE_ANON_KEY (your public anon/publishable key — never service_role) in AI Studio Secrets and run supabase/schema.sql to connect this app and admin panel to your live Supabase database.",
                  style = MaterialTheme.typography.bodySmall,
                  color = OceanBlue,
                )
              }
              Spacer(Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Users", "${state.adminOverview.totalUsers}", Modifier.weight(1f))
                StatBox("Active Plans", "${state.adminOverview.activePlans}", Modifier.weight(1f))
              }
              Spacer(Modifier.height(8.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox("Pending Dep.", "${state.adminOverview.pendingDeposits}", Modifier.weight(1f))
                StatBox("Pending Wit.", "${state.adminOverview.pendingWithdrawals}", Modifier.weight(1f))
              }
              Spacer(Modifier.height(8.dp))
              StatBox("Approved Deposits Total", CoimaxFormat.rupee(state.adminOverview.totalApprovedDeposits), Modifier.fillMaxWidth())
              Spacer(Modifier.height(12.dp))
              GradientButton(text = "Lock Admin Panel", isDanger = true, onClick = onLock, testTag = "admin_lock_button")
            }
          }
        }
        1 -> {
          if (state.adminDeposits.isEmpty()) {
            item {
              GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("No deposit requests yet.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
              }
            }
          } else {
            items(state.adminDeposits, key = { it.id }) { dep ->
              GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${dep.userName} (${dep.userUid})", style = MaterialTheme.typography.titleSmall, color = NavyMid)
                    Text(CoimaxFormat.rupee(dep.amount), style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                  }
                  StatusPill(dep.status.raw)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("UTR: ${dep.utr}", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.weight(1f))
                  IconButton(onClick = { copyToClipboard(context, "UTR", dep.utr) }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = OceanBlue, modifier = Modifier.size(16.dp))
                  }
                }
                if (dep.status == RequestStatus.PENDING) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GradientButton("Approve", isSuccess = true, enabled = !state.isBusy, onClick = { onReviewDeposit(dep.id, true) }, modifier = Modifier.weight(1f))
                    GradientButton("Reject", isDanger = true, enabled = !state.isBusy, onClick = { onReviewDeposit(dep.id, false) }, modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
        2 -> {
          if (state.adminWithdrawals.isEmpty()) {
            item {
              GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("No withdrawal requests yet.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
              }
            }
          } else {
            items(state.adminWithdrawals, key = { it.id }) { wit ->
              GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${wit.userName} (${wit.userUid})", style = MaterialTheme.typography.titleSmall, color = NavyMid)
                    Text(CoimaxFormat.rupee(wit.amount), style = MaterialTheme.typography.titleLarge, color = DangerRed)
                  }
                  StatusPill(wit.status.raw)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("UPI: ${wit.upiId}", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.weight(1f))
                  IconButton(onClick = { copyToClipboard(context, "UPI", wit.upiId) }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = OceanBlue, modifier = Modifier.size(16.dp))
                  }
                }
                if (wit.status == RequestStatus.PENDING) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GradientButton("Mark Paid", isSuccess = true, enabled = !state.isBusy, onClick = { onReviewWithdraw(wit.id, true) }, modifier = Modifier.weight(1f))
                    GradientButton("Reject & Refund", isDanger = true, enabled = !state.isBusy, onClick = { onReviewWithdraw(wit.id, false) }, modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
        3 -> {
          item {
            AdminConfigForm(
              config = state.config,
              isBusy = state.isBusy,
              onSave = onUpdateConfig,
            )
          }
        }
      }
      item { Spacer(Modifier.height(90.dp)) }
    }
  }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.clip(RoundedCornerShape(14.dp)).background(IceTint).padding(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = OceanBlue)
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
  }
}

@Composable
private fun AdminConfigForm(
  config: AppConfig,
  isBusy: Boolean,
  onSave: (AppConfig) -> Unit,
) {
  var upi by remember(config.upiId) { mutableStateOf(config.upiId) }
  var price by remember(config.tradePrice) { mutableStateOf(config.tradePrice.toString()) }
  var refBonus by remember(config.refBonus) { mutableStateOf(config.refBonus.toInt().toString()) }
  var dailyRate by remember(config.planDailyRate) { mutableStateOf((config.planDailyRate * 100).toString()) }
  var planDays by remember(config.planDays) { mutableStateOf(config.planDays.toString()) }
  var minDep by remember(config.minDep) { mutableStateOf(config.minDep.toInt().toString()) }
  var minWit by remember(config.minWit) { mutableStateOf(config.minWit.toInt().toString()) }
  var support by remember(config.supportTg) { mutableStateOf(config.supportTg) }

  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Text("Platform Settings", style = MaterialTheme.typography.titleMedium, color = NavyMid)
    Spacer(Modifier.height(10.dp))
    ConfigField(upi, { upi = it }, "Deposit UPI ID")
    ConfigField(price, { price = it }, "Live Trade Price (₹)", KeyboardType.Decimal)
    ConfigField(refBonus, { refBonus = it }, "Referral Bonus (₹)", KeyboardType.Number)
    ConfigField(dailyRate, { dailyRate = it }, "Plan Daily Rate (%)", KeyboardType.Decimal)
    ConfigField(planDays, { planDays = it }, "Plan Duration (days)", KeyboardType.Number)
    ConfigField(minDep, { minDep = it }, "Min Deposit (₹)", KeyboardType.Number)
    ConfigField(minWit, { minWit = it }, "Min Withdrawal (₹)", KeyboardType.Number)
    ConfigField(support, { support = it }, "Support Telegram URL")
    HorizontalDivider(color = DividerLight, modifier = Modifier.padding(vertical = 8.dp))
    GradientButton(
      text = if (isBusy) "Saving..." else "Save Settings",
      enabled = !isBusy,
      onClick = {
        onSave(
          AppConfig(
            upiId = upi.trim(),
            tradePrice = price.toDoubleOrNull() ?: config.tradePrice,
            refBonus = refBonus.toDoubleOrNull() ?: config.refBonus,
            planDailyRate = (dailyRate.toDoubleOrNull() ?: (config.planDailyRate * 100)) / 100.0,
            planDays = planDays.toIntOrNull() ?: config.planDays,
            minDep = minDep.toDoubleOrNull() ?: config.minDep,
            maxDep = config.maxDep,
            minWit = minWit.toDoubleOrNull() ?: config.minWit,
            maxWit = config.maxWit,
            supportTg = support.trim(),
          )
        )
      },
      testTag = "admin_save_config_button",
    )
  }
}

@Composable
private fun ConfigField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType = KeyboardType.Text,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(12.dp),
    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
  )
}
