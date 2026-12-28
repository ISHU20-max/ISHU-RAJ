package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.remote.ImageUploadHelper
import com.example.ui.theme.LocalCoimaxGlass
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.PlanSpec
import com.example.data.model.RichPopupState
import com.example.ui.CoimaxFormat
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerBright
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun RichStatusPopup(
  popup: RichPopupState,
  onDismiss: () -> Unit,
  onDepositNow: () -> Unit = {},
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(popup) { visible = true }
  val scale by animateFloatAsState(
    targetValue = if (visible) 1f else 0.72f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
    label = "popup_scale",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).scale(scale),
      shape = RoundedCornerShape(28.dp),
      color = SurfaceWhite,
      shadowElevation = 24.dp,
    ) {
      when (popup) {
        is RichPopupState.Success -> {
          Column(
            modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(SuccessSoft.copy(alpha = 0.55f), SurfaceWhite))).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier.size(96.dp).clip(CircleShape).background(SuccessSoft),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier.size(72.dp).shadow(10.dp, CircleShape, spotColor = SuccessGreen.copy(alpha = 0.4f))
                  .clip(CircleShape)
                  .background(Brush.linearGradient(listOf(SuccessBright, SuccessGreen))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Check, contentDescription = "Success", tint = SurfaceWhite, modifier = Modifier.size(40.dp))
              }
            }
            if (popup.badgeText.isNotBlank()) {
              Spacer(Modifier.height(14.dp))
              Box(
                modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(SuccessSoft).padding(horizontal = 12.dp, vertical = 4.dp),
              ) {
                Text(popup.badgeText, style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
              }
            }
            Spacer(Modifier.height(12.dp))
            Text(popup.title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary, textAlign = TextAlign.Center)
            if (popup.highlightAmount.isNotBlank()) {
              Spacer(Modifier.height(6.dp))
              Text(popup.highlightAmount, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black), color = SuccessGreen)
            }
            Spacer(Modifier.height(8.dp))
            Text(popup.message, style = MaterialTheme.typography.bodyMedium, color = TextMuted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            GradientButton(text = "Awesome!", isSuccess = true, onClick = onDismiss, testTag = "alert_close_button")
          }
        }

        is RichPopupState.InsufficientBalance -> {
          val shortfall = (popup.neededAmount - popup.availableAmount).coerceAtLeast(0.0)
          Column(
            modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(GoldSoftBg.copy(alpha = 0.72f), SurfaceWhite))).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier.size(88.dp).clip(CircleShape).background(Brush.linearGradient(listOf(GoldSoftBg, GoldSoftBgEnd))),
              contentAlignment = Alignment.Center,
            ) {
              Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(Brush.linearGradient(listOf(GoldAccent, GoldDeep))),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(32.dp))
              }
            }
            Spacer(Modifier.height(14.dp))
            Text("Low Wallet Balance", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
              "You need ${CoimaxFormat.rupee(shortfall)} more to activate ${popup.contextLabel}.",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(GoldSoftBg.copy(alpha = 0.65f)).border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp)).padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text("Required", style = MaterialTheme.typography.labelSmall, color = GoldTextDark)
                Text(CoimaxFormat.rupee(popup.neededAmount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Available", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(CoimaxFormat.rupee(popup.availableAmount), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = DangerRed)
              }
            }
            Spacer(Modifier.height(18.dp))
            GradientButton(
              text = "Deposit ${CoimaxFormat.rupee(shortfall)} Now",
              isSuccess = true,
              onClick = { onDismiss(); onDepositNow() },
              testTag = "insufficient_deposit_button",
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
              onClick = onDismiss,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, BorderSoft),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("alert_close_button"),
            ) {
              Text("Maybe Later", style = MaterialTheme.typography.labelLarge, color = OceanBlue)
            }
          }
        }

        is RichPopupState.Notice -> {
          val tint = if (popup.isError) DangerRed else LocalCoimaxGlass.current.accentPrimary
          val bg = if (popup.isError) DangerSoft else LocalCoimaxGlass.current.chipBg
          Column(
            modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(bg.copy(alpha = 0.45f), SurfaceWhite))).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier.size(72.dp).clip(CircleShape).background(bg),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                if (popup.isError) Icons.Filled.ErrorOutline else Icons.Filled.Info,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(36.dp),
              )
            }
            Spacer(Modifier.height(14.dp))
            Text(popup.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(popup.message, style = MaterialTheme.typography.bodyMedium, color = TextMuted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            GradientButton(
              text = "Got It",
              isDanger = popup.isError,
              onClick = onDismiss,
              testTag = "alert_close_button",
            )
          }
        }
      }
    }
  }
}

