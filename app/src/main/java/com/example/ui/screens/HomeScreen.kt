package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.ActivePlan
import com.example.data.model.AppConfig
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.ui.CoimaxFormat
import com.example.ui.CoimaxUiState
import com.example.ui.components.AnimatedGradientProgressBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.PlanArtwork
import com.example.ui.components.SectionHeader
import com.example.ui.components.bounceScale
import com.example.ui.components.buildHomeActionItems
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.GoldSoftDark
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SuccessBright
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
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()
  val investPlans = remember(state.catalogPlans) {
    state.catalogPlans.filter { it.isActive && it.category == PlanCategory.INVEST }
  }
  val homeLayoutKey = state.config.homeLayoutKey.coerceIn(1, 10)
  val actionLayoutKey = state.config.actionLayoutKey.coerceIn(1, 10)
  val isClassic = homeLayoutKey == 1
  val sectionShift = if (isClassic) (-34).dp else 0.dp
  val cardShift = if (isClassic) (-30).dp else 0.dp
  val actions = buildHomeActionItems(
    onOpenDeposit = onOpenDeposit,
    onOpenWithdraw = onOpenWithdraw,
    onOpenPlans = onOpenPlans,
    onOpenRefer = onOpenRefer,
    onOpenTrade = onOpenTrade,
    onOpenHistory = onOpenHistory,
  )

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
        HomeDashboardHeaderAndActions(
          layoutKey = homeLayoutKey,
          actionLayoutKey = actionLayoutKey,
          state = state,
          topInset = topInset,
          actions = actions,
          onToggleHideBalance = onToggleHideBalance,
          onToggleDarkMode = onToggleDarkMode,
          onOpenNotifications = onOpenNotifications,
        )
      }

      item {
        if (!isClassic) Spacer(Modifier.height(10.dp))
        SectionHeader(
          title = "Invest Plans (${investPlans.size})",
          modifier = Modifier.offset(y = sectionShift),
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
          modifier = Modifier.offset(y = cardShift).padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }

      item {
        Box(
          modifier = Modifier.fillMaxWidth().offset(y = if (isClassic) (-18).dp else 4.dp).padding(top = 6.dp, bottom = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          val pillShape = RoundedCornerShape(24.dp)
          val topInteraction = remember { MutableInteractionSource() }
          Box(
            modifier = Modifier.testTag("home_back_to_top_button")
              .bounceScale(topInteraction, pressedScale = 0.93f)
              .shadow(10.dp, pillShape, spotColor = glass.accentPrimary.copy(alpha = 0.22f))
              .clip(pillShape)
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.2.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), pillShape)
              .clickable(interactionSource = topInteraction, indication = null) {
                scope.launch { listState.animateScrollToItem(0) }
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 22.dp, vertical = 13.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Back to Top", tint = glass.accentBright, modifier = Modifier.size(20.dp))
              Text("Back to Top", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.accentText)
            }
          }
        }
      }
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
      val context = LocalContext.current
      if (plan.imageUrl.isNotBlank()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (glass.isDark) glass.subtleBg else glass.chipBg)
            .border(
              1.2.dp,
              if (plan.isGold) GoldAccent.copy(alpha = 0.55f) else glass.accentBright.copy(alpha = 0.45f),
              RoundedCornerShape(18.dp),
            ),
        ) {
          AsyncImage(
            model = ImageRequest.Builder(context).data(plan.imageUrl).crossfade(true).build(),
            contentDescription = plan.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(62.dp)
              .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)))),
          )
          // Price pill on top of plan photo — dynamically styled by Admin Config
          Box(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(10.dp)
              .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = glass.priceBadgeStart.copy(alpha = 0.45f))
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.linearGradient(listOf(glass.priceBadgeStart, glass.priceBadgeEnd)))
              .border(1.1.dp, glass.priceBadgeBorder, RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 5.dp),
          ) {
            Text(
              CoimaxFormat.rupee(plan.amount.toDouble()),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = glass.priceBadgeText,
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
                  if (glass.isDark) listOf(Color(0xFF231D11), glass.subtleBg)
                  else listOf(GoldSoftBg.copy(alpha = 0.72f), glass.chipBg)
                } else {
                  listOf(glass.chipBg, glass.subtleBg)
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
              .background(Brush.linearGradient(listOf(glass.priceBadgeStart, glass.priceBadgeEnd)))
              .border(1.dp, glass.priceBadgeBorder, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          ) {
            Text(CoimaxFormat.rupee(plan.amount.toDouble()), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = glass.priceBadgeText)
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      val cycleIncomeLabel =
        if (plan.durationUnit == com.example.data.model.DurationUnit.DAY) "Daily Income"
        else "Per ${plan.durationUnit.shortLabel.replaceFirstChar { it.uppercase() }} Income"
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.horizontalGradient(
              if (glass.isDark) listOf(com.example.ui.theme.SuccessSoftDark, glass.subtleBg)
              else listOf(com.example.ui.theme.SuccessSoft, glass.chipBg.copy(alpha = 0.72f))
            )
          )
          .border(
            1.dp,
            if (glass.isDark) SuccessBright.copy(alpha = 0.35f) else SuccessBright.copy(alpha = 0.45f),
            RoundedCornerShape(14.dp),
          )
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          com.example.ui.components.AnimatedPulseDot(
            color = if (glass.isDark) SuccessBright else com.example.ui.theme.SuccessGreen,
            size = 5.dp,
          )
          Text(
            text = cycleIncomeLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (glass.isDark) SuccessBright else com.example.ui.theme.SuccessGreen,
          )
        }
        Text(
          text = "+${CoimaxFormat.rupee(perCycle)}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
          color = if (glass.isDark) SuccessBright else com.example.ui.theme.SuccessGreen,
          modifier = Modifier.testTag("plan_daily_income_${plan.id}"),
        )
      }
      Spacer(Modifier.height(10.dp))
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
        AnimatedGradientProgressBar(
          progress = pct,
          height = 8.dp,
          startColor = glass.accentBright,
          endColor = SuccessBright,
        )
        Spacer(Modifier.height(4.dp))
        Text("$left left · ${(pct * 100).roundToInt()}% complete", style = MaterialTheme.typography.bodySmall, color = glass.mutedText)
      }
      Spacer(Modifier.height(12.dp))
      GradientButton(
        text = if (isActive) "Active" else "Buy Now · ${CoimaxFormat.rupee(plan.amount.toDouble())}",
        enabled = !isActive && !isBusy,
        isBuyButton = !isActive,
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
    if (glass.isDark) listOf(Color(0xFF0C4A6E).copy(alpha = 0.72f), Color(0xFF075985).copy(alpha = 0.56f))
    else listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD))
  val borderColor = if (glass.isDark) Color(0xFF38BDF8).copy(alpha = 0.55f) else Color(0xFF0284C7).copy(alpha = 0.35f)
  val tint = if (glass.isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
  val pillShape = RoundedCornerShape(14.dp)

  Row(
    modifier = modifier.clip(pillShape).background(Brush.linearGradient(bgColors))
      .border(1.dp, borderColor, pillShape)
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
