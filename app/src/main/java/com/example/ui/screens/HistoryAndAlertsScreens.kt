package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerLight
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted

@Composable
fun HistoryScreen(state: CoimaxUiState, onBack: () -> Unit) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 112.dp),
  ) {
    item {
      SectionHeader(title = "History", actionLabel = "Back", onAction = onBack)
      Spacer(Modifier.height(6.dp))
    }
    item {
      GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 22.dp) {
        if (state.ledger.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Filled.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
            Text("No transactions yet", style = MaterialTheme.typography.titleSmall, color = TextMuted)
            Text("Deposits, plans, scratch wins, and trades will appear here.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
          }
        } else {
          state.ledger.forEachIndexed { idx, entry ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                  text = entry.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color =
                    when (entry.status.lowercase()) {
                      "pending" -> GoldTextDark
                      "rejected" -> DangerRed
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
                    color = if (entry.amount > 0) SuccessGreen else DangerRed,
                  )
                }
                if (entry.status.isNotBlank()) StatusPill(entry.status)
              }
            }
            if (idx < state.ledger.lastIndex) HorizontalDivider(color = DividerLight)
          }
        }
      }
    }
  }
}

@Composable
fun NotificationsScreen(state: CoimaxUiState, onBack: () -> Unit) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 112.dp),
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
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
              Text(item.message, style = MaterialTheme.typography.bodyLarge, color = NavyMid)
              Text(CoimaxFormat.dateTime(item.createdAtMs), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            if (idx < state.notifications.lastIndex) HorizontalDivider(color = DividerLight)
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
    contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 112.dp),
  ) {
    item {
      SectionHeader(title = "Terms & Policy", actionLabel = "Back", onAction = onBack)
      Spacer(Modifier.height(6.dp))
    }
    item {
      GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 22.dp) {
        TermsBlock("About", "Coimax is a points-based plans and trading hub backed by configurable Supabase PostgreSQL tables and atomic RPC endpoints.")
        TermsBlock("Plans", "Each plan runs for the configured duration (default 15 days at 2% daily). The timer starts immediately after activation.")
        TermsBlock("Deposits & Withdrawals", "Deposits are credited after admin verification of the submitted UTR. Withdrawals are held on request and automatically refunded if rejected.")
        TermsBlock("Support", "Reach out via the official Telegram support button for account assistance.")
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
