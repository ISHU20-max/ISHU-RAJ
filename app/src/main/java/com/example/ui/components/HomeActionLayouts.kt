package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DangerBright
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
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SuccessSoftEnd
import com.example.ui.theme.SurfaceWhite

data class LayoutOptionMeta(
  val id: Int,
  val name: String,
  val subtitle: String,
)

object HomeLayoutCatalog {
  val homeLayouts: List<LayoutOptionMeta> = listOf(
    LayoutOptionMeta(1, "Classic Glass", "Hero header + overlapping wallet card"),
    LayoutOptionMeta(2, "Executive Split", "Side-by-side Balance & Portfolio cards"),
    LayoutOptionMeta(3, "Bento Grid", "Asymmetric modern Bento dashboard"),
    LayoutOptionMeta(4, "Centered Vault", "Giant centered frosted balance vault"),
    LayoutOptionMeta(5, "Fintech Dock", "Slim top ribbon + floating glass dock"),
    LayoutOptionMeta(6, "Card Stack", "Layered stacked liquid glass deck"),
    LayoutOptionMeta(7, "Minimalist Neo", "Clean editorial balance + hairline rules"),
    LayoutOptionMeta(8, "Trading Terminal", "Market & Coins spotlight first"),
    LayoutOptionMeta(9, "Orbit Hub", "Circular glass wallet orb centerpiece"),
    LayoutOptionMeta(10, "Magazine Luxe", "Bold dual-tone executive showcase"),
  )

  val actionLayouts: List<LayoutOptionMeta> = listOf(
    LayoutOptionMeta(1, "Soft Glass", "2 wide banners + 4 glass icon tiles"),
    LayoutOptionMeta(2, "Neon Pill Dock", "Scrollable glowing capsule pills"),
    LayoutOptionMeta(3, "3×2 Glass Grid", "Symmetric 3-column luxury grid"),
    LayoutOptionMeta(4, "2×3 Wide Cards", "Two-column icon + title + subtitle"),
    LayoutOptionMeta(5, "Gradient Hero", "Bold full-gradient glossy cards"),
    LayoutOptionMeta(6, "Crystal Outline", "Frosted clear tiles with bright rim"),
    LayoutOptionMeta(7, "Circle Medallions", "Floating round medallions + labels"),
    LayoutOptionMeta(8, "Grouped Rows", "iOS-style glass list with chevrons"),
    LayoutOptionMeta(9, "Ticket Tags", "Bold badge cards with corner tags"),
    LayoutOptionMeta(10, "Glass Capsules", "Bevelled capsule buttons + sheen"),
  )

  fun homeMeta(id: Int): LayoutOptionMeta = homeLayouts.firstOrNull { it.id == id } ?: homeLayouts.first()
  fun actionMeta(id: Int): LayoutOptionMeta = actionLayouts.firstOrNull { it.id == id } ?: actionLayouts.first()
}

