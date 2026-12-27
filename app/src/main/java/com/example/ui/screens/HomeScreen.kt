package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ActivePlan
import com.example.data.model.AppConfig
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.PlanArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DangerSoftEnd
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceTint
import com.example.ui.theme.LiquidGlassBorderBottom
import com.example.ui.theme.LiquidGlassBorderTop
import com.example.ui.theme.LiquidGlassBottom
import com.example.ui.theme.LiquidGlassTop
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.Sapphire
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftEnd
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onToggleHideBalance: () -> Unit,
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onOpenTrade: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenPlans: () -> Unit,
  onOpenRefer: () -> Unit,
  onOpenNotifications: () -> Unit,
  onBuyPlan: (PlanSpec) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  val user = state.user
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()
  val investPlans = remember(state.catalogPlans) {
    state.catalogPlans.filter { it.isActive && it.category == PlanCategory.INVEST }
  }
  val unreadCount = state.unreadNotificationsCount

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 120.dp),
    ) {
      item {
        Column {
          GradientOceanHeader {
            Spacer(Modifier.height(topInset + 14.dp))
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CoimaxLogo(size = 48.dp, logoUrl = state.config.appLogoUrl)
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  state.config.appName.ifBlank { "Coimax" },
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                  color = SurfaceWhite,
                )
                Text("Hello, ${user?.name ?: "User"}", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.88f))
                Box(
                  modifier = Modifier.padding(top = 3.dp).clip(RoundedCornerShape(10.dp))
                    .background(SurfaceWhite.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                  Text("UID: ${user?.uid ?: "—"}", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite)
                }
              }
              Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                Box(
                  modifier = Modifier.testTag("notifications_button").size(48.dp).clip(CircleShape)
                    .background(SurfaceWhite.copy(alpha = 0.18f))
                    .border(1.dp, SurfaceWhite.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onOpenNotifications),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    Icons.Filled.Notifications,
                    contentDescription = stringResource(R.string.cd_notifications),
                    tint = SurfaceWhite,
                    modifier = Modifier.size(21.dp),
                  )
                }
                if (unreadCount > 0) {
                  Box(
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp)
                      .testTag("unread_badge_count")
                      .clip(CircleShape)
                      .background(DangerRed)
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
                  Text("Available Balance", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                  IconButton(onClick = onToggleHideBalance, modifier = Modifier.testTag("toggle_balance_button")) {
                    Icon(
                      imageVector = if (state.hideBalance) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                      contentDescription = stringResource(R.string.cd_toggle_balance),
                      tint = TextMuted,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                Text(
                  text = if (state.hideBalance) "₹••••" else CoimaxFormat.rupee(user?.balance ?: 0.0),
                  style = MaterialTheme.typography.displaySmall,
                  color = NavyMid,
                )
              }
              Box(
                modifier = Modifier.size(66.dp)
                  .shadow(10.dp, CircleShape, spotColor = SkyPrimary.copy(alpha = 0.35f))
                  .clip(CircleShape)
                  .background(Brush.radialGradient(listOf(SurfaceWhite, CyanGlow))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(30.dp))
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(IceTint).padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MiniStatTile(Icons.Filled.ConfirmationNumber, "Cards", "${state.availableScratchCards}", Modifier.weight(1f))
              MiniStatTile(Icons.Filled.Schedule, "Coins", "${user?.coinQty ?: 0}", Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              ActionBannerButton("Trade", "Auto / Manual", listOf(SkyPrimary, Sapphire), onOpenTrade, Modifier.weight(1f).testTag("home_trade_button"))
              ActionBannerButton("History", "All records", listOf(Sapphire, NavyDeep), onOpenHistory, Modifier.weight(1f).testTag("home_history_button"))
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().offset(y = (-48).dp).padding(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuickTile("Deposit", Icons.Filled.ArrowDownward, listOf(SuccessSoft, SuccessSoftEnd), SuccessGreen, onOpenDeposit, Modifier.weight(1f).testTag("quick_deposit_button"))
          QuickTile("Withdraw", Icons.Filled.ArrowUpward, listOf(DangerSoft, DangerSoftEnd), DangerRed, onOpenWithdraw, Modifier.weight(1f).testTag("quick_withdraw_button"))
          QuickTile("Plans", Icons.Filled.Inventory2, listOf(IceBlue, CyanGlow.copy(alpha = 0.65f)), OceanBlue, onOpenPlans, Modifier.weight(1f).testTag("quick_plans_button"))
          QuickTile("Refer", Icons.Filled.Groups, listOf(GoldSoftBg, GoldSoftBgEnd), GoldAccent, onOpenRefer, Modifier.weight(1f).testTag("quick_refer_button"))
        }
      }

      item {
        SectionHeader(
          title = "Invest Plans (${investPlans.size})",
          modifier = Modifier.offset(y = (-34).dp),
          actionLabel = "VIP & All",
          onAction = onOpenPlans,
        )
      }

      items(investPlans, key = { it.id }) { plan ->
        val active = state.activePlans.firstOrNull {
          it.planId == plan.id || (it.planAmount == plan.amount && it.planName.equals(plan.name, ignoreCase = true))
        }
        PlanCard(
          plan = plan,
          config = state.config,
          activePlan = active,
          isBusy = state.isBusy,
          onBuy = { onBuyPlan(plan) },
          modifier = Modifier.offset(y = (-30).dp).padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }

      item {
        Box(
          modifier = Modifier.fillMaxWidth().offset(y = (-18).dp).padding(top = 6.dp, bottom = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          val pillShape = RoundedCornerShape(24.dp)
          Box(
            modifier = Modifier.testTag("home_back_to_top_button")
              .shadow(10.dp, pillShape, spotColor = SkyPrimary.copy(alpha = 0.18f))
              .clip(pillShape)
              .background(Brush.verticalGradient(listOf(LiquidGlassTop, LiquidGlassBottom)))
              .border(1.2.dp, Brush.verticalGradient(listOf(LiquidGlassBorderTop, LiquidGlassBorderBottom)), pillShape)
              .clickable { scope.launch { listState.animateScrollToItem(0) } },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 22.dp, vertical = 13.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Back to Top", tint = SkyPrimary, modifier = Modifier.size(20.dp))
              Text("Back to Top", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = OceanBlue)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniStatTile(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(SkyBright, OceanBlue))),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
    }
    Column {
      Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
      Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = NavyMid)
    }
  }
}

@Composable
private fun ActionBannerButton(
  title: String,
  subtitle: String,
  colors: List<Color>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.height(56.dp)
      .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = colors.first().copy(alpha = 0.35f))
      .clip(RoundedCornerShape(16.dp))
      .background(Brush.linearGradient(colors))
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.85f))
  }
}

@Composable
private fun QuickTile(
  label: String,
  icon: ImageVector,
  bgColors: List<Color>,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tileShape = RoundedCornerShape(18.dp)
  Box(
    modifier = modifier
      .shadow(8.dp, tileShape, ambientColor = SkyPrimary.copy(alpha = 0.10f), spotColor = NavyDeep.copy(alpha = 0.10f))
      .clip(tileShape)
      .background(Brush.verticalGradient(listOf(LiquidGlassTop, LiquidGlassBottom)))
      .border(1.dp, Brush.verticalGradient(listOf(LiquidGlassBorderTop, LiquidGlassBorderBottom)), tileShape)
      .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(bgColors)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
      }
      Text(label, style = MaterialTheme.typography.labelMedium, color = NavyMid)
    }
  }
}

