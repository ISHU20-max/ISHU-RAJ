package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.DurationUnit
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.ui.CoimaxFormat
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerLight
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted

@Composable
fun AdminPlansContent(
  plans: List<PlanSpec>,
  isBusy: Boolean,
  onUpsertPlan: (PlanSpec) -> Unit,
  onDeletePlan: (String) -> Unit,
) {
  var filterCategory by remember { mutableStateOf(PlanCategory.INVEST) }
  var editingPlan by remember { mutableStateOf<PlanSpec?>(null) }

  if (editingPlan != null) {
    PlanEditorDialog(
      initial = editingPlan!!,
      isBusy = isBusy,
      onDismiss = { editingPlan = null },
      onSave = {
        onUpsertPlan(it)
        editingPlan = null
      },
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf(PlanCategory.INVEST, PlanCategory.VIP).forEach { cat ->
        val selected = filterCategory == cat
        Box(
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) (if (cat == PlanCategory.VIP) GoldAccent else NavyMid) else IceBlue)
            .clickable { filterCategory = cat }
            .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(cat.title, style = MaterialTheme.typography.labelLarge, color = if (selected) SurfaceWhite else OceanBlue)
        }
      }
    }

    GradientButton(
      text = "+ Add New ${if (filterCategory == PlanCategory.VIP) "VIP" else "Invest"} Plan",
      isSuccess = true,
      onClick = {
        editingPlan = PlanSpec(
          id = "",
          category = filterCategory,
          amount = if (filterCategory == PlanCategory.VIP) 1000 else 20000,
          name = "",
          dailyRate = if (filterCategory == PlanCategory.VIP) 0.05 else 0.03,
          durationValue = if (filterCategory == PlanCategory.VIP) 1 else 15,
          durationUnit = DurationUnit.DAY,
          sortOrder = (plans.maxOfOrNull { it.sortOrder } ?: 30) + 1,
          isActive = true,
        )
      },
      testTag = "admin_add_plan_button",
    )

    val visible = plans.filter { it.category == filterCategory }
    visible.forEach { plan ->
      GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          AsyncImage(
            model = plan.imageUrl.ifBlank { plan.coinRes },
            contentDescription = plan.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(IceBlue).height(52.dp).fillMaxWidth(0.18f),
          )
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(plan.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = NavyMid)
              if (!plan.isActive) {
                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(GoldSoftBg).padding(horizontal = 5.dp, vertical = 1.dp)) {
                  Text("HIDDEN", style = MaterialTheme.typography.labelSmall, color = GoldTextDark)
                }
              }
            }
            Text(
              "${CoimaxFormat.rupee(plan.amount.toDouble())} · ${plan.formattedRate()} / ${plan.durationUnit.shortLabel} · ${plan.formattedDuration()}",
              style = MaterialTheme.typography.bodySmall,
              color = SuccessGreen,
            )
            if (plan.imageUrl.isNotBlank()) {
              Text("Custom image set", style = MaterialTheme.typography.labelSmall, color = OceanBlue)
            }
          }
          IconButton(onClick = { editingPlan = plan }) {
            Icon(Icons.Filled.Edit, contentDescription = "Edit plan", tint = OceanBlue)
          }
          IconButton(onClick = { onDeletePlan(plan.id) }) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete plan", tint = DangerRed)
          }
        }
      }
    }
  }
}

