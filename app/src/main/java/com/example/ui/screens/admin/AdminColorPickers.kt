package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.CoimaxPalette
import com.example.ui.theme.CoimaxPalettes
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SurfaceWhite

@Composable
internal fun AdminColorThemeSection(
  selectedThemeKey: String,
  onSelectTheme: (String) -> Unit,
  selectedBuyButtonKey: String,
  onSelectBuyButton: (String) -> Unit,
  selectedPriceBadgeKey: String,
  onSelectPriceBadge: (String) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val currentTheme = CoimaxPalettes.byKey(selectedThemeKey)
  val currentBuy = CoimaxPalettes.buyButtonByKey(selectedBuyButtonKey)
  val currentBadge = CoimaxPalettes.buyButtonByKey(selectedPriceBadgeKey)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 1. Global App Theme Color Picker (10 Core + 16 Extra Designer Palettes)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.Palette, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("App Theme Color", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Selected: ${currentTheme.name} · Tap any palette and save below to recolor the entire app for all users.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(8.dp))

      // Live 6-shade strip preview of the selected palette
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(22.dp)
          .clip(RoundedCornerShape(8.dp))
          .border(1.dp, glass.border, RoundedCornerShape(8.dp)),
      ) {
        listOf(currentTheme.s1, currentTheme.s2, currentTheme.s3, currentTheme.s4, currentTheme.s5, currentTheme.s6).forEach { shade ->
          Box(modifier = Modifier.weight(1f).height(22.dp).background(shade))
        }
      }

      Spacer(Modifier.height(10.dp))
      Text("Core Colors (10)", style = MaterialTheme.typography.labelLarge, color = glass.titleText)
      Spacer(Modifier.height(6.dp))
      PaletteGrid(
        palettes = CoimaxPalettes.coreColors,
        selectedKey = currentTheme.key,
        onSelect = onSelectTheme,
        testTagPrefix = "admin_theme",
      )

      HorizontalDivider(color = glass.divider, modifier = Modifier.padding(vertical = 10.dp))
      Text("Designer Palettes (16)", style = MaterialTheme.typography.labelLarge, color = glass.titleText)
      Spacer(Modifier.height(6.dp))
      PaletteGrid(
        palettes = CoimaxPalettes.extraPalettes,
        selectedKey = currentTheme.key,
        onSelect = onSelectTheme,
        testTagPrefix = "admin_theme",
      )
    }

    // 2. Buy Button Color Picker (10 Core Colors + live preview button)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Buy Button Color", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Selected: ${currentBuy.name} · Styles Buy Now, Activate Plan, and Trade Buy buttons.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))

      // Live Buy Button preview
      val previewStart = when (currentBuy.key) {
        "white" -> Color(0xFFFFFFFF)
        "black" -> Color(0xFF1F2937)
        else -> currentBuy.s4
      }
      val previewEnd = when (currentBuy.key) {
        "white" -> Color(0xFFE2E8F0)
        "black" -> Color(0xFF05070B)
        else -> currentBuy.s3
      }
      val previewText = if (currentBuy.lightButtonText) SurfaceWhite else Color(0xFF0B192C)
      val previewBorder = when (currentBuy.key) {
        "white" -> Color(0xFFCBD5E1)
        "black" -> Color(0x669CA3AF)
        else -> SurfaceWhite.copy(alpha = 0.55f)
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = previewStart.copy(alpha = 0.35f))
          .clip(RoundedCornerShape(16.dp))
          .background(Brush.linearGradient(listOf(previewStart, previewEnd)))
          .border(1.2.dp, previewBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Buy Now · ₹1,000 (${currentBuy.name})",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold),
          color = previewText,
        )
      }

      Spacer(Modifier.height(10.dp))
      PaletteGrid(
        palettes = CoimaxPalettes.coreColors,
        selectedKey = currentBuy.key,
        onSelect = onSelectBuyButton,
        testTagPrefix = "admin_buy_btn",
      )
    }

    // 3. Plan Photo Price Badge Color Picker (10 Core Colors + live preview)
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = glass.accentBright, modifier = Modifier.size(20.dp))
        Text("Plan Photo Price Color", style = MaterialTheme.typography.titleMedium, color = glass.titleText)
      }
      Text(
        "Selected: ${currentBadge.name} · Styles the ₹ price badge shown on top of every plan image.",
        style = MaterialTheme.typography.bodySmall,
        color = glass.mutedText,
      )
      Spacer(Modifier.height(10.dp))

      val bStart = when (currentBadge.key) {
        "white" -> Color(0xFFFFFFFF)
        "black" -> Color(0xFF1F2937)
        else -> currentBadge.s4
      }
      val bEnd = when (currentBadge.key) {
        "white" -> Color(0xFFE2E8F0)
        "black" -> Color(0xFF05070B)
        else -> currentBadge.s3
      }
      val bText = if (currentBadge.lightButtonText) SurfaceWhite else Color(0xFF0B192C)
      val bBorder = when (currentBadge.key) {
        "white" -> Color(0xFFCBD5E1)
        "black" -> Color(0x669CA3AF)
        else -> SurfaceWhite.copy(alpha = 0.55f)
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Brush.linearGradient(listOf(glass.headerStart, glass.headerMid, glass.headerEnd)))
          .padding(12.dp),
        contentAlignment = Alignment.BottomStart,
      ) {
        Box(
          modifier = Modifier
            .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = bStart.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(listOf(bStart, bEnd)))
            .border(1.1.dp, bBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
          Text(
            text = "₹2,000 (${currentBadge.name})",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = bText,
          )
        }
      }

      Spacer(Modifier.height(10.dp))
      PaletteGrid(
        palettes = CoimaxPalettes.coreColors,
        selectedKey = currentBadge.key,
        onSelect = onSelectPriceBadge,
        testTagPrefix = "admin_price_badge",
      )
    }
  }
}

