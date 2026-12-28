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
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.AnimatedPulseDot
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.GradientOceanHeader
import com.example.ui.components.PlanArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.components.bounceScale
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.DangerSoftDark
import com.example.ui.theme.DangerSoftEnd
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.GoldSoftDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.MistBgTop
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.Sapphire
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SuccessSoftEnd
import com.example.ui.theme.SurfaceWhite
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
  onToggleDarkMode: () -> Unit,
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onOpenTrade: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenPlans: () -> Unit,
  onOpenRefer: () -> Unit,
  onOpenNotifications: () -> Unit,
  onBuyPlan: (PlanSpec) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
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
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier.testTag("home_theme_toggle_button").size(48.dp).clip(CircleShape)
                    .background(SurfaceWhite.copy(alpha = 0.18f))
                    .border(1.dp, SurfaceWhite.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = onToggleDarkMode),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = if (state.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (state.darkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                    tint = if (state.darkMode) GoldLight else SurfaceWhite,
                    modifier = Modifier.size(20.dp),
                  )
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
                      modifier = Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-2).dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      AnimatedPulseDot(color = DangerRed, size = 7.dp)
                      Box(
                        modifier = Modifier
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
                  Text("Available Balance", style = MaterialTheme.typography.bodyMedium, color = glass.mutedText)
                  IconButton(onClick = onToggleHideBalance, modifier = Modifier.testTag("toggle_balance_button")) {
                    Icon(
                      imageVector = if (state.hideBalance) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                      contentDescription = stringResource(R.string.cd_toggle_balance),
                      tint = glass.mutedText,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
                AnimatedCounterText(
                  text = if (state.hideBalance) "₹••••" else CoimaxFormat.rupee(user?.balance ?: 0.0),
                  style = MaterialTheme.typography.displaySmall,
                  color = glass.titleText,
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
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(glass.subtleBg).padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              MiniStatTile(Icons.Filled.ConfirmationNumber, "Cards", "${state.availableScratchCards}", Modifier.weight(1f))
              MiniStatTile(Icons.Filled.Schedule, "Coins", "${user?.coinQty ?: 0}", Modifier.weight(1f))
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              ActionBannerButton("Market", "Live Market", listOf(SkyPrimary, Sapphire), onOpenTrade, Modifier.weight(1f).testTag("home_trade_button"))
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
          QuickTile(
            "Deposit", Icons.Filled.ArrowDownward,
            if (glass.isDark) listOf(SuccessSoftDark, SuccessSoftDark) else listOf(SuccessSoft, SuccessSoftEnd),
            if (glass.isDark) SuccessBright else SuccessGreen, onOpenDeposit, Modifier.weight(1f).testTag("quick_deposit_button"),
          )
          QuickTile(
            "Withdraw", Icons.Filled.ArrowUpward,
            if (glass.isDark) listOf(DangerSoftDark, DangerSoftDark) else listOf(DangerSoft, DangerSoftEnd),
            DangerRed, onOpenWithdraw, Modifier.weight(1f).testTag("quick_withdraw_button"),
          )
          QuickTile(
            "Plans", Icons.Filled.Inventory2,
            if (glass.isDark) listOf(glass.chipBg, Color(0xFF1A3A64)) else listOf(IceBlue, CyanGlow.copy(alpha = 0.65f)),
            glass.accentText, onOpenPlans, Modifier.weight(1f).testTag("quick_plans_button"),
          )
          QuickTile(
            "Refer", Icons.Filled.Groups,
            if (glass.isDark) listOf(GoldSoftDark, GoldSoftDark) else listOf(GoldSoftBg, GoldSoftBgEnd),
            if (glass.isDark) GoldLight else GoldAccent, onOpenRefer, Modifier.weight(1f).testTag("quick_refer_button"),
          )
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
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.2.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), pillShape)
              .clickable { scope.launch { listState.animateScrollToItem(0) } },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 22.dp, vertical = 13.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Back to Top", tint = SkyBright, modifier = Modifier.size(20.dp))
              Text("Back to Top", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.accentText)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniStatTile(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(
      modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(listOf(SkyBright, OceanBlue))),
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
private fun ActionBannerButton(
  title: String,
  subtitle: String,
  colors: List<Color>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interaction = remember { MutableInteractionSource() }
  Column(
    modifier = modifier.height(56.dp)
      .bounceScale(interaction)
      .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = colors.first().copy(alpha = 0.35f))
      .clip(RoundedCornerShape(16.dp))
      .background(Brush.linearGradient(colors))
      .clickable(interactionSource = interaction, indication = null, onClick = onClick),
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
  val glass = LocalCoimaxGlass.current
  val tileShape = RoundedCornerShape(18.dp)
  val interaction = remember { MutableInteractionSource() }
  Box(
    modifier = modifier
      .bounceScale(interaction)
      .shadow(8.dp, tileShape, ambientColor = SkyPrimary.copy(alpha = 0.10f), spotColor = NavyDeep.copy(alpha = 0.12f))
      .clip(tileShape)
      .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
      .border(1.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), tileShape)
      .clickable(interactionSource = interaction, indication = null, onClick = onClick),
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
      Text(label, style = MaterialTheme.typography.labelMedium, color = glass.titleText)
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
  val glass = LocalCoimaxGlass.current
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
            color = glass.accentText,
          )
          Box(
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
              .background(
                if (plan.category == PlanCategory.VIP) (if (glass.isDark) GoldSoftDark else GoldSoftBgEnd)
                else glass.chipBg
              )
              .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(
              badgeLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
              color = if (plan.category == PlanCategory.VIP) (if (glass.isDark) GoldLight else GoldAccent) else glass.accentText,
            )
          }
        }
        NextIncomeCountdownBadge(
          isGold = plan.isGold,
          modifier = Modifier.align(Alignment.CenterEnd).testTag("plan_countdown_${plan.id}"),
        )
      }
      Spacer(Modifier.height(10.dp))
      val context = androidx.compose.ui.platform.LocalContext.current
      if (plan.imageUrl.isNotBlank()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (glass.isDark) Color(0xFF11161F) else IceBlue)
            .border(1.2.dp, if (plan.isGold) GoldAccent.copy(alpha = 0.55f) else SkyBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        ) {
          coil.compose.AsyncImage(
            model = coil.request.ImageRequest.Builder(context).data(plan.imageUrl).crossfade(true).build(),
            contentDescription = plan.name,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          // Subtle bottom gradient scrim so overlaid price & tier badge stay super crisp
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(62.dp)
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                )
              ),
          )
          Box(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(10.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.linearGradient(if (plan.isGold) listOf(GoldAccent, GoldDeep) else listOf(NavyMid, SkyPrimary)))
              .border(1.dp, SurfaceWhite.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 5.dp),
          ) {
            Text(
              CoimaxFormat.rupee(plan.amount.toDouble()),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = SurfaceWhite,
            )
          }
        }
      } else {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.linearGradient(
                if (plan.isGold) {
                  if (glass.isDark) listOf(Color(0xFF231D11), Color(0xFF141820))
                  else listOf(GoldSoftBg.copy(alpha = 0.72f), IceBlue)
                } else {
                  if (glass.isDark) listOf(Color(0xFF102030), Color(0xFF1A222E))
                  else listOf(IceBlue, MistBgTop)
                }
              )
            )
            .border(1.dp, if (plan.isGold) GoldAccent.copy(alpha = 0.35f) else glass.border.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
          contentAlignment = Alignment.Center,
        ) {
          PlanArtwork(plan = plan, size = 104.dp)
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 8.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(if (plan.isGold) listOf(GoldAccent, GoldDeep) else listOf(NavyMid, SkyPrimary)))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          ) {
            Text(CoimaxFormat.rupee(plan.amount.toDouble()), style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
          }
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
        AnimatedGradientProgressBar(progress = pct, height = 8.dp)
        Spacer(Modifier.height(4.dp))
        Text("$left left · ${(pct * 100).roundToInt()}% complete", style = MaterialTheme.typography.bodySmall, color = glass.mutedText)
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
  val glass = LocalCoimaxGlass.current
  val formatted = CoimaxFormat.formatCountdown(secondsLeft)
  val bgColors =
    if (isGold) (if (glass.isDark) listOf(GoldSoftDark, GoldSoftDark) else listOf(GoldSoftBg, GoldSoftBgEnd))
    else (if (glass.isDark) listOf(glass.chipBg, Color(0xFF1A3A64)) else listOf(IceBlue, CyanGlow.copy(alpha = 0.45f)))
  val tint = if (isGold) (if (glass.isDark) GoldLight else GoldAccent) else glass.accentText
  val pillShape = RoundedCornerShape(14.dp)

  Row(
    modifier = modifier.clip(pillShape).background(Brush.linearGradient(bgColors))
      .border(1.dp, glass.glassBorderTop, pillShape)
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
  val glass = LocalCoimaxGlass.current
  Column(
    modifier = modifier.clip(RoundedCornerShape(12.dp))
      .background(if (glass.isDark) glass.subtleBg else SurfaceWhite.copy(alpha = 0.62f))
      .border(0.8.dp, glass.glassBorderTop, RoundedCornerShape(12.dp))
      .padding(vertical = 8.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(value, maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold), color = glass.accentText)
    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = glass.mutedText)
  }
}
