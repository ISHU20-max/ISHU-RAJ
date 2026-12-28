package com.example.ui.screens.admin

import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DurationUnit
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.data.remote.ImageUploadResult
import com.example.ui.CoimaxFormat
import com.example.ui.components.AnimatedLiquidSwitch
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite

@Composable
fun AdminPlansContent(
  plans: List<PlanSpec>,
  isBusy: Boolean,
  onUpsertPlan: (PlanSpec) -> Unit,
  onDeletePlan: (String) -> Unit,
  onReorderPlans: (List<PlanSpec>) -> Unit,
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val density = LocalDensity.current
  val gapPx = remember(density) { with(density) { 10.dp.toPx() } }
  val fallbackHeightPx = remember(density) { with(density) { 84.dp.toPx() } }

  var filterCategory by remember { mutableStateOf(PlanCategory.INVEST) }
  var editingPlan by remember { mutableStateOf<PlanSpec?>(null) }

  var orderedPlans by remember(filterCategory) {
    mutableStateOf(plans.filter { it.category == filterCategory })
  }
  val itemHeights = remember(filterCategory) { mutableStateMapOf<String, Int>() }
  var draggingPlanId by remember { mutableStateOf<String?>(null) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  var orderAtDragStart by remember { mutableStateOf<List<String>>(emptyList()) }

  LaunchedEffect(plans, filterCategory, draggingPlanId) {
    if (draggingPlanId == null) {
      orderedPlans = plans.filter { it.category == filterCategory }
    }
  }

  val latestOrdered by rememberUpdatedState(orderedPlans)
  val latestOrderAtStart by rememberUpdatedState(orderAtDragStart)

  if (editingPlan != null) {
    PlanEditorDialog(
      initial = editingPlan!!,
      isBusy = isBusy,
      onUploadImage = onUploadImage,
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
            .background(if (selected) (if (cat == PlanCategory.VIP) GoldAccent else NavyMid) else glass.chipBg)
            .clickable { filterCategory = cat }
            .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(cat.title, style = MaterialTheme.typography.labelLarge, color = if (selected) SurfaceWhite else glass.accentText)
        }
      }
    }

    GradientButton(
      text = "+ Add New ${if (filterCategory == PlanCategory.VIP) "VIP" else "Invest"} Plan",
      isSuccess = true,
      onClick = {
        val catBase = if (filterCategory == PlanCategory.VIP) 1000 else 0
        val nextSort = (plans.filter { it.category == filterCategory }.maxOfOrNull { it.sortOrder } ?: catBase) + 1
        editingPlan = PlanSpec(
          id = "",
          category = filterCategory,
          amount = if (filterCategory == PlanCategory.VIP) 1000 else 20000,
          name = "",
          dailyRate = if (filterCategory == PlanCategory.VIP) 0.05 else 0.03,
          durationValue = if (filterCategory == PlanCategory.VIP) 1 else 15,
          durationUnit = DurationUnit.DAY,
          sortOrder = nextSort,
          isActive = true,
        )
      },
      testTag = "admin_add_plan_button",
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(glass.subtleBg)
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(Icons.Filled.DragIndicator, contentDescription = null, tint = glass.accentText, modifier = Modifier.size(18.dp))
      Text(
        text = "Slide the left grip up or down to reorder plans. Users see the exact same order.",
        style = MaterialTheme.typography.labelSmall,
        color = glass.mutedText,
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      orderedPlans.forEachIndexed { index, plan ->
        key(plan.id) {
          val isDragged = draggingPlanId == plan.id
          val dragScale by animateFloatAsState(
            targetValue = if (isDragged) 1.03f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "plan_drag_scale",
          )
          val accentBorder = if (filterCategory == PlanCategory.VIP) GoldAccent else SkyPrimary
          val cardShape = RoundedCornerShape(18.dp)

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .zIndex(if (isDragged) 10f else 0f)
              .onSizeChanged { itemHeights[plan.id] = it.height }
              .graphicsLayer {
                translationY = if (isDragged) dragOffsetY else 0f
                scaleX = dragScale
                scaleY = dragScale
              }
              .shadow(
                elevation = if (isDragged) 14.dp else 4.dp,
                shape = cardShape,
                ambientColor = if (isDragged) accentBorder.copy(alpha = 0.35f) else glass.border.copy(alpha = 0.15f),
                spotColor = if (isDragged) accentBorder.copy(alpha = 0.45f) else glass.border.copy(alpha = 0.25f),
              )
              .clip(cardShape)
              .background(Brush.verticalGradient(listOf(glass.glassTop, glass.glassBottom)))
              .border(
                width = if (isDragged) 1.8.dp else 1.dp,
                color = if (isDragged) accentBorder else glass.border,
                shape = cardShape,
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Left-side drag handle drawer strip for reordering plans up/down
              Column(
                modifier = Modifier
                  .width(48.dp)
                  .height(78.dp)
                  .background(
                    if (isDragged) accentBorder.copy(alpha = 0.22f)
                    else glass.subtleBg.copy(alpha = 0.9f),
                  )
                  .testTag("admin_plan_drag_${plan.id}")
                  .pointerInput(plan.id) {
                    detectVerticalDragGestures(
                      onDragStart = {
                        draggingPlanId = plan.id
                        dragOffsetY = 0f
                        orderAtDragStart = latestOrdered.map { it.id }
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                      },
                      onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetY += dragAmount
                        val mutable = latestOrdered.toMutableList()
                        var idx = mutable.indexOfFirst { it.id == plan.id }
                        if (idx == -1) return@detectVerticalDragGestures

                        var swapped = false
                        // Slide down past next plan
                        while (idx < mutable.lastIndex) {
                          val nextItem = mutable[idx + 1]
                          val nextH = (itemHeights[nextItem.id]?.toFloat() ?: fallbackHeightPx)
                          val threshold = nextH * 0.52f + gapPx
                          if (dragOffsetY > threshold) {
                            mutable[idx] = nextItem
                            mutable[idx + 1] = plan
                            dragOffsetY -= (nextH + gapPx)
                            idx++
                            swapped = true
                          } else {
                            break
                          }
                        }
                        // Slide up past previous plan
                        while (idx > 0) {
                          val prevItem = mutable[idx - 1]
                          val prevH = (itemHeights[prevItem.id]?.toFloat() ?: fallbackHeightPx)
                          val threshold = -(prevH * 0.52f + gapPx)
                          if (dragOffsetY < threshold) {
                            mutable[idx] = prevItem
                            mutable[idx - 1] = plan
                            dragOffsetY += (prevH + gapPx)
                            idx--
                            swapped = true
                          } else {
                            break
                          }
                        }
                        if (swapped) {
                          orderedPlans = mutable
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                      },
                      onDragEnd = {
                        val finalOrder = latestOrdered.toList()
                        val changedOrder = finalOrder.map { it.id } != latestOrderAtStart
                        draggingPlanId = null
                        dragOffsetY = 0f
                        if (changedOrder) {
                          onReorderPlans(finalOrder)
                        }
                      },
                      onDragCancel = {
                        val finalOrder = latestOrdered.toList()
                        val changedOrder = finalOrder.map { it.id } != latestOrderAtStart
                        draggingPlanId = null
                        dragOffsetY = 0f
                        if (changedOrder) {
                          onReorderPlans(finalOrder)
                        }
                      },
                    )
                  },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Filled.DragIndicator,
                  contentDescription = "Drag to reorder ${plan.name}",
                  tint = if (isDragged) accentBorder else glass.accentText,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = "#${index + 1}",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  color = if (isDragged) accentBorder else glass.mutedText,
                )
              }

              Row(
                modifier = Modifier.weight(1f).padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (glass.isDark) glass.navBottom else glass.chipBg)
                    .border(1.dp, glass.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  AsyncImage(
                    model = ImageRequest.Builder(context).data(plan.imageUrl.ifBlank { plan.coinRes }).crossfade(true).build(),
                    contentDescription = plan.name,
                    contentScale = if (plan.imageUrl.isNotBlank()) ContentScale.Crop else ContentScale.Fit,
                    modifier = if (plan.imageUrl.isNotBlank()) Modifier.matchParentSize() else Modifier.size(46.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(plan.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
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
                    Text("Custom image set", style = MaterialTheme.typography.labelSmall, color = glass.accentText)
                  }
                }
                IconButton(onClick = { editingPlan = plan }) {
                  Icon(Icons.Filled.Edit, contentDescription = "Edit plan", tint = glass.accentText)
                }
                IconButton(onClick = { onDeletePlan(plan.id) }) {
                  Icon(Icons.Filled.Delete, contentDescription = "Delete plan", tint = DangerRed)
                }
              }
            }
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
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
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

  val glass = LocalCoimaxGlass.current
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
      shape = RoundedCornerShape(24.dp),
      color = if (glass.isDark) androidx.compose.ui.graphics.Color(0xFF151C28) else SurfaceWhite,
    ) {
      Column(
        modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          if (initial.id.isBlank()) "Add New Plan" else "Edit ${initial.name}",
          style = MaterialTheme.typography.titleLarge,
          color = glass.titleText,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          listOf(PlanCategory.INVEST, PlanCategory.VIP).forEach { c ->
            val sel = category == c
            Box(
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
                .background(if (sel) NavyMid else glass.chipBg).clickable { category = c }.padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(c.title, style = MaterialTheme.typography.labelLarge, color = if (sel) SurfaceWhite else glass.accentText)
            }
          }
        }
        AdminInput(name, { name = it }, "Plan Name")
        AdminInput(price, { price = it.filter { ch -> ch.isDigit() } }, "Plan Price (₹)", KeyboardType.Number)
        AdminInput(ratePercent, { ratePercent = it }, "Daily / Cycle Rate % (0.1% to unlimited)", KeyboardType.Decimal)
        AdminInput(durationVal, { durationVal = it.filter { ch -> ch.isDigit() } }, "Duration Value (e.g. 15, 30, 60)", KeyboardType.Number)

        Text("Duration Unit (Seconds to Years)", style = MaterialTheme.typography.labelMedium, color = glass.mutedText)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DurationUnit.entries.forEach { u ->
            val sel = durationUnit == u
            Box(
              modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp))
                .background(if (sel) SkyPrimary else glass.chipBg).clickable { durationUnit = u }
                .padding(horizontal = 12.dp, vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(u.label, style = MaterialTheme.typography.labelMedium, color = if (sel) SurfaceWhite else glass.accentText)
            }
          }
        }

        AdminImageUrlAndUploadField(
          label = "Plan Image (Optional)",
          imageUrl = imageUrl,
          onImageUrlChange = { imageUrl = it },
          ratios = ImageRatioSpecs.PLAN_IMAGE,
          categoryPrefix = if (category == PlanCategory.VIP) "vip_plan" else "invest_plan",
          onUploadImage = onUploadImage,
          testTagPrefix = "admin_plan_image",
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Visible to Users", style = MaterialTheme.typography.bodyMedium, color = glass.titleText)
          AnimatedLiquidSwitch(checked = isActive, onCheckedChange = { isActive = it }, activeColor = SuccessGreen)
        }

        if (errorText.isNotBlank()) {
          Text(errorText, style = MaterialTheme.typography.bodySmall, color = DangerRed)
        }

        HorizontalDivider(color = glass.divider)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(14.dp),
            color = glass.chipBg,
            onClick = onDismiss,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("Cancel", style = MaterialTheme.typography.labelLarge, color = glass.accentText)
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
  val glass = LocalCoimaxGlass.current
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = singleLine,
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    shape = RoundedCornerShape(12.dp),
    colors = OutlinedTextFieldDefaults.colors(
      unfocusedContainerColor = glass.inputBg,
      focusedContainerColor = glass.inputBg,
      unfocusedBorderColor = glass.border,
      focusedBorderColor = SkyPrimary,
      focusedTextColor = glass.titleText,
      unfocusedTextColor = glass.titleText,
    ),
    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
  )
}
