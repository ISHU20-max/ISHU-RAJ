package com.example.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.PlanCatalog
import com.example.data.model.PlanSpec
import com.example.ui.CoimaxUiState
import com.example.ui.components.SectionHeader

@Composable
fun PlansScreen(
  state: CoimaxUiState,
  onBack: () -> Unit,
  onBuyPlan: (PlanSpec) -> Unit,
) {
  val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(top = topInset + 10.dp, bottom = 112.dp),
  ) {
    item {
      SectionHeader(title = "All Invest Plans", actionLabel = "Back", onAction = onBack)
      Spacer(Modifier.height(6.dp))
    }
    items(PlanCatalog.plans, key = { it.amount }) { plan ->
      val active = state.activePlans.firstOrNull { it.planAmount == plan.amount }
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
