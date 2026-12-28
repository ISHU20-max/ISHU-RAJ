package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.ui.CoimaxUiState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(
  state: CoimaxUiState,
  onRefresh: () -> Unit,
  onBack: () -> Unit,
  onBuyPlan: (PlanSpec) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  var selectedCategory by remember { mutableStateOf(PlanCategory.INVEST) }

  val filteredPlans = remember(state.catalogPlans, selectedCategory) {
    state.catalogPlans.filter { it.isActive && it.category == selectedCategory }
  }

  PullToRefreshBox(
    isRefreshing = state.isRefreshing,
    onRefresh = onRefresh,
    modifier = Modifier.fillMaxSize(),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 116.dp),
    ) {
      item {
        SectionHeader(title = "Plans & VIP", actionLabel = "Back", onAction = onBack)
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          CategoryTab(
            label = "Invest Plans",
            selected = selectedCategory == PlanCategory.INVEST,
            isGold = false,
            modifier = Modifier.weight(1f).testTag("plans_tab_invest"),
          ) { selectedCategory = PlanCategory.INVEST }
          CategoryTab(
            label = "VIP Plans",
            selected = selectedCategory == PlanCategory.VIP,
            isGold = true,
            modifier = Modifier.weight(1f).testTag("plans_tab_vip"),
          ) { selectedCategory = PlanCategory.VIP }
        }
        Spacer(Modifier.height(8.dp))
      }

      items(filteredPlans, key = { it.id }) { plan ->
        val active = state.activePlans.firstOrNull {
          it.planId == plan.id || (it.planAmount == plan.amount && it.planName.equals(plan.name, ignoreCase = true))
        }
        PlanCard(
          plan = plan,
          config = state.config,
          activePlan = active,
          isBusy = state.isBusy,
          onBuy = { onBuyPlan(plan) },
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun CategoryTab(
  label: String,
  selected: Boolean,
  isGold: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val bg =
    when {
      selected && isGold -> Brush.linearGradient(listOf(GoldAccent, GoldDeep))
      selected -> Brush.linearGradient(listOf(glass.accentBright, glass.accentDeep))
      else -> Brush.linearGradient(listOf(glass.chipBg, glass.chipBg))
    }
  Box(
    modifier = modifier.height(48.dp).clip(RoundedCornerShape(14.dp)).background(bg).clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
      color = if (selected) SurfaceWhite else glass.accentText,
    )
  }
}
