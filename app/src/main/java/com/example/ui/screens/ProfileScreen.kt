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
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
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
import com.example.data.model.AvatarPresets
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.AnimatedLiquidSwitch
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleAdminFooter
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DangerSoftDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
  onToggleDarkMode: () -> Unit,
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onNavigate: (String) -> Unit,
  onSaveUpi: (String) -> Unit,
  onUpdateAvatar: (String) -> Unit,
  onOpenAdmin: () -> Unit,
  onLogout: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val context = LocalContext.current
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val user = state.user
  var upiDraft by remember(user?.savedUpi) { mutableStateOf(user?.savedUpi.orEmpty()) }
  val avatarUri = user?.avatarUri.orEmpty().ifBlank { AvatarPresets.PRESET_1 }
  val resolvedDrawable = AvatarPresets.resolveDrawable(avatarUri)

  val pickMedia =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        runCatching {
          context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        onUpdateAvatar(uri.toString())
      }
    }

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 116.dp),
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

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .offset(y = (-42).dp),
          ) {
            GlassCard(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 46.dp, start = 14.dp, end = 14.dp),
              cornerRadius = 26.dp,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(42.dp))
                // Permanent display name (cannot be edited after registration)
                Text(
                  text = user?.name ?: "Member",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                  color = glass.titleText,
                  modifier = Modifier.testTag("profile_permanent_name"),
                )
                Text("UID: ${user?.uid ?: "—"}", style = MaterialTheme.typography.bodySmall, color = glass.mutedText)

                Spacer(Modifier.height(10.dp))
                // Animated avatar selector strip
                Text("Choose Avatar (or tap Edit above for Gallery)", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                  AvatarPresets.all.forEach { (presetKey, drawableRes) ->
                    val selected = avatarUri == presetKey
                    Box(
                      modifier = Modifier.size(48.dp)
                        .testTag("avatar_preset_$presetKey")
                        .clip(CircleShape)
                        .border(if (selected) 3.dp else 1.dp, if (selected) SkyPrimary else glass.border, CircleShape)
                        .clickable { onUpdateAvatar(presetKey) },
                    ) {
                      AsyncImage(
                        model = drawableRes,
                        contentDescription = "Animated avatar option",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                    }
                  }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass.subtleBg).padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Balance", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
                    Text(CoimaxFormat.rupee(user?.balance ?: 0.0), style = MaterialTheme.typography.titleMedium, color = glass.titleText)
                  }
                  val pnl = state.totalPnL
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("P/L", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
                    Text(
                      "${if (pnl >= 0) "+" else "−"}${CoimaxFormat.rupee(kotlin.math.abs(pnl))}",
                      style = MaterialTheme.typography.titleMedium,
                      color = if (pnl < 0) DangerRed else (if (glass.isDark) SuccessBright else SuccessGreen),
                    )
                  }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  WalletMiniCard("Deposit", "Add funds", Icons.Filled.ArrowDownward, if (glass.isDark) SuccessSoftDark else SuccessSoft, if (glass.isDark) SuccessBright else SuccessGreen, onOpenDeposit, Modifier.weight(1f).testTag("profile_deposit_button"))
                  WalletMiniCard("Withdraw", "Cash out", Icons.Filled.ArrowUpward, if (glass.isDark) DangerSoftDark else DangerSoft, DangerRed, onOpenWithdraw, Modifier.weight(1f).testTag("profile_withdraw_button"))
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                  CountLabel("${state.activePlans.size}", "Plans")
                  CountLabel("${user?.coinQty ?: 0}", "Coins")
                  CountLabel("${state.availableScratchCards}", "Cards")
                }
              }
            }

            // Floating circular avatar positioned outside GlassCard so nothing clips it
            Box(
              modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f)
                .testTag("profile_avatar_picker")
                .size(92.dp)
                .shadow(12.dp, CircleShape, spotColor = glass.accentDeep.copy(alpha = 0.28f))
                .clip(CircleShape)
                .background(SurfaceWhite)
                .border(4.dp, GoldLight, CircleShape)
                .clickable { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
              contentAlignment = Alignment.Center,
            ) {
              AsyncImage(
                model = resolvedDrawable ?: avatarUri,
                contentDescription = stringResource(R.string.cd_profile_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .background(glass.accentDeep.copy(alpha = 0.65f))
                  .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(10.dp))
                  Text("Edit", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SurfaceWhite)
                }
              }
            }
          }
        }
      }

      // Liquid Glass Theme Switch Card
      item {
        GlassCard(modifier = Modifier.fillMaxWidth().offset(y = (-30).dp).padding(horizontal = 14.dp), cornerRadius = 20.dp) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                  .background(Brush.linearGradient(if (state.darkMode) listOf(glass.accentDeep, glass.accentPrimary) else listOf(GoldLight, glass.accentBright))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (state.darkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                  contentDescription = null,
                  tint = SurfaceWhite,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column {
                Text("Appearance", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
                Text(
                  text = if (state.darkMode) "Dark Liquid Glass" else "White Liquid Glass",
                  style = MaterialTheme.typography.bodySmall,
                  color = glass.mutedText,
                )
              }
            }
            com.example.ui.components.LiquidGlassThemeToggle(
              isDark = state.darkMode,
              onToggle = onToggleDarkMode,
              testTag = "profile_dark_mode_switch",
            )
          }
        }
      }

      item {
        GlassCard(modifier = Modifier.fillMaxWidth().offset(y = (-22).dp).padding(horizontal = 14.dp), cornerRadius = 20.dp) {
          Text("Save Your UPI ID", style = MaterialTheme.typography.titleSmall, color = glass.accentText)
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = upiDraft,
            onValueChange = { upiDraft = it.trim() },
            placeholder = { Text("yourname@upi / @paytm / @ybl") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              unfocusedContainerColor = glass.inputBg,
              focusedContainerColor = glass.inputBg,
              unfocusedBorderColor = glass.border,
              focusedBorderColor = glass.accentPrimary,
              focusedTextColor = glass.titleText,
              unfocusedTextColor = glass.titleText,
            ),
            modifier = Modifier.fillMaxWidth().testTag("profile_upi_input"),
          )
          Spacer(Modifier.height(10.dp))
          GradientButton(text = "Save UPI ID", onClick = { onSaveUpi(upiDraft) }, testTag = "save_upi_button")
        }
      }

      item {
        SectionHeader(title = "Menu", modifier = Modifier.offset(y = (-12).dp))
        GlassCard(modifier = Modifier.fillMaxWidth().offset(y = (-8).dp).padding(horizontal = 14.dp), cornerRadius = 20.dp) {
          MenuRow(Icons.Filled.Inventory2, "My Plans", "Invest & VIP plans") { onNavigate("plans") }
          HorizontalDivider(color = glass.divider)
          MenuRow(Icons.Filled.Groups, "Referrals", "Invite & earn") { onNavigate("team") }
          HorizontalDivider(color = glass.divider)
          MenuRow(Icons.Filled.History, "History", "All transactions") { onNavigate("history") }
          HorizontalDivider(color = glass.divider)
          val notifSub = if (state.unreadNotificationsCount > 0) "${state.unreadNotificationsCount} unread alerts" else "Recent alerts"
          MenuRow(Icons.Filled.Notifications, "Notifications", notifSub) { onNavigate("notifications") }
          HorizontalDivider(color = glass.divider)
          MenuRow(Icons.Filled.Description, "Terms", "Rules & policy") { onNavigate("terms") }
          HorizontalDivider(color = glass.divider)
          MenuRow(Icons.Filled.HeadsetMic, "Support", "Telegram") {
            val rawUrl = state.config.supportTg.trim()
            if (rawUrl.startsWith("https://") || rawUrl.startsWith("http://")) {
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
              }
            }
          }
          HorizontalDivider(color = glass.divider)
          MenuRow(Icons.AutoMirrored.Filled.Logout, "Logout", "Sign out", tint = DangerRed, onClick = onLogout)
        }
      }

      item {
        SubtleAdminFooter(backendMode = state.backendMode, onOpenAdmin = onOpenAdmin, modifier = Modifier.offset(y = (-4).dp))
      }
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
  val glass = LocalCoimaxGlass.current
  Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = glass.glassTop, border = BorderStroke(1.dp, glass.glassBorderTop), onClick = onClick) {
    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = title, tint = fg, modifier = Modifier.size(22.dp))
      }
      Spacer(Modifier.height(6.dp))
      Text(title, style = MaterialTheme.typography.labelLarge, color = glass.titleText)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
    }
  }
}

@Composable
private fun CountLabel(count: String, label: String) {
  val glass = LocalCoimaxGlass.current
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(count, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
    Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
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
  val glass = LocalCoimaxGlass.current
  Row(
    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().clickable(onClick = onClick).padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(glass.accentBright, glass.accentPrimary))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = if (tint == DangerRed) Color(0xFFFEE2E2) else tint, modifier = Modifier.size(19.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = if (tint == DangerRed) DangerRed else glass.titleText)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = glass.mutedText)
    }
    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = glass.mutedText)
  }
}