@Composable
private fun PlanEditorDialog(
  initial: PlanSpec,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (PlanSpec) -> Unit,
) {
  var name by remember { mutableStateOf(initial.name) }
  var price by remember { mutableStateOf(initial.amount.toString()) }
  var ratePercent by remember { mutableStateOf((initial.dailyRate * 100.0).toString()) }
  var durationVal by remember { mutableStateOf(initial.durationValue.toString()) }
  var durationUnit by remember { mutableStateOf(initial.durationUnit) }
  var category by remember { mutableStateOf(initial.category) }
  var imageUrl by remember { mutableStateOf(initial.imageUrl) }
  var isActive by remember { mutableStateOf(initial.isActive) }
  var errorText by remember { mutableStateOf("") }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
      shape = RoundedCornerShape(24.dp),
      color = SurfaceWhite,
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          if (initial.id.isBlank()) "Add New Plan" else "Edit ${initial.name}",
          style = MaterialTheme.typography.titleLarge,
          color = NavyMid,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          listOf(PlanCategory.INVEST, PlanCategory.VIP).forEach { c ->
            val sel = category == c
            Box(
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
                .background(if (sel) NavyMid else IceBlue).clickable { category = c }.padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(c.title, style = MaterialTheme.typography.labelLarge, color = if (sel) SurfaceWhite else OceanBlue)
            }
          }
        }
        AdminInput(name, { name = it }, "Plan Name")
        AdminInput(price, { price = it.filter { ch -> ch.isDigit() } }, "Plan Price (₹)", KeyboardType.Number)
        AdminInput(ratePercent, { ratePercent = it }, "Daily / Cycle Rate % (0.1% to unlimited)", KeyboardType.Decimal)
        AdminInput(durationVal, { durationVal = it.filter { ch -> ch.isDigit() } }, "Duration Value (e.g. 15, 30, 60)", KeyboardType.Number)

        Text("Duration Unit (Seconds to Years)", style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DurationUnit.entries.forEach { u ->
            val sel = durationUnit == u
            Box(
              modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
                .background(if (sel) SkyPrimary else IceBlue).clickable { durationUnit = u }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(u.label, style = MaterialTheme.typography.labelMedium, color = if (sel) SurfaceWhite else OceanBlue)
            }
          }
        }

        AdminInput(imageUrl, { imageUrl = it.trim() }, "Plan Image URL (optional, https://...)")

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Visible to Users", style = MaterialTheme.typography.bodyMedium, color = NavyMid)
          Switch(checked = isActive, onCheckedChange = { isActive = it })
        }

        if (errorText.isNotBlank()) {
          Text(errorText, style = MaterialTheme.typography.bodySmall, color = DangerRed)
        }

        HorizontalDivider(color = DividerLight)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = IceBlue,
            onClick = onDismiss,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("Cancel", style = MaterialTheme.typography.labelLarge, color = OceanBlue)
            }
          }
          Box(modifier = Modifier.weight(1f)) {
            GradientButton(
              text = if (isBusy) "Saving..." else "Save Plan",
              isSuccess = true,
              enabled = !isBusy,
              onClick = {
                val pAmt = price.toIntOrNull() ?: 0
                val pRatePct = ratePercent.toDoubleOrNull() ?: 0.0
                val pDur = durationVal.toIntOrNull() ?: 0
                if (name.trim().length < 2) { errorText = "Enter a valid plan name."; return@GradientButton }
                if (pAmt < 1) { errorText = "Enter valid price."; return@GradientButton }
                if (pRatePct < 0.1) { errorText = "Rate must be at least 0.1%."; return@GradientButton }
                if (pDur < 1) { errorText = "Duration must be at least 1."; return@GradientButton }
                onSave(
                  initial.copy(
                    category = category,
                    name = name.trim(),
                    amount = pAmt,
                    dailyRate = pRatePct / 100.0,
                    durationValue = pDur,
                    durationUnit = durationUnit,
                    durationSeconds = pDur.toLong() * durationUnit.secondsPerUnit,
                    imageUrl = imageUrl.trim(),
                    isGold = category == PlanCategory.VIP || pAmt >= 2_000,
                    isActive = isActive,
                  )
                )
              },
              testTag = "admin_save_plan_button",
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun AdminInput(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  singleLine: Boolean = true,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = singleLine,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(12.dp),
    colors = OutlinedTextFieldDefaults.colors(
      unfocusedContainerColor = InputBg,
      focusedContainerColor = InputBg,
      unfocusedBorderColor = BorderSoft,
      focusedBorderColor = SkyPrimary,
    ),
    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
  )
}