@Composable
fun PlanBuyConfirmDialog(
  plan: PlanSpec,
  walletBalance: Double,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(plan.id) { visible = true }
  val scale by animateFloatAsState(
    targetValue = if (visible) 1f else 0.78f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "plan_confirm_scale",
  )

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).scale(scale),
      shape = RoundedCornerShape(28.dp),
      color = SurfaceWhite,
      shadowElevation = 24.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().background(
          Brush.verticalGradient(
            listOf(if (plan.isGold) GoldSoftBg.copy(alpha = 0.75f) else LocalCoimaxGlass.current.chipBg, SurfaceWhite)
          )
        ).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.align(Alignment.CenterStart).clip(RoundedCornerShape(16.dp))
              .background(if (plan.isGold) GoldSoftBgEnd else SurfaceWhite).padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Filled.Stars, contentDescription = null, tint = if (plan.isGold) GoldDeep else LocalCoimaxGlass.current.accentPrimary, modifier = Modifier.size(14.dp))
            Text(plan.category.title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (plan.isGold) GoldTextDark else LocalCoimaxGlass.current.accentText)
          }
          IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
          }
        }
        Spacer(Modifier.height(6.dp))
        PlanArtwork(plan = plan, size = 76.dp)
        Spacer(Modifier.height(10.dp))
        Text(plan.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
        Text(CoimaxFormat.rupee(plan.amount.toDouble()), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black), color = if (plan.isGold) GoldDeep else SkyPrimary)
        Spacer(Modifier.height(14.dp))
        Row(
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceWhite).border(1.dp, BorderSoft, RoundedCornerShape(16.dp)).padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("Rate / ${plan.durationUnit.shortLabel}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(plan.formattedRate(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = SuccessGreen)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("Duration", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(plan.formattedDuration(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Text("Est. Profit", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(CoimaxFormat.rupee(plan.totalEstimatedReturn()), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = GoldDeep)
          }
        }
        Spacer(Modifier.height(10.dp))
        Text(
          "Wallet balance: ${CoimaxFormat.rupee(walletBalance)}  •  Includes +1 bonus scratch card",
          style = MaterialTheme.typography.labelMedium,
          color = TextMuted,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        GradientButton(
          text = "Activate Plan Now",
          isBuyButton = true,
          onClick = onConfirm,
          testTag = "confirm_buy_plan_button",
        )
      }
    }
  }
}

