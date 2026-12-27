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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceTint
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val code = state.user?.referralCode.orEmpty().ifBlank { "CMX----" }
  val inviteLink = "https://coimax.app/?ref=$code"
  var copiedCode by remember { mutableStateOf(false) }
  var copiedLink by remember { mutableStateOf(false) }

  LaunchedEffect(copiedCode) { if (copiedCode) { delay(2000L); copiedCode = false } }
  LaunchedEffect(copiedLink) { if (copiedLink) { delay(2000L); copiedLink = false } }

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        SectionHeader(title = "Refer & Earn", actionLabel = "Back", onAction = onBack)
      }
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 24.dp) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(64.dp).clip(CircleShape).background(GoldSoftBg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Groups, contentDescription = null, tint = GoldTextDark, modifier = Modifier.size(32.dp))
            }
            Text(
              text = "Earn ${CoimaxFormat.rupee(state.config.refBonus)} when your friend joins & buys any plan!",
              style = MaterialTheme.typography.titleMedium,
              color = NavyMid,
              textAlign = TextAlign.Center,
            )

            // Referral Code box with dedicated Copy Code button
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(IceTint).padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text("YOUR REFERRAL CODE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                  text = code,
                  style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 2.5.sp, fontWeight = FontWeight.ExtraBold),
                  color = OceanBlue,
                )
              }
              Row(
                modifier = Modifier.testTag("copy_referral_code_button").minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (copiedCode) SuccessGreen else NavyMid)
                  .clickable { copyToClipboard(context, "Referral Code", code); copiedCode = true }
                  .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(if (copiedCode) Icons.Filled.Check else Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = SurfaceWhite, modifier = Modifier.size(15.dp))
                Text(if (copiedCode) "Copied" else "Copy Code", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
              }
            }

            Text(inviteLink, style = MaterialTheme.typography.bodySmall, color = TextMuted, textAlign = TextAlign.Center)
            GradientButton(
              text = if (copiedLink) "Invite Link Copied!" else "Copy Invite Link",
              isSuccess = copiedLink,
              onClick = { copyToClipboard(context, "Coimax Invite Link", inviteLink); copiedLink = true },
              testTag = "copy_invite_button",
            )

            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SuccessSoft.copy(alpha = 0.65f)).padding(12.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Invited", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text("${maxOf(state.user?.referralsCount ?: 0, state.referrals.size)}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = NavyMid)
              }
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Earned", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(CoimaxFormat.rupee(state.user?.referralEarned ?: 0.0), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = SuccessGreen)
              }
            }
          }
        }
      }

      item {
        SectionHeader(title = "Invited Members (${state.referrals.size})")
      }

      if (state.referrals.isEmpty()) {
        item {
          GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 18.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = TextMuted)
              Text("No invited members yet. Share your code above to start earning!", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
          }
        }
      } else {
        items(state.referrals, key = { it.id }) { ref ->
          GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 18.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(ref.referredName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = NavyMid)
                Text("UID: ${ref.referredUid.ifBlank { "—" }} · ${CoimaxFormat.dateTime(ref.createdAtMs)}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
              }
              Spacer(Modifier.width(8.dp))
              Column(horizontalAlignment = Alignment.End) {
                StatusPill(if (ref.rewarded) "approved" else "pending")
                Spacer(Modifier.height(2.dp))
                Text(
                  if (ref.rewarded) "+${CoimaxFormat.rupee(ref.rewardAmount)}" else "Plan pending",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (ref.rewarded) SuccessGreen else TextMuted,
                )
              }
            }
          }
        }
      }
    }
  }
}
