package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.AnimatedMoneyWalletIcon
import com.example.ui.components.AnimatedPulseDot
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.HomeActionItem
import com.example.ui.components.HomeActionsShowcase
import com.example.ui.components.LiquidGlassBlurBalance
import com.example.ui.components.bounceScale
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SurfaceWhite

/**
 * Renders the Home header + balance + action showcase using 1 of 10 distinct
 * architectural layouts controlled by Admin Config.
 */
@Composable
fun HomeDashboardHeaderAndActions(
  layoutKey: Int,
  actionLayoutKey: Int,
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  onToggleHideBalance: () -> Unit,
  onToggleDarkMode: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val normalized = layoutKey.coerceIn(1, 10)
  when (normalized) {
    1 -> HomeLayoutClassicGlass(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    2 -> HomeLayoutExecutiveSplit(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    3 -> HomeLayoutBentoGrid(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    4 -> HomeLayoutCenteredVault(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    5 -> HomeLayoutFintechDock(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    6 -> HomeLayoutCardStack(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    7 -> HomeLayoutMinimalistNeo(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    8 -> HomeLayoutTradingTerminal(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    9 -> HomeLayoutOrbitHub(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
    else -> HomeLayoutMagazineLuxe(state, topInset, actions, actionLayoutKey, onToggleHideBalance, onToggleDarkMode, onOpenNotifications)
  }
}

@Composable
private fun HomeTopBrandRow(
  state: CoimaxUiState,
  onToggleDarkMode: () -> Unit,
  onOpenNotifications: () -> Unit,
  darkTextOnLight: Boolean = false,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  val unreadCount = state.unreadNotificationsCount
  val fg = if (darkTextOnLight) glass.titleText else SurfaceWhite
  val subFg = if (darkTextOnLight) glass.mutedText else SurfaceWhite.copy(alpha = 0.88f)
  val pillBg = if (darkTextOnLight) glass.chipBg else SurfaceWhite.copy(alpha = 0.16f)
  val iconBtnBg = if (darkTextOnLight) glass.glassTop else SurfaceWhite.copy(alpha = 0.18f)
  val iconBtnBorder = if (darkTextOnLight) glass.border else SurfaceWhite.copy(alpha = 0.25f)

  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CoimaxLogo(size = 46.dp, logoUrl = state.config.appLogoUrl)
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        state.config.appName.ifBlank { "Coimax" },
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
        color = fg,
      )
      Text("Hello, ${user?.name ?: "User"}", style = MaterialTheme.typography.bodySmall, color = subFg)
      Box(
        modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(10.dp))
          .background(pillBg).padding(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text("UID: ${user?.uid ?: "—"}", style = MaterialTheme.typography.labelSmall, color = fg)
      }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      val themeInteraction = remember { MutableInteractionSource() }
      Box(
        modifier = Modifier.testTag("home_theme_toggle_button")
          .bounceScale(themeInteraction, pressedScale = 0.90f)
          .size(48.dp).clip(CircleShape)
          .background(iconBtnBg)
          .border(1.dp, iconBtnBorder, CircleShape)
          .clickable(interactionSource = themeInteraction, indication = null, onClick = onToggleDarkMode),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (state.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
          contentDescription = if (state.darkMode) "Switch to Light Mode" else "Switch to Dark Mode",
          tint = if (state.darkMode) GoldLight else fg,
          modifier = Modifier.size(20.dp),
        )
      }
      Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
        val bellInteraction = remember { MutableInteractionSource() }
        Box(
          modifier = Modifier.testTag("notifications_button")
            .bounceScale(bellInteraction, pressedScale = 0.90f)
            .size(48.dp).clip(CircleShape)
            .background(iconBtnBg)
            .border(1.dp, iconBtnBorder, CircleShape)
            .clickable(interactionSource = bellInteraction, indication = null, onClick = onOpenNotifications),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            Icons.Filled.Notifications,
            contentDescription = stringResource(R.string.cd_notifications),
            tint = fg,
            modifier = Modifier.size(21.dp),
          )
        }
        if (unreadCount > 0) {
          Box(
            modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
            contentAlignment = Alignment.Center,
          ) {
            AnimatedPulseDot(color = DangerRed, size = 7.dp)
            Box(
              modifier = Modifier.testTag("unread_badge_count")
                .clip(CircleShape).background(DangerRed)
                .border(1.5.dp, SurfaceWhite, CircleShape)
                .padding(horizontal = 5.dp, vertical = 1.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (unreadCount > 99) "99+" else "$unreadCount",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                color = SurfaceWhite,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ThemedMiniStatTile(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp))
        .background(Brush.linearGradient(listOf(glass.accentBright, glass.accentPrimary))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
    }
    Column {
      Text(label, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
      Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
    }
  }
}

@Composable
private fun BalanceHideToggle(hideBalance: Boolean, onToggle: () -> Unit, tint: Color) {
  IconButton(onClick = onToggle, modifier = Modifier.testTag("toggle_balance_button")) {
    Icon(
      imageVector = if (hideBalance) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
      contentDescription = stringResource(R.string.cd_toggle_balance),
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
  }
}

// 1. Classic Glass — Ocean header + overlapping frosted wallet card + actions
@Composable
private fun HomeLayoutClassicGlass(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth()) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 14.dp))
      HomeTopBrandRow(state, onToggleDark, onOpenNotifications)
      Spacer(Modifier.height(82.dp))
    }
    GlassCard(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).offset(y = (-64).dp),
      cornerRadius = 26.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Available Balance", style = MaterialTheme.typography.bodyMedium, color = glass.mutedText)
            BalanceHideToggle(state.hideBalance, onToggleHide, glass.mutedText)
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.displaySmall,
            color = glass.titleText,
          )
        }
        AnimatedMoneyWalletIcon(size = 66.dp)
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass.subtleBg).padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ThemedMiniStatTile(Icons.Filled.ConfirmationNumber, "Cards", "${state.availableScratchCards}", Modifier.weight(1f))
        ThemedMiniStatTile(Icons.Filled.Schedule, "Coins", "${user?.coinQty ?: 0}", Modifier.weight(1f))
      }
    }
    HomeActionsShowcase(
      styleKey = actionStyle,
      items = actions,
      modifier = Modifier.offset(y = (-48).dp).padding(horizontal = 14.dp),
    )
  }
}

// 2. Executive Split — Side-by-side Wallet & Portfolio cards
@Composable
private fun HomeLayoutExecutiveSplit(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 14.dp))
      HomeTopBrandRow(state, onToggleDark, onOpenNotifications)
      Spacer(Modifier.height(18.dp))
    }
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      GlassCard(modifier = Modifier.weight(1.35f), cornerRadius = 22.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Balance", style = MaterialTheme.typography.labelLarge, color = glass.mutedText)
          BalanceHideToggle(state.hideBalance, onToggleHide, glass.mutedText)
        }
        LiquidGlassBlurBalance(
          balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
          hidden = state.hideBalance,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = glass.titleText,
        )
        Spacer(Modifier.height(8.dp))
        AnimatedMoneyWalletIcon(size = 48.dp)
      }
      GlassCard(modifier = Modifier.weight(1f), cornerRadius = 22.dp) {
        Text("Portfolio", style = MaterialTheme.typography.labelLarge, color = glass.mutedText)
        Spacer(Modifier.height(8.dp))
        ThemedMiniStatTile(Icons.Filled.ConfirmationNumber, "Cards", "${state.availableScratchCards}")
        Spacer(Modifier.height(8.dp))
        ThemedMiniStatTile(Icons.Filled.Schedule, "Coins", "${user?.coinQty ?: 0}")
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 3. Bento Grid — Asymmetric modern Bento dashboard
@Composable
private fun HomeLayoutBentoGrid(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Spacer(Modifier.height(topInset + 10.dp))
    HomeTopBrandRow(state, onToggleDark, onOpenNotifications, darkTextOnLight = true)
    Box(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .shadow(14.dp, RoundedCornerShape(26.dp), spotColor = glass.accentPrimary.copy(alpha = 0.30f))
        .clip(RoundedCornerShape(26.dp))
        .background(Brush.linearGradient(listOf(glass.headerStart, glass.headerMid, glass.headerEnd)))
        .padding(18.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total Wallet", style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite.copy(alpha = 0.85f))
            BalanceHideToggle(state.hideBalance, onToggleHide, SurfaceWhite.copy(alpha = 0.9f))
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Black),
            color = SurfaceWhite,
          )
        }
        AnimatedMoneyWalletIcon(size = 62.dp)
      }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
        ThemedMiniStatTile(Icons.Filled.ConfirmationNumber, "Scratch Cards", "${state.availableScratchCards}")
      }
      GlassCard(modifier = Modifier.weight(1f), cornerRadius = 20.dp) {
        ThemedMiniStatTile(Icons.Filled.ShowChart, "Market Coins", "${user?.coinQty ?: 0}")
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 4. Centered Vault — Giant centered frosted balance vault
@Composable
private fun HomeLayoutCenteredVault(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth()) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 14.dp))
      HomeTopBrandRow(state, onToggleDark, onOpenNotifications)
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        AnimatedMoneyWalletIcon(size = 64.dp)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text("Vault Balance", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite.copy(alpha = 0.85f))
          BalanceHideToggle(state.hideBalance, onToggleHide, SurfaceWhite)
        }
        LiquidGlassBlurBalance(
          balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
          hidden = state.hideBalance,
          style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
          color = SurfaceWhite,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(Modifier.clip(RoundedCornerShape(14.dp)).background(SurfaceWhite.copy(alpha = 0.18f)).padding(horizontal = 12.dp, vertical = 5.dp)) {
            Text("${state.availableScratchCards} Cards", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
          }
          Box(Modifier.clip(RoundedCornerShape(14.dp)).background(SurfaceWhite.copy(alpha = 0.18f)).padding(horizontal = 12.dp, vertical = 5.dp)) {
            Text("${user?.coinQty ?: 0} Coins", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
          }
        }
      }
    }
    Spacer(Modifier.height(12.dp))
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 5. Fintech Dock — Slim header + floating glass balance ribbon
@Composable
private fun HomeLayoutFintechDock(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Spacer(Modifier.height(topInset + 10.dp))
    HomeTopBrandRow(state, onToggleDark, onOpenNotifications, darkTextOnLight = true)
    GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), cornerRadius = 24.dp) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Wallet", style = MaterialTheme.typography.labelLarge, color = glass.mutedText)
            BalanceHideToggle(state.hideBalance, onToggleHide, glass.mutedText)
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.displaySmall,
            color = glass.titleText,
          )
        }
        AnimatedMoneyWalletIcon(size = 58.dp)
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)
        .clip(RoundedCornerShape(16.dp)).background(glass.chipBg).padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text("Scratch Cards: ${state.availableScratchCards}", style = MaterialTheme.typography.labelLarge, color = glass.accentText)
      Text("Coins: ${user?.coinQty ?: 0}", style = MaterialTheme.typography.labelLarge, color = glass.accentText)
    }
  }
}

