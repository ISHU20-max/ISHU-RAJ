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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RequestStatus
import com.example.data.repository.HistoryStatusHelper
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val filters = listOf("All", "Deposits", "Withdraws", "Plans", "Income", "Trades")
  var selectedFilter by remember { mutableStateOf("All") }

  val filtered = remember(state.ledger, selectedFilter) {
    state.ledger.filter { e ->
      val t = e.title.lowercase()
      when (selectedFilter) {
        "Deposits" -> t.contains("deposit")
        "Withdraws" -> t.contains("withdraw")
        "Plans" -> t.contains("bought") || t.contains("plan")
        "Income" -> t.contains("return") || t.contains("income") || t.contains("scratch") || t.contains("referral") || t.contains("bonus")
        "Trades" -> t.contains("buy ") || t.contains("sell ") || t.contains("coin")
        else -> true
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
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
    ) {
      item {
        SectionHeader(title = "History", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          filters.forEach { label ->
            val selected = selectedFilter == label
            Box(
              modifier = Modifier.testTag("history_filter_${label.lowercase()}")
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .background(if (selected) NavyMid else IceBlue)
                .clickable { selectedFilter = label }
                .padding(horizontal = 14.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) SurfaceWhite else OceanBlue)
            }
          }
        }
        Spacer(Modifier.height(6.dp))
      }

      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 22.dp) {
          if (filtered.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
              Text("No $selectedFilter records yet", style = MaterialTheme.typography.titleSmall, color = TextMuted)
              Text("Swipe down anytime to refresh your latest history.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
          } else {
            filtered.forEachIndexed { idx, entry ->
              val resolvedStatus = HistoryStatusHelper.resolve(entry.title, entry.status, entry.amount)
              val iconBg =
                when (resolvedStatus) {
                  RequestStatus.PENDING -> GoldSoftBg
                  RequestStatus.REJECTED -> DangerSoft
                  RequestStatus.APPROVED -> if (entry.amount >= 0) SuccessSoft else IceBlue
                  null -> IceBlue
                }
              val iconTint =
                when (resolvedStatus) {
                  RequestStatus.PENDING -> GoldTextDark
                  RequestStatus.REJECTED -> DangerRed
                  RequestStatus.APPROVED -> if (entry.amount >= 0) SuccessGreen else OceanBlue
                  null -> OceanBlue
                }
              val iconVec =
                when {
                  resolvedStatus == RequestStatus.PENDING -> Icons.Filled.Schedule
                  entry.amount >= 0 -> Icons.Filled.ArrowDownward
                  else -> Icons.Filled.ArrowUpward
                }

              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier.size(38.dp).clip(CircleShape).background(iconBg),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(iconVec, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = when (resolvedStatus) {
                      RequestStatus.PENDING -> GoldTextDark
                      RequestStatus.REJECTED -> DangerRed
                      else -> NavyMid
                    },
                  )
                  if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                  }
                  Text(CoimaxFormat.dateTime(entry.createdAtMs), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  if (entry.amount != 0.0) {
                    val prefix = if (entry.amount > 0) "+" else "−"
                    Text(
                      text = "$prefix${CoimaxFormat.rupee(kotlin.math.abs(entry.amount))}",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                      color = when {
                        resolvedStatus == RequestStatus.PENDING -> GoldTextDark
                        resolvedStatus == RequestStatus.REJECTED -> TextMuted
                        entry.amount > 0 -> SuccessGreen
                        else -> DangerRed
                      },
                    )
                  }
                  if (resolvedStatus != null) {
                    StatusPill(resolvedStatus.raw)
                  }
                }
              }
              if (idx < filtered.lastIndex) HorizontalDivider(color = DividerLight)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onMarkAllRead: () -> Unit,
  onBack: () -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  LaunchedEffect(state.notifications.size) {
    if (state.unreadNotificationsCount > 0) onMarkAllRead()
  }

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
    ) {
      item {
        SectionHeader(title = "Notifications", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(6.dp))
      }
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 22.dp) {
          if (state.notifications.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
              Text("No notifications", style = MaterialTheme.typography.titleSmall, color = TextMuted)
            }
          } else {
            state.notifications.forEachIndexed { idx, item ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (!item.isRead) {
                  Box(modifier = Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(DangerRed))
                } else {
                  Box(modifier = Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(SkyPrimary.copy(alpha = 0.25f)))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(item.message, style = MaterialTheme.typography.bodyLarge, color = NavyMid)
                  Text(CoimaxFormat.dateTime(item.createdAtMs), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
              }
              if (idx < state.notifications.lastIndex) HorizontalDivider(color = DividerLight)
            }
          }
        }
      }
    }
  }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
  ) {
    item {
      SectionHeader(title = "Terms & Policy", actionLabel = "Back", onAction = onBack)
      Spacer(Modifier.height(6.dp))
    }
    item {
      GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 22.dp) {
        TermsBlock("About", "Coimax is a points-based Invest, VIP Plans, and trading hub with configurable rules managed securely.")
        TermsBlock("Plans & VIP", "Each Invest or VIP plan runs for its configured duration and rate. Income credits automatically or on scheduled payout.")
        TermsBlock("Deposits & Withdrawals", "Deposits use dynamic amount-locked UPI QR codes with unique payment notes and are credited after verification. Rejected withdrawals are automatically refunded.")
        TermsBlock("Referrals", "Share your referral code to earn bonus rewards when your invited friend signs up and activates any plan.")
        TermsBlock("Support", "Reach out via the official Telegram support button for assistance.")
      }
    }
  }
}

@Composable
private fun TermsBlock(heading: String, body: String) {
  Column(modifier = Modifier.padding(vertical = 6.dp)) {
    Text(heading, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = OceanBlue)
    Spacer(Modifier.height(2.dp))
    Text(body, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
  }
}