data class HomeActionItem(
  val key: String,
  val label: String,
  val subtitle: String,
  val tag: String,
  val icon: ImageVector,
  val bgColorsLight: List<Color>,
  val bgColorsDark: List<Color>,
  val gradColors: List<Color>,
  val tintLight: Color,
  val tintDark: Color,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
fun buildHomeActionItems(
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onOpenPlans: () -> Unit,
  onOpenRefer: () -> Unit,
  onOpenTrade: () -> Unit,
  onOpenHistory: () -> Unit,
): List<HomeActionItem> {
  val glass = LocalCoimaxGlass.current
  return listOf(
    HomeActionItem(
      key = "deposit", label = "Deposit", subtitle = "Add funds", tag = "ADD",
      icon = Icons.Filled.ArrowDownward,
      bgColorsLight = listOf(SuccessSoft, SuccessSoftEnd),
      bgColorsDark = listOf(SuccessSoftDark, SuccessSoftDark),
      gradColors = listOf(SuccessBright, SuccessGreen),
      tintLight = SuccessGreen, tintDark = SuccessBright,
      testTag = "quick_deposit_button", onClick = onOpenDeposit,
    ),
    HomeActionItem(
      key = "withdraw", label = "Withdraw", subtitle = "Cash out", tag = "PAY",
      icon = Icons.Filled.ArrowUpward,
      bgColorsLight = listOf(DangerSoft, DangerSoftEnd),
      bgColorsDark = listOf(DangerSoftDark, DangerSoftDark),
      gradColors = listOf(DangerBright, DangerRed),
      tintLight = DangerRed, tintDark = DangerBright,
      testTag = "quick_withdraw_button", onClick = onOpenWithdraw,
    ),
    HomeActionItem(
      key = "plans", label = "Plans", subtitle = "VIP & Invest", tag = "EARN",
      icon = Icons.Filled.Inventory2,
      bgColorsLight = listOf(glass.chipBg, glass.accentGlow.copy(alpha = 0.55f)),
      bgColorsDark = listOf(glass.chipBg, glass.accentDeep),
      gradColors = listOf(glass.accentBright, glass.accentPrimary),
      tintLight = glass.accentText, tintDark = glass.accentGlow,
      testTag = "quick_plans_button", onClick = onOpenPlans,
    ),
    HomeActionItem(
      key = "refer", label = "Refer", subtitle = "Invite & earn", tag = "BONUS",
      icon = Icons.Filled.Groups,
      bgColorsLight = listOf(GoldSoftBg, GoldSoftBgEnd),
      bgColorsDark = listOf(GoldSoftDark, GoldSoftDark),
      gradColors = listOf(GoldAccent, GoldDeep),
      tintLight = GoldAccent, tintDark = GoldLight,
      testTag = "quick_refer_button", onClick = onOpenRefer,
    ),
    HomeActionItem(
      key = "market", label = "Market", subtitle = "Live Market", tag = "LIVE",
      icon = Icons.Filled.ShowChart,
      bgColorsLight = listOf(glass.chipBg, glass.accentGlow.copy(alpha = 0.5f)),
      bgColorsDark = listOf(glass.chipBg, glass.accentDeep),
      gradColors = listOf(glass.accentBright, glass.accentPrimary),
      tintLight = glass.accentPrimary, tintDark = glass.accentGlow,
      testTag = "home_trade_button", onClick = onOpenTrade,
    ),
    HomeActionItem(
      key = "history", label = "History", subtitle = "All records", tag = "LOG",
      icon = Icons.Filled.History,
      bgColorsLight = listOf(glass.subtleBg, glass.chipBg),
      bgColorsDark = listOf(glass.subtleBg, glass.accentDeep),
      gradColors = listOf(glass.accentPrimary, glass.accentDeep),
      tintLight = glass.accentDeep, tintDark = glass.accentGlow,
      testTag = "home_history_button", onClick = onOpenHistory,
    ),
  )
}

/**
 * Renders Deposit, Withdraw, Plans, Refer, Market & History in 10 distinct styles
 * chosen by Admin in Config.
 */
@Composable
fun HomeActionsShowcase(
  styleKey: Int,
  items: List<HomeActionItem>,
  modifier: Modifier = Modifier,
) {
  val normalized = styleKey.coerceIn(1, 10)
  val deposit = items[0]
  val withdraw = items[1]
  val plans = items[2]
  val refer = items[3]
  val market = items[4]
  val history = items[5]
  val quick4 = listOf(deposit, withdraw, plans, refer)

  when (normalized) {
    1 -> ActionStyleSoftGlass(market, history, quick4, modifier)
    2 -> ActionStyleNeonPillDock(items, modifier)
    3 -> ActionStyleThreeByTwoGrid(items, modifier)
    4 -> ActionStyleTwoByThreeWide(items, modifier)
    5 -> ActionStyleGradientHero(items, modifier)
    6 -> ActionStyleCrystalOutline(items, modifier)
    7 -> ActionStyleCircleMedallions(items, modifier)
    8 -> ActionStyleGroupedRows(items, modifier)
    9 -> ActionStyleTicketTags(items, modifier)
    else -> ActionStyleGlassCapsules(items, modifier)
  }
}

@Composable
fun ThemedActionBannerButton(
  item: HomeActionItem,
  modifier: Modifier = Modifier,
  darkVariant: Boolean = false,
) {
  val glass = LocalCoimaxGlass.current
  val colors = if (darkVariant) listOf(glass.accentPrimary, glass.accentDeep) else listOf(glass.accentBright, glass.accentPrimary)
  val interaction = remember { MutableInteractionSource() }
  Column(
    modifier = modifier
      .testTag(item.testTag)
      .height(56.dp)
      .bounceScale(interaction, pressedScale = 0.94f)
      .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = colors.first().copy(alpha = 0.36f))
      .clip(RoundedCornerShape(16.dp))
      .background(Brush.linearGradient(colors))
      .border(1.dp, SurfaceWhite.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
      .clickable(interactionSource = interaction, indication = null, onClick = item.onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(item.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = SurfaceWhite)
    Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.86f))
  }
}