// 6. Card Stack — Layered stacked liquid glass deck
@Composable
private fun HomeLayoutCardStack(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Spacer(Modifier.height(topInset + 10.dp))
    HomeTopBrandRow(state, onToggleDark, onOpenNotifications, darkTextOnLight = true)
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
      Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(110.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(glass.accentBright.copy(alpha = 0.25f)),
      )
      Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).offset(y = 8.dp).height(112.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.linearGradient(listOf(glass.accentPrimary.copy(alpha = 0.45f), glass.accentDeep.copy(alpha = 0.45f)))),
      )
      GlassCard(modifier = Modifier.fillMaxWidth().offset(y = 16.dp), cornerRadius = 26.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text("Liquid Vault", style = MaterialTheme.typography.labelLarge, color = glass.mutedText)
              BalanceHideToggle(state.hideBalance, onToggleHide, glass.mutedText)
            }
            LiquidGlassBlurBalance(
              balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
              hidden = state.hideBalance,
              style = MaterialTheme.typography.displaySmall,
              color = glass.titleText,
            )
          }
          AnimatedMoneyWalletIcon(size = 62.dp)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Cards: ${state.availableScratchCards}", style = MaterialTheme.typography.labelMedium, color = glass.accentText)
          Text("•", color = glass.mutedText)
          Text("Coins: ${user?.coinQty ?: 0}", style = MaterialTheme.typography.labelMedium, color = glass.accentText)
        }
      }
    }
    Spacer(Modifier.height(10.dp))
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 7. Minimalist Neo — Editorial typographic balance + hairline dividers
@Composable
private fun HomeLayoutMinimalistNeo(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Spacer(Modifier.height(topInset + 10.dp))
    HomeTopBrandRow(state, onToggleDark, onOpenNotifications, darkTextOnLight = true)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("AVAILABLE BALANCE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp), color = glass.mutedText)
            BalanceHideToggle(state.hideBalance, onToggleHide, glass.mutedText)
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
            color = glass.titleText,
          )
        }
        AnimatedMoneyWalletIcon(size = 56.dp)
      }
      Spacer(Modifier.height(8.dp))
      HorizontalDivider(color = glass.accentBright.copy(alpha = 0.45f), thickness = 1.5.dp)
      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Scratch Cards: ${state.availableScratchCards}", style = MaterialTheme.typography.labelLarge, color = glass.accentText)
        Text("Coins Held: ${user?.coinQty ?: 0}", style = MaterialTheme.typography.labelLarge, color = glass.accentText)
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 8. Trading Terminal — Actions & Market front-and-center above balance ribbon
@Composable
private fun HomeLayoutTradingTerminal(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 14.dp))
      HomeTopBrandRow(state, onToggleDark, onOpenNotifications)
      Spacer(Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Trading Balance", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite.copy(alpha = 0.85f))
            BalanceHideToggle(state.hideBalance, onToggleHide, SurfaceWhite)
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
            color = SurfaceWhite,
          )
        }
        AnimatedMoneyWalletIcon(size = 54.dp)
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      GlassCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp) {
        ThemedMiniStatTile(Icons.Filled.ShowChart, "Coins", "${user?.coinQty ?: 0}")
      }
      GlassCard(modifier = Modifier.weight(1f), cornerRadius = 18.dp) {
        ThemedMiniStatTile(Icons.Filled.ConfirmationNumber, "Cards", "${state.availableScratchCards}")
      }
    }
  }
}

