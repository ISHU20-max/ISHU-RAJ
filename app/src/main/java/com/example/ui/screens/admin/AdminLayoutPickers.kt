package com.example.ui.screens.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.HomeActionsShowcase
import com.example.ui.components.HomeLayoutCatalog
import com.example.ui.components.LayoutOptionMeta
import com.example.ui.components.bounceScale
import com.example.ui.components.buildHomeActionItems
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SurfaceWhite

@Composable
internal fun AdminLayoutCustomizationSection(
  selectedHomeLayout: Int,
  onSelectHomeLayout: (Int) -> Unit,
  selectedActionLayout: Int,
  onSelectActionLayout: (Int) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val currentHome = HomeLayoutCatalog.homeMeta(selectedHomeLayout)
  val currentAction = HomeLayoutCatalog.actionMeta(selectedActionLayout)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 1. 10 Home Page Layouts
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.DashboardCustomize, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Home Page Layout (10 Styles)", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Selected: #${currentHome.id} ${currentHome.name} — ${currentHome.subtitle}. Save below to apply for all users.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))
      LayoutOptionGrid(
        options = HomeLayoutCatalog.homeLayouts,
        selectedId = currentHome.id,
        onSelect = onSelectHomeLayout,
        testTagPrefix = "admin_home_layout",
      )
    }

    // 2. 10 Quick Action & Feature Styles (Deposit, Withdraw, Plans, Refer, Market, History)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.GridView, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Actions & Features Style (10 Styles)", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Styles Deposit, Withdraw, Plans, Refer, Market & History. Selected: #${currentAction.id} ${currentAction.name}.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))

      // Live interactive preview of the selected Action layout
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(glass.subtleBg)
          .border(1.dp, glass.border, RoundedCornerShape(16.dp))
          .padding(10.dp),
      ) {
        val previewItems = buildHomeActionItems({}, {}, {}, {}, {}, {})
        HomeActionsShowcase(styleKey = currentAction.id, items = previewItems)
      }

      Spacer(Modifier.height(10.dp))
      LayoutOptionGrid(
        options = HomeLayoutCatalog.actionLayouts,
        selectedId = currentAction.id,
        onSelect = onSelectActionLayout,
        testTagPrefix = "admin_action_layout",
      )
    }
  }
}

@Composable
private fun LayoutOptionGrid(
  options: List<LayoutOptionMeta>,
  selectedId: Int,
  onSelect: (Int) -> Unit,
  testTagPrefix: String,
) {
  val glass = LocalCoimaxGlass.current
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    options.chunked(2).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { option ->
          val selected = option.id == selectedId
          val interaction = remember { MutableInteractionSource() }
          val shape = RoundedCornerShape(14.dp)
          Row(
            modifier = Modifier
              .weight(1f)
              .testTag("${testTagPrefix}_${option.id}")
              .minimumInteractiveComponentSize()
              .bounceScale(interaction, pressedScale = 0.95f)
              .clip(shape)
              .background(if (selected) glass.chipBg else glass.subtleBg)
              .border(if (selected) 2.dp else 1.dp, if (selected) glass.accentBright else glass.border, shape)
              .clickable(interactionSource = interaction, indication = null) { onSelect(option.id) }
              .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) glass.accentPrimary else glass.border.copy(alpha = 0.35f)),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = SurfaceWhite, modifier = Modifier.size(15.dp))
              } else {
                Text("${option.id}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                option.name,
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                  fontSize = 11.5.sp,
                ),
                color = glass.titleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                option.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = glass.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
      }
    }
  }
}