@Composable
private fun ActionStyleSoftGlass(
  market: HomeActionItem,
  history: HomeActionItem,
  quick4: List<HomeActionItem>,
  modifier: Modifier,
) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      ThemedActionBannerButton(market, Modifier.weight(1f), darkVariant = false)
      ThemedActionBannerButton(history, Modifier.weight(1f), darkVariant = true)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      quick4.forEach { item ->
        val shape = RoundedCornerShape(18.dp)
        val interaction = remember { MutableInteractionSource() }
        val bg = if (glass.isDark) item.bgColorsDark else item.bgColorsLight
        val tint = if (glass.isDark) item.tintDark else item.tintLight
        Box(
          modifier = Modifier
            .weight(1f)
            .testTag(item.testTag)
            .bounceScale(interaction)
            .shadow(8.dp, shape, ambientColor = glass.accentPrimary.copy(alpha = 0.10f), spotColor = glass.accentDeep.copy(alpha = 0.12f))
            .clip(shape)
            .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
            .border(1.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), shape)
            .clickable(interactionSource = interaction, indication = null, onClick = item.onClick),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier.size(36.dp).clip(RoundedCornerShape(11.dp)).background(Brush.linearGradient(bg)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(item.label, style = MaterialTheme.typography.labelMedium, color = glass.titleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleNeonPillDock(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items.forEach { item ->
      val interaction = remember { MutableInteractionSource() }
      val tint = if (glass.isDark) item.tintDark else item.tintLight
      Row(
        modifier = Modifier
          .testTag(item.testTag)
          .minimumInteractiveComponentSize()
          .bounceScale(interaction, pressedScale = 0.92f)
          .shadow(8.dp, RoundedCornerShape(28.dp), spotColor = item.gradColors.first().copy(alpha = 0.25f))
          .clip(RoundedCornerShape(28.dp))
          .background(Brush.horizontalGradient(listOf(glass.glassTop, glass.glassBottom)))
          .border(1.2.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
          .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier.size(28.dp).clip(CircleShape).background(Brush.linearGradient(item.gradColors)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(item.icon, contentDescription = item.label, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
        }
        Text(item.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
      }
    }
  }
}

@Composable
private fun ActionStyleThreeByTwoGrid(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(3).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(20.dp)
          val bg = if (glass.isDark) item.bgColorsDark else item.bgColorsLight
          val tint = if (glass.isDark) item.tintDark else item.tintLight
          Column(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction)
              .shadow(8.dp, shape, spotColor = glass.accentDeep.copy(alpha = 0.14f))
              .clip(shape)
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.dp, Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)), shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
              .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(bg)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(21.dp))
            }
            Text(item.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText, maxLines = 1)
            Text(item.subtitle, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = glass.mutedText, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleTwoByThreeWide(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(2).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(18.dp)
          val bg = if (glass.isDark) item.bgColorsDark else item.bgColorsLight
          val tint = if (glass.isDark) item.tintDark else item.tintLight
          Row(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction, pressedScale = 0.95f)
              .shadow(6.dp, shape, spotColor = glass.accentDeep.copy(alpha = 0.12f))
              .clip(shape)
              .background(Brush.linearGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.dp, glass.glassBorderTop, shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
              .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(bg)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(item.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText, maxLines = 1)
              Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText, maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleGradientHero(items: List<HomeActionItem>, modifier: Modifier) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(3).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(18.dp)
          Box(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction, pressedScale = 0.93f)
              .shadow(10.dp, shape, spotColor = item.gradColors.first().copy(alpha = 0.40f))
              .clip(shape)
              .background(Brush.linearGradient(item.gradColors))
              .border(1.dp, SurfaceWhite.copy(alpha = 0.42f), shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick),
          ) {
            Box(
              modifier = Modifier.fillMaxWidth().height(20.dp)
                .background(Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.25f), Color.Transparent))),
            )
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(item.icon, contentDescription = item.label, tint = SurfaceWhite, modifier = Modifier.size(22.dp))
              Text(item.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = SurfaceWhite, maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleCrystalOutline(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(3).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(16.dp)
          val tint = if (glass.isDark) item.tintDark else item.tintLight
          Column(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction)
              .clip(shape)
              .background(tint.copy(alpha = if (glass.isDark) 0.10f else 0.06f))
              .border(1.5.dp, tint.copy(alpha = 0.65f), shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
              .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(22.dp))
            Text(item.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = tint, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleCircleMedallions(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    items.chunked(3).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          Column(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction, pressedScale = 0.90f)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .shadow(10.dp, CircleShape, spotColor = item.gradColors.first().copy(alpha = 0.36f))
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(item.gradColors.first(), item.gradColors.last())))
                .border(2.dp, SurfaceWhite.copy(alpha = 0.85f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(item.icon, contentDescription = item.label, tint = SurfaceWhite, modifier = Modifier.size(24.dp))
            }
            Text(item.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.titleText, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleGroupedRows(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 22.dp) {
    items.forEachIndexed { idx, item ->
      val interaction = remember { MutableInteractionSource() }
      val tint = if (glass.isDark) item.tintDark else item.tintLight
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .testTag(item.testTag)
          .bounceScale(interaction, pressedScale = 0.97f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
          .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Brush.linearGradient(item.gradColors)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(item.icon, contentDescription = item.label, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(item.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
          Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
      }
      if (idx < items.lastIndex) HorizontalDivider(color = glass.divider)
    }
  }
}

@Composable
private fun ActionStyleTicketTags(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(3).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(18.dp)
          val tint = if (glass.isDark) item.tintDark else item.tintLight
          Box(
            modifier = Modifier
              .weight(1f)
              .testTag(item.testTag)
              .bounceScale(interaction, pressedScale = 0.93f)
              .shadow(8.dp, shape, spotColor = glass.accentDeep.copy(alpha = 0.14f))
              .clip(shape)
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.2.dp, glass.glassBorderTop, shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
              .padding(vertical = 12.dp, horizontal = 8.dp),
          ) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .rotate(8f)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.linearGradient(item.gradColors))
                .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
              Text(item.tag, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Black), color = SurfaceWhite)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(22.dp))
              Text(item.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp), color = glass.titleText, maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActionStyleGlassCapsules(items: List<HomeActionItem>, modifier: Modifier) {
  val glass = LocalCoimaxGlass.current
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.chunked(2).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { item ->
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(30.dp)
          Box(
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .testTag(item.testTag)
              .bounceScale(interaction, pressedScale = 0.94f)
              .shadow(10.dp, shape, spotColor = item.gradColors.first().copy(alpha = 0.25f))
              .clip(shape)
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(1.4.dp, Brush.verticalGradient(listOf(SurfaceWhite.copy(alpha = 0.92f), item.gradColors.first().copy(alpha = 0.45f))), shape)
              .clickable(interactionSource = interaction, indication = null, onClick = item.onClick)
              .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(item.gradColors)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(item.icon, contentDescription = item.label, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
              }
              Text(item.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText, maxLines = 1)
              Spacer(Modifier.width(2.dp))
            }
          }
        }
      }
    }
  }
}
