package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import android.net.Uri
import com.example.data.model.AppConfig
import com.example.data.model.BackendMode
import com.example.data.model.PlanSpec
import com.example.data.model.RequestStatus
import com.example.data.remote.ImageUploadResult
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.BackendStatusChip
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.screens.admin.AdminFullConfigTab
import com.example.ui.screens.admin.AdminGatewayKeysCard
import com.example.ui.screens.admin.AdminNotifyTab
import com.example.ui.screens.admin.AdminPlansContent
import com.example.ui.screens.admin.AdminPopupTab
import com.example.ui.screens.admin.AdminUiStudioTab
import com.example.ui.screens.admin.AdminUsersContent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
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
  onUpsertPlan: (PlanSpec) -> Unit,
  onDeletePlan: (String) -> Unit,
  onReorderPlans: (List<PlanSpec>) -> Unit,
  onBroadcastNotification: (String) -> Unit,
  onCreditDueIncomeNow: () -> Unit,
  onUpdateConfig: (AppConfig) -> Unit,
  onSaveGatewayConfig: (String, String, Boolean, Boolean, String, String, String) -> Unit,
  onClearGatewayKeys: () -> Unit,
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
  onToggleDarkMode: (() -> Unit)? = null,
) {
  val glass = LocalCoimaxGlass.current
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
          Text("Admin Control Center", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = SurfaceWhite)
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
            Icon(Icons.Filled.Lock, contentDescription = null, tint = glass.accentPrimary, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(10.dp))
            Text(
              text = when {
                state.backendMode == BackendMode.SUPABASE_LIVE -> "Server Admin Check"
                state.adminNeedsSetup -> "Set Admin Passcode"
                else -> "Unlock Admin Panel"
              },
              style = MaterialTheme.typography.titleLarge,
              color = glass.titleText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = when {
                state.backendMode == BackendMode.SUPABASE_LIVE -> "Access is verified server-side via Supabase RLS."
                state.adminNeedsSetup -> "First-time preview setup: create a local passcode (min 6 chars)."
                else -> "Enter your admin passcode to manage users, plans, pop-ups & payouts."
              },
              style = MaterialTheme.typography.bodySmall,
              color = glass.mutedText,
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
                colors = OutlinedTextFieldDefaults.colors(
                  unfocusedContainerColor = glass.inputBg,
                  focusedContainerColor = glass.inputBg,
                  unfocusedBorderColor = glass.border,
                  focusedBorderColor = glass.accentPrimary,
                  focusedTextColor = glass.titleText,
                  unfocusedTextColor = glass.titleText,
                ),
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

    val tabs = listOf("Overview", "Users", "Deposits", "Withdraws", "Plans", "Pop-up", "Notify", "Config", "UI Studio")
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      tabs.forEachIndexed { idx, label ->
        val selected = selectedTab == idx
        Box(
          modifier = Modifier.testTag("admin_tab_${label.lowercase()}")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Brush.linearGradient(listOf(glass.accentBright, glass.accentDeep)) else Brush.linearGradient(listOf(glass.chipBg, glass.chipBg)))
            .clickable { selectedTab = idx }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = if (selected) SurfaceWhite else glass.accentText)
        }
      }
    }

    PullToRefreshBox(
      isRefreshing = state.isRefreshing,
      onRefresh = onRefresh,
      modifier = Modifier.fillMaxSize(),
    ) {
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
                  Text("System Status", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
                  BackendStatusChip(mode = state.backendMode)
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
          1 -> item { AdminUsersContent(users = state.adminUsers) }
          2 -> {
            if (state.adminDeposits.isEmpty()) {
              item { GlassCard(Modifier.fillMaxWidth()) { Text("No deposit requests yet.", color = glass.mutedText) } }
            } else {
              items(state.adminDeposits, key = { it.id }) { dep ->
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${dep.userName} · UID: ${dep.userUid}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
                      Text(CoimaxFormat.rupee(dep.amount), style = MaterialTheme.typography.titleLarge, color = SuccessGreen)
                    }
                    StatusPill(dep.status.raw)
                  }
                  Spacer(Modifier.height(6.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("UTR: ${dep.utr}", style = MaterialTheme.typography.bodySmall, color = glass.mutedText, modifier = Modifier.weight(1f))
                    IconButton(onClick = { copyToClipboard(context, "UTR", dep.utr) }) {
                      Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = glass.accentText, modifier = Modifier.size(16.dp))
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
          3 -> {
            if (state.adminWithdrawals.isEmpty()) {
              item { GlassCard(Modifier.fillMaxWidth()) { Text("No withdrawal requests yet.", color = glass.mutedText) } }
            } else {
              items(state.adminWithdrawals, key = { it.id }) { wit ->
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${wit.userName} · UID: ${wit.userUid}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
                      Text(CoimaxFormat.rupee(wit.amount), style = MaterialTheme.typography.titleLarge, color = DangerRed)
                    }
                    StatusPill(wit.status.raw)
                  }
                  Spacer(Modifier.height(6.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("UPI: ${wit.upiId}", style = MaterialTheme.typography.bodySmall, color = glass.mutedText, modifier = Modifier.weight(1f))
                    IconButton(onClick = { copyToClipboard(context, "UPI", wit.upiId) }) {
                      Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy), tint = glass.accentText, modifier = Modifier.size(16.dp))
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
          4 -> item { AdminPlansContent(state.catalogPlans, state.isBusy, onUpsertPlan, onDeletePlan, onReorderPlans, onUploadImage) }
          5 -> item { AdminPopupTab(state.config, state.isBusy, onUpdateConfig, onUploadImage) }
          6 -> item { AdminNotifyTab(state.isBusy, onBroadcastNotification) }
          7 -> {
            item { AdminFullConfigTab(state.config, state.isBusy, onUpdateConfig, onCreditDueIncomeNow, onUploadImage) }
            item {
              AdminGatewayKeysCard(
                gatewayConfig = state.gatewayConfig,
                isBusy = state.isBusy,
                isLiveBackend = state.backendMode == BackendMode.SUPABASE_LIVE,
                errorText = state.gatewayError,
                onSave = onSaveGatewayConfig,
                onClearKeys = onClearGatewayKeys,
              )
            }
          }
          8 -> item { AdminUiStudioTab(state.config, state.darkMode, state.isBusy, onToggleDarkMode, onUpdateConfig) }
        }
        item { Spacer(Modifier.height(96.dp)) }
      }
    }
  }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(
    modifier = modifier.clip(RoundedCornerShape(14.dp)).background(glass.subtleBg).padding(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = glass.accentText)
    Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
  }
}
