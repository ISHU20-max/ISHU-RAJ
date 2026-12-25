package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.EditNameDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleAdminFooter
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceTint
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@Composable
fun ProfileScreen(
  state: CoimaxUiState,
  onBack: () -> Unit,
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onNavigate: (String) -> Unit,
  onUpdateName: (String) -> Unit,
  onSaveUpi: (String) -> Unit,
  onUpdateAvatar: (String) -> Unit,
  onOpenAdmin: () -> Unit,
  onLogout: () -> Unit,
) {
  val context = LocalContext.current
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val user = state.user
  var showEditName by remember { mutableStateOf(false) }
  var upiDraft by remember(user?.savedUpi) { mutableStateOf(user?.savedUpi.orEmpty()) }

  // Zero-permission Android Photo Picker
  val pickMedia =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        }
        onUpdateAvatar(uri.toString())
      }
    }

  if (showEditName) {
    EditNameDialog(
      currentName = user?.name.orEmpty(),
      onDismiss = { showEditName = false },
      onSave = onUpdateName,
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 112.dp),
  ) {
    item {
      Column {
        GradientOceanHeader {
          Spacer(Modifier.height(topInset + 8.dp))
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = SurfaceWhite)
            }
            Text("My Profile", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = SurfaceWhite)
            Spacer(Modifier.width(48.dp))
          }
          Spacer(Modifier.height(58.dp))
        }

        GlassCard(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).offset(y = (-42).dp),
          cornerRadius = 26.dp,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier =
                Modifier.testTag("profile_avatar_picker")
                  .offset(y = (-36).dp)
                  .size(88.dp)
                  .shadow(10.dp, CircleShape, spotColor = NavyDeep.copy(alpha = 0.25f))
                  .clip(CircleShape)
                  .background(SurfaceWhite)
                  .border(4.dp, GoldLight, CircleShape)
                  .clickable { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              contentAlignment = Alignment.Center,
            ) {
              if (!user?.avatarUri.isNullOrBlank()) {
                AsyncImage(
                  model = user?.avatarUri,
                  contentDescription = stringResource(R.string.cd_profile_avatar),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              } else {
                CoimaxLogo(size = 64.dp)
              }
              Box(
                modifier =
                  Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(NavyDeep.copy(alpha = 0.62f))
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text("Edit", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SurfaceWhite)
              }
            }

            Column(modifier = Modifier.offset(y = (-24).dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Row(
                modifier =
                  Modifier.testTag("edit_name_chip")
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IceTint)
                    .clickable { showEditName = true }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(user?.name ?: "User", style = MaterialTheme.typography.titleSmall, color = NavyMid)
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.cd_edit_name), tint = OceanBlue, modifier = Modifier.size(14.dp))
              }
              Text("UID: ${user?.uid ?: "—"}", style = MaterialTheme.typography.bodySmall, color = TextMuted)

              Spacer(Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(IceTint).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("Balance", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                  Text(CoimaxFormat.rupee(user?.balance ?: 0.0), style = MaterialTheme.typography.titleMedium, color = NavyMid)
                }
                val pnl = state.totalPnL
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("P/L", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                  Text(
                    "${if (pnl >= 0) "+" else "−"}${CoimaxFormat.rupee(kotlin.math.abs(pnl))}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (pnl < 0) DangerRed else SuccessGreen,
                  )
                }
              }

              Spacer(Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WalletMiniCard("Deposit", "Add funds", Icons.Filled.ArrowDownward, SuccessSoft, SuccessGreen, onOpenDeposit, Modifier.weight(1f).testTag("profile_deposit_button"))
                WalletMiniCard("Withdraw", "Cash out", Icons.Filled.ArrowUpward, DangerSoft, DangerRed, onOpenWithdraw, Modifier.weight(1f).testTag("profile_withdraw_button"))
              }

              Spacer(Modifier.height(12.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                CountLabel("${state.activePlans.size}", "Plans")
                CountLabel("${user?.coinQty ?: 0}", "Coins")
                CountLabel("${state.availableScratchCards}", "Cards")
              }
            }
          }
        }
      }
    }

    // Save UPI ID box
    item {
      GlassCard(modifier = Modifier.fillMaxWidth().offset(y = (-28).dp).padding(horizontal = 14.dp), cornerRadius = 20.dp) {
        Text("Save Your UPI ID", style = MaterialTheme.typography.titleSmall, color = OceanBlue)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = upiDraft,
          onValueChange = { upiDraft = it.trim() },
          placeholder = { Text("yourname@upi / @paytm / @ybl") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
          modifier = Modifier.fillMaxWidth().testTag("profile_upi_input"),
        )
        Spacer(Modifier.height(10.dp))
        GradientButton(text = "Save UPI ID", onClick = { onSaveUpi(upiDraft) }, testTag = "save_upi_button")
      }
    }

    item {
      SectionHeader(title = "Menu", modifier = Modifier.offset(y = (-16).dp))
      GlassCard(modifier = Modifier.fillMaxWidth().offset(y = (-12).dp).padding(horizontal = 14.dp), cornerRadius = 20.dp) {
        MenuRow(Icons.Filled.Inventory2, "My Plans", "Active investments") { onNavigate("plans") }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.Filled.Groups, "Referrals", "Invite & earn") { onNavigate("team") }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.Filled.History, "History", "All transactions") { onNavigate("history") }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.Filled.Notifications, "Notifications", "Recent alerts") { onNavigate("notifications") }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.Filled.Description, "Terms", "Rules & policy") { onNavigate("terms") }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.Filled.HeadsetMic, "Support", "Telegram") {
          val rawUrl = state.config.supportTg.trim()
          if (rawUrl.startsWith("https://") || rawUrl.startsWith("http://")) {
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
              context.startActivity(intent)
            }
          }
        }
        HorizontalDivider(color = DividerLight)
        MenuRow(Icons.AutoMirrored.Filled.Logout, "Logout", "Sign out", tint = DangerRed, onClick = onLogout)
      }
    }

    // Small subtle Admin Panel link at bottom
    item {
      SubtleAdminFooter(
        backendMode = state.backendMode,
        onOpenAdmin = onOpenAdmin,
        modifier = Modifier.offset(y = (-4).dp),
      )
    }
  }
}

@Composable
private fun WalletMiniCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  bg: Color,
  fg: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = SurfaceWhite,
    border = BorderStroke(1.dp, IceBlue),
    onClick = onClick,
  ) {
    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(bg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = title, tint = fg, modifier = Modifier.size(22.dp))
      }
      Spacer(Modifier.height(6.dp))
      Text(title, style = MaterialTheme.typography.labelLarge, color = NavyMid)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
  }
}

@Composable
private fun CountLabel(count: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(count, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = NavyMid)
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
  }
}

@Composable
private fun MenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  tint: Color = SurfaceWhite,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable(onClick = onClick).padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Brush.linearGradient(listOf(SkyBright, OceanBlue))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = if (tint == DangerRed) Color(0xFFFEE2E2) else tint, modifier = Modifier.size(19.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = if (tint == DangerRed) DangerRed else NavyMid)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
  }
}