@Composable
fun PlanCard(
  plan: PlanSpec,
  config: AppConfig,
  activePlan: ActivePlan?,
  isBusy: Boolean,
  onBuy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val effectiveRate = activePlan?.dailyRate ?: plan.dailyRate
  val perCycle = plan.amount * effectiveRate
  val total = perCycle * plan.durationValue.coerceAtLeast(1)
  val isActive = activePlan != null
  val badgeLabel = if (plan.category == PlanCategory.VIP) "VIP" else "INVEST"

  GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 24.dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.align(Alignment.CenterStart),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${plan.name} Plan",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = OceanBlue,
          )
          Box(
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
              .background(if (plan.category == PlanCategory.VIP) GoldSoftBgEnd else IceBlue)
              .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(badgeLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold), color = if (plan.category == PlanCategory.VIP) GoldAccent else OceanBlue)
          }
        }
        NextIncomeCountdownBadge(
          isGold = plan.isGold,
          modifier = Modifier.align(Alignment.CenterEnd).testTag("plan_countdown_${plan.id}"),
        )
      }
      Spacer(Modifier.height(10.dp))
      Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
        PlanArtwork(plan = plan, size = 108.dp)
        Box(
          modifier = Modifier.align(Alignment.BottomCenter)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(NavyMid, SkyPrimary)))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        ) {
          Text(CoimaxFormat.rupee(plan.amount.toDouble()), style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
        }
      }
      Spacer(Modifier.height(12.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PlanStatCell("PRICE", CoimaxFormat.rupee(plan.amount.toDouble()), Modifier.weight(1f))
        PlanStatCell("RATE", plan.formattedRate(), Modifier.weight(1f))
        PlanStatCell("TERM", plan.formattedDuration(), Modifier.weight(1f))
        PlanStatCell("TOTAL", CoimaxFormat.rupee(total), Modifier.weight(1f))
      }
      if (isActive && activePlan != null) {
        val pct = (activePlan.daysCredited.toFloat() / max(1, activePlan.totalDays).toFloat()).coerceIn(0f, 1f)
        val left = max(0, activePlan.totalDays - activePlan.daysCredited)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
          progress = { pct },
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(10.dp)),
          color = SkyPrimary,
          trackColor = IceBlue,
        )
        Spacer(Modifier.height(4.dp))
        Text("$left left · ${(pct * 100).roundToInt()}% complete", style = MaterialTheme.typography.bodySmall, color = TextMuted)
      }
      Spacer(Modifier.height(12.dp))
      GradientButton(
        text = if (isActive) "Active" else "Buy Now · ${CoimaxFormat.rupee(plan.amount.toDouble())}",
        enabled = !isActive && !isBusy,
        isGold = plan.isGold && !isActive,
        onClick = onBuy,
        testTag = "buy_plan_${plan.amount}",
      )
    }
  }
}