// 9. Orbit Hub — Circular glass balance hub centerpiece
@Composable
private fun HomeLayoutOrbitHub(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Spacer(Modifier.height(topInset + 10.dp))
    HomeTopBrandRow(state, onToggleDark, onOpenNotifications, darkTextOnLight = true)
    Box(
      modifier = Modifier
        .size(196.dp)
        .shadow(18.dp, CircleShape, spotColor = glass.accentPrimary.copy(alpha = 0.32f))
        .clip(CircleShape)
        .background(Brush.radialGradient(listOf(glass.glassTop, glass.accentGlow.copy(alpha = if (glass.isDark) 0.32f else 0.55f))))
        .border(2.5.dp, Brush.linearGradient(listOf(SurfaceWhite, glass.accentBright)), CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
        AnimatedMoneyWalletIcon(size = 46.dp)
        Spacer(Modifier.height(4.dp))
        Text("Balance", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
        LiquidGlassBlurBalance(
          balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
          hidden = state.hideBalance,
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = glass.titleText,
        )
        BalanceHideToggle(state.hideBalance, onToggleHide, glass.accentText)
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}

// 10. Magazine Luxe — Bold dual-tone executive showcase
@Composable
private fun HomeLayoutMagazineLuxe(
  state: CoimaxUiState,
  topInset: Dp,
  actions: List<HomeActionItem>,
  actionStyle: Int,
  onToggleHide: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val user = state.user
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    GradientOceanHeader {
      Spacer(Modifier.height(topInset + 14.dp))
      HomeTopBrandRow(state, onToggleDark, onOpenNotifications)
      Spacer(Modifier.height(14.dp))
      Text(
        text = "Your Wealth Dashboard",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
        color = SurfaceWhite.copy(alpha = 0.90f),
        textAlign = TextAlign.Start,
        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
      )
    }
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Box(
        modifier = Modifier.weight(1f)
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.linearGradient(listOf(glass.accentBright, glass.accentDeep)))
          .padding(14.dp),
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Balance", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite.copy(alpha = 0.85f))
            BalanceHideToggle(state.hideBalance, onToggleHide, SurfaceWhite)
          }
          LiquidGlassBlurBalance(
            balanceText = CoimaxFormat.rupee(user?.balance ?: 0.0),
            hidden = state.hideBalance,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
            color = SurfaceWhite,
          )
        }
      }
      GlassCard(modifier = Modifier.width(104.dp), cornerRadius = 22.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
          AnimatedMoneyWalletIcon(size = 50.dp)
          Spacer(Modifier.height(6.dp))
          Text("${state.availableScratchCards} Cards", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = glass.accentText)
          Text("${user?.coinQty ?: 0} Coins", style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
        }
      }
    }
    HomeActionsShowcase(actionStyle, actions, Modifier.padding(horizontal = 14.dp))
  }
}
