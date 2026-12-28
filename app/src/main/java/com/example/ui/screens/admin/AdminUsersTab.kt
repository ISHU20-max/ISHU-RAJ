package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminUserSummary
import com.example.ui.CoimaxFormat
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AdminUsersContent(
  users: List<AdminUserSummary>,
) {
  var query by remember { mutableStateOf("") }
  val filtered = remember(users, query) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) users
    else users.filter {
      it.name.lowercase().contains(q) ||
        it.uid.lowercase().contains(q) ||
        it.email.lowercase().contains(q) ||
        it.referralCode.lowercase().contains(q)
    }
  }

  val glass = LocalCoimaxGlass.current
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = glass.accentText) },
      label = { Text("Search by Name, UID, Email or Ref Code") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = glass.inputBg,
        focusedContainerColor = glass.inputBg,
        unfocusedBorderColor = glass.border,
        focusedBorderColor = SkyPrimary,
        focusedTextColor = glass.titleText,
        unfocusedTextColor = glass.titleText,
      ),
      modifier = Modifier.fillMaxWidth().testTag("admin_user_search"),
    )

    if (filtered.isEmpty()) {
      GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text("No matching users found.", style = MaterialTheme.typography.bodyMedium, color = glass.mutedText)
      }
    } else {
      filtered.forEach { u ->
        AdminUserDetailCard(u)
      }
    }
  }
}

@Composable
private fun AdminUserDetailCard(user: AdminUserSummary) {
  val glass = LocalCoimaxGlass.current
  GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(user.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
        Text("UID: ${user.uid}  •  ${user.role.uppercase()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = glass.accentText)
        if (user.email.isNotBlank()) {
          Text(user.email, style = MaterialTheme.typography.bodySmall, color = glass.mutedText)
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(CoimaxFormat.rupee(user.balance), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = SuccessGreen)
        Text("Wallet", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
      }
    }

    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(glass.subtleBg).padding(10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MiniCol("Deposited", CoimaxFormat.rupee(user.totalDeposited))
      MiniCol("Withdrawn", CoimaxFormat.rupee(user.totalWithdrawn))
      MiniCol("Coins", "${user.coinQty}")
      MiniCol("Referrals", "${user.referralsCount}")
    }

    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("Ref: ${user.referralCode.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
      Text("UPI: ${user.savedUpi.ifBlank { "Not set" }}", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    }

    if (user.activePlans.isNotEmpty()) {
      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 8.dp))
      Text("Active Plans (${user.activePlans.size})", style = MaterialTheme.typography.labelLarge, color = glass.titleText)
      Spacer(Modifier.height(4.dp))
      user.activePlans.forEach { p ->
        val pct = (p.daysCredited.toFloat() / max(1, p.totalDays).toFloat()).coerceIn(0f, 1f)
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (glass.isDark) glass.subtleBg else GoldSoftBg.copy(alpha = 0.55f))
            .padding(8.dp),
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${p.planName} (${p.category.title})", style = MaterialTheme.typography.labelLarge, color = if (glass.isDark) glass.accentText else GoldTextDark)
            Text("${CoimaxFormat.rupee(p.planAmount.toDouble())} · ${"%.1f".format(p.dailyRate * 100)}%", style = MaterialTheme.typography.labelMedium, color = glass.titleText)
          }
          Spacer(Modifier.height(4.dp))
          AnimatedGradientProgressBar(progress = pct, height = 6.dp)
          Text("${p.daysCredited}/${p.totalDays} cycles · ${(pct * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
        }
      }
    } else {
      Spacer(Modifier.height(4.dp))
      Text("No active plans yet.", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    }
  }
}

@Composable
private fun MiniCol(label: String, value: String) {
  val glass = LocalCoimaxGlass.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
    Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
  }
}