@Composable
private fun NextIncomeCountdownBadge(
  isGold: Boolean,
  modifier: Modifier = Modifier,
) {
  var secondsLeft by remember { mutableLongStateOf(CoimaxFormat.secondsUntilMidnightIst()) }
  LaunchedEffect(Unit) {
    while (true) {
      secondsLeft = CoimaxFormat.secondsUntilMidnightIst()
      delay(1_000L)
    }
  }
  val formatted = CoimaxFormat.formatCountdown(secondsLeft)
  val bgColors = if (isGold) listOf(GoldSoftBg, GoldSoftBgEnd) else listOf(IceBlue, CyanGlow.copy(alpha = 0.45f))
  val tint = if (isGold) GoldAccent else OceanBlue
  val pillShape = RoundedCornerShape(14.dp)

  Row(
    modifier = modifier.clip(pillShape).background(Brush.linearGradient(bgColors))
      .border(1.dp, SurfaceWhite.copy(alpha = 0.78f), pillShape)
      .padding(horizontal = 9.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(Icons.Filled.Schedule, contentDescription = "Countdown", tint = tint, modifier = Modifier.size(13.dp))
    Text(
      text = formatted,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.ExtraBold,
        fontFeatureSettings = "tnum",
        letterSpacing = 0.4.sp,
      ),
      color = tint,
    )
  }
}

@Composable
private fun PlanStatCell(label: String, value: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.clip(RoundedCornerShape(12.dp))
      .background(SurfaceWhite.copy(alpha = 0.62f))
      .border(0.8.dp, SurfaceWhite.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
      .padding(vertical = 8.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(value, maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold), color = OceanBlue)
    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = TextMuted)
  }
}
