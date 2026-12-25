package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceTint
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun ReferScreen(
  state: CoimaxUiState,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val code = state.user?.referralCode.orEmpty().ifBlank { "CMX----" }
  val inviteLink = "https://coimax.app/?ref=$code"
  var copied by remember { mutableStateOf(false) }

  LaunchedEffect(copied) {
    if (copied) {
      delay(2000L)
      copied = false
    }
  }

  Column(modifier = Modifier.fillMaxSize().padding(top = topInset + 10.dp)) {
    SectionHeader(title = "Refer & Earn", actionLabel = "Back", onAction = onBack)
    Spacer(Modifier.height(10.dp))
    GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), cornerRadius = 24.dp) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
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
          text = "Earn ${CoimaxFormat.rupee(state.config.refBonus)} per successful referral",
          style = MaterialTheme.typography.titleMedium,
          color = NavyMid,
          textAlign = TextAlign.Center,
        )
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(14.dp))
              .background(IceTint)
              .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
          Text(
            text = code,
            style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 3.sp, fontWeight = FontWeight.ExtraBold),
            color = OceanBlue,
          )
        }
        Text(inviteLink, style = MaterialTheme.typography.bodySmall, color = TextMuted, textAlign = TextAlign.Center)
        GradientButton(
          text = if (copied) "Invite Link Copied" else "Copy Invite Link",
          isSuccess = copied,
          onClick = {
            copyToClipboard(context, "Coimax Invite Link", inviteLink)
            copied = true
          },
          testTag = "copy_invite_button",
        )
        Text(
          text = "Total referrals: ${state.user?.referralsCount ?: 0}",
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
          color = NavyMid,
        )
      }
    }
  }
}