@Composable
fun HomePromoPopupDialog(
  config: AppConfig,
  onDismiss: () -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val context = LocalContext.current
  val popupAspect = ImageUploadHelper.parseAspectRatio(config.popupImageRatio) ?: (16f / 9f)
  val isPortrait = popupAspect < 0.9f
  val isSquare = popupAspect in 0.9f..1.1f
  val totalSecs = config.popupSeconds.coerceIn(2, 120)
  var secondsLeft by remember(config.popupTitle, config.popupMessage) { mutableIntStateOf(totalSecs) }
  LaunchedEffect(config.popupTitle, config.popupMessage, totalSecs) {
    secondsLeft = totalSecs
    while (secondsLeft > 0) {
      delay(1_000L)
      secondsLeft--
    }
    onDismiss()
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    val dialogWidthMod =
      when {
        isPortrait -> Modifier.widthIn(max = 300.dp).fillMaxWidth().padding(horizontal = 16.dp)
        isSquare -> Modifier.widthIn(max = 340.dp).fillMaxWidth().padding(horizontal = 18.dp)
        else -> Modifier.widthIn(max = 420.dp).fillMaxWidth().padding(horizontal = 20.dp)
      }
    Surface(
      modifier = dialogWidthMod,
      shape = RoundedCornerShape(28.dp),
      color = if (glass.isDark) Color(0xFF151C28) else SurfaceWhite,
      border = if (glass.isDark) BorderStroke(1.dp, glass.glassBorderTop) else null,
      shadowElevation = 24.dp,
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Box(
          modifier = Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(glass.headerStart, glass.headerMid, glass.headerEnd))
          ).padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
          Text(
            config.popupTitle.ifBlank { "Announcement" },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = SurfaceWhite,
            modifier = Modifier.align(Alignment.CenterStart).padding(end = 44.dp),
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterEnd).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Close popup", tint = SurfaceWhite)
          }
        }
        LinearProgressIndicator(
          progress = { secondsLeft.toFloat() / totalSecs.toFloat() },
          color = GoldAccent,
          trackColor = glass.chipBg,
          modifier = Modifier.fillMaxWidth().height(4.dp),
        )
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          val rawLink = config.popupLinkUrl.trim()
          val hasValidLink = rawLink.startsWith("https://", ignoreCase = true) || rawLink.startsWith("http://", ignoreCase = true)
          val linkCtaText = config.popupLinkLabel.trim().ifBlank { "Open Link" }
          val openPromoLink: () -> Unit = {
            if (hasValidLink) {
              runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawLink)))
              }
              onDismiss()
            }
          }

          if (config.popupImageUrl.isNotBlank()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = if (isPortrait) 380.dp else 300.dp)
                .aspectRatio(popupAspect, matchHeightConstraintsFirst = isPortrait)
                .clip(RoundedCornerShape(16.dp))
                .background(if (glass.isDark) Color(0xFF0B0F17) else glass.chipBg.copy(alpha = 0.65f))
                .border(1.dp, if (hasValidLink) glass.accentBright.copy(alpha = 0.7f) else glass.border.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .then(if (hasValidLink) Modifier.testTag("promo_popup_image_link").clickable(onClick = openPromoLink) else Modifier),
              contentAlignment = Alignment.Center,
            ) {
              AsyncImage(
                model = ImageRequest.Builder(context).data(config.popupImageUrl).crossfade(true).build(),
                contentDescription = config.popupTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              if (hasValidLink) {
                Row(
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .border(0.8.dp, SurfaceWhite.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text("Tap to open", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = SurfaceWhite)
                  Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open link", tint = SurfaceWhite, modifier = Modifier.size(12.dp))
                }
              }
            }
            Spacer(Modifier.height(14.dp))
          }
          if (config.popupMessage.isNotBlank()) {
            Text(
              config.popupMessage,
              style = MaterialTheme.typography.bodyLarge,
              color = if (glass.isDark) SurfaceWhite else TextPrimary,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
          }
          if (hasValidLink) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("promo_popup_link_button")
                .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = glass.accentPrimary.copy(alpha = 0.35f))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(glass.accentBright, glass.accentPrimary)))
                .border(1.dp, SurfaceWhite.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .clickable(onClick = openPromoLink)
                .padding(horizontal = 16.dp, vertical = 13.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = linkCtaText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp),
                color = SurfaceWhite,
              )
              Spacer(Modifier.width(7.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = linkCtaText,
                tint = SurfaceWhite,
                modifier = Modifier.size(17.dp),
              )
            }
            Spacer(Modifier.height(12.dp))
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              "Auto-closes in ${secondsLeft}s",
              style = MaterialTheme.typography.labelMedium,
              color = if (glass.isDark) glass.mutedText else TextMuted,
            )
            Spacer(Modifier.width(12.dp))
            Box(modifier = Modifier.width(116.dp)) {
              GradientButton(text = "Close", onClick = onDismiss, testTag = "promo_popup_close")
            }
          }
        }
      }
    }
  }
}

@Composable
fun PlanArtwork(
  plan: PlanSpec,
  size: androidx.compose.ui.unit.Dp,
  modifier: Modifier = Modifier,
) {
  val glass = LocalCoimaxGlass.current
  val context = LocalContext.current
  if (plan.imageUrl.isNotBlank()) {
    Box(
      modifier = modifier
        .size(size)
        .clip(RoundedCornerShape(18.dp))
        .background(if (glass.isDark) glass.chipBg else glass.subtleBg)
        .border(1.dp, glass.border.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
      contentAlignment = Alignment.Center,
    ) {
      AsyncImage(
        model = ImageRequest.Builder(context).data(plan.imageUrl).crossfade(true).build(),
        contentDescription = plan.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
  } else {
    AsyncImage(
      model = plan.coinRes,
      contentDescription = plan.name,
      contentScale = ContentScale.Fit,
      modifier = modifier.size(size).clip(CircleShape),
    )
  }
}