@Composable
private fun PaletteGrid(
  palettes: List<CoimaxPalette>,
  selectedKey: String,
  onSelect: (String) -> Unit,
  testTagPrefix: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    palettes.chunked(2).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rowItems.forEach { palette ->
          PaletteChip(
            palette = palette,
            selected = palette.key.equals(selectedKey, ignoreCase = true),
            onClick = { onSelect(palette.key) },
            modifier = Modifier.weight(1f).testTag("${testTagPrefix}_${palette.key}"),
          )
        }
        if (rowItems.size == 1) {
          Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun PaletteChip(
  palette: CoimaxPalette,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val chipShape = RoundedCornerShape(14.dp)
  val borderColor = if (selected) glass.accentBright else glass.border

  Row(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clip(chipShape)
      .background(if (selected) glass.chipBg else glass.subtleBg)
      .border(if (selected) 2.dp else 1.dp, borderColor, chipShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Mini 3-stripe gradient swatch circle showing the palette
    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(Brush.linearGradient(listOf(palette.s2, palette.s4, palette.s5)))
        .border(
          width = 1.dp,
          color = if (palette.key == "white") Color(0xFF94A3B8) else SurfaceWhite.copy(alpha = 0.55f),
          shape = CircleShape,
        ),
      contentAlignment = Alignment.Center,
    ) {
      if (selected) {
        Icon(
          imageVector = Icons.Filled.Check,
          contentDescription = "Selected",
          tint = if (palette.lightButtonText) SurfaceWhite else Color(0xFF0F172A),
          modifier = Modifier.size(16.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = palette.name,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
          fontSize = 12.sp,
        ),
        color = glass.titleText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        modifier = Modifier
          .padding(top = 3.dp)
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
      ) {
        Box(Modifier.weight(1f).height(5.dp).background(palette.s1))
        Box(Modifier.weight(1f).height(5.dp).background(palette.s3))
        Box(Modifier.weight(1f).height(5.dp).background(palette.s4))
        Box(Modifier.weight(1f).height(5.dp).background(palette.s5))
      }
    }
  }
}
