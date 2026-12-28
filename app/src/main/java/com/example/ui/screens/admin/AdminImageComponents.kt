package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.remote.ImageUploadHelper
import com.example.data.remote.ImageUploadResult
import com.example.ui.components.AnimatedDotsLoader
import com.example.ui.components.GlassCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SurfaceWhite

object ImageRatioSpecs {
  // First ratio in each list is the CURRENT DEFAULT used by the app.
  val APP_LOGO = listOf("1:1", "4:3", "3:4", "16:9", "9:16")
  val PLAN_IMAGE = listOf("1:1", "4:3", "3:4", "16:9", "9:16")
  val POPUP_BANNER = listOf("16:9", "4:3", "1:1", "3:4", "9:16")
}

/** Reference card placed at the very top of Admin → Notify so admins always remember supported sizes. */
@Composable
fun ImageRatioGuideCard(modifier: Modifier = Modifier) {
  val glass = LocalCoimaxGlass.current
  GlassCard(modifier = modifier.fillMaxWidth(), cornerRadius = 20.dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(Icons.Filled.AspectRatio, contentDescription = null, tint = glass.accentText, modifier = Modifier.size(18.dp))
      Text("Image Upload Size Guide", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
    }
    Spacer(Modifier.height(4.dp))
    Text(
      "The first ratio listed is the current default. All other ratios also auto-fit cleanly without cropping.",
      style = MaterialTheme.typography.bodySmall,
      color = glass.mutedText,
    )
    Spacer(Modifier.height(8.dp))
    RatioSummaryRow("App Logo", ImageRatioSpecs.APP_LOGO)
    Spacer(Modifier.height(4.dp))
    RatioSummaryRow("Invest & VIP Plans", ImageRatioSpecs.PLAN_IMAGE)
    Spacer(Modifier.height(4.dp))
    RatioSummaryRow("Pop-up Banner", ImageRatioSpecs.POPUP_BANNER)
  }
}

@Composable
private fun RatioSummaryRow(label: String, ratios: List<String>) {
  val glass = LocalCoimaxGlass.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      ratios.forEachIndexed { idx, ratio ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (idx == 0) SkyPrimary else glass.chipBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
          Text(
            text = ratio,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (idx == 0) FontWeight.ExtraBold else FontWeight.Medium),
            color = if (idx == 0) SurfaceWhite else glass.accentText,
          )
        }
      }
    }
  }
}

/**
 * Unified Image URL + Zero-Permission Gallery Upload picker with supported ratio badges
 * and universal ContentScale.Fit preview.
 */
@Composable
fun AdminImageUrlAndUploadField(
  label: String,
  imageUrl: String,
  onImageUrlChange: (String) -> Unit,
  ratios: List<String>,
  categoryPrefix: String,
  onUploadImage: (Uri, String, String?, (Result<ImageUploadResult>) -> Unit) -> Unit,
  testTagPrefix: String,
  initialRatio: String? = null,
  onRatioChange: ((String) -> Unit)? = null,
) {
  val glass = LocalCoimaxGlass.current
  val context = LocalContext.current
  val defaultRatio = ratios.firstOrNull() ?: "1:1"
  var selectedRatio by remember(ratios, initialRatio) {
    mutableStateOf(initialRatio?.takeIf { it in ratios } ?: defaultRatio)
  }
  var isUploading by remember { mutableStateOf(false) }
  var uploadStatus by remember { mutableStateOf("") }
  var uploadIsCloud by remember { mutableStateOf(false) }
  var uploadError by remember { mutableStateOf(false) }

  val activeAspect = ImageUploadHelper.parseAspectRatio(selectedRatio) ?: 1f

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      isUploading = true
      uploadStatus = ""
      uploadError = false
      onUploadImage(uri, categoryPrefix, selectedRatio) { result ->
        isUploading = false
        result
          .onSuccess { res ->
            onImageUrlChange(res.uriOrUrl)
            uploadStatus = res.message
            uploadIsCloud = res.uploadedToCloud
            uploadError = false
          }
          .onFailure { err ->
            uploadStatus = err.message ?: "Failed to upload image."
            uploadError = true
          }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(glass.subtleBg.copy(alpha = 0.72f))
      .border(1.dp, glass.border.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
      .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = glass.titleText)
      Text(
        text = if (selectedRatio == defaultRatio) "Selected: $selectedRatio (Default)" else "Selected: $selectedRatio",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.accentText,
      )
    }

    // Interactive selectable ratios strip (default first, all tappable)
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ratios.forEachIndexed { idx, r ->
        val isSelected = selectedRatio == r
        val isDefault = idx == 0
        Box(
          modifier = Modifier
            .testTag("${testTagPrefix}_ratio_${r.replace(':', '_')}")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SkyPrimary else glass.chipBg)
            .border(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) SkyBright else glass.border,
              shape = RoundedCornerShape(10.dp),
            )
            .semantics { selected = isSelected }
            .clickable(role = Role.RadioButton) {
              selectedRatio = r
              onRatioChange?.invoke(r)
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = SurfaceWhite,
                modifier = Modifier.size(12.dp),
              )
            }
            Text(
              text = if (isDefault) "$r ★" else r,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (isSelected) SurfaceWhite else glass.accentText,
            )
          }
        }
      }
    }

    // Live preview sized to the SELECTED aspect ratio + Upload button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val previewBoxModifier =
        if (activeAspect >= 1f) {
          Modifier.width(84.dp).heightIn(min = 46.dp, max = 84.dp).aspectRatio(activeAspect)
        } else {
          Modifier.height(84.dp).widthIn(min = 46.dp, max = 84.dp).aspectRatio(activeAspect)
        }
      Box(
        modifier = previewBoxModifier
          .clip(RoundedCornerShape(12.dp))
          .background(if (glass.isDark) glass.navBottom else SurfaceWhite)
          .border(1.2.dp, SkyBright.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        if (imageUrl.isNotBlank()) {
          AsyncImage(
            model = ImageRequest.Builder(context).data(imageUrl).crossfade(true).build(),
            contentDescription = "$label preview ($selectedRatio)",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(11.dp)),
          )
        } else {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Image, contentDescription = null, tint = glass.mutedText, modifier = Modifier.size(20.dp))
            Text(selectedRatio, style = MaterialTheme.typography.labelSmall, color = glass.mutedText)
          }
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(
          onClick = {
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          enabled = !isUploading,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, glass.accentBright),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("${testTagPrefix}_upload_button"),
        ) {
          if (isUploading) {
            com.example.ui.components.IosLoadingIndicator(color = glass.accentText, size = 18.dp)
            Spacer(Modifier.width(6.dp))
            Text("Uploading...", style = MaterialTheme.typography.labelMedium, color = glass.accentText)
          } else {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = glass.accentText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Upload ($selectedRatio)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.accentText)
          }
        }
        Text(
          "Tap any ratio above to crop & preview in $selectedRatio",
          style = MaterialTheme.typography.labelSmall,
          color = glass.mutedText,
        )
      }
    }

    OutlinedTextField(
      value = imageUrl,
      onValueChange = { onImageUrlChange(it.trim()); uploadStatus = "" },
      label = { Text("Or paste Image URL (https://...)") },
      singleLine = true,
      trailingIcon = if (imageUrl.isNotBlank()) {
        {
          IconButton(onClick = { onImageUrlChange(""); uploadStatus = "" }) {
            Icon(Icons.Filled.Clear, contentDescription = "Clear image", tint = glass.mutedText, modifier = Modifier.size(18.dp))
          }
        }
      } else null,
      shape = RoundedCornerShape(12.dp),
      colors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = glass.inputBg,
        focusedContainerColor = glass.inputBg,
        unfocusedBorderColor = glass.border,
        focusedBorderColor = SkyPrimary,
        focusedTextColor = glass.titleText,
        unfocusedTextColor = glass.titleText,
      ),
      modifier = Modifier.fillMaxWidth().testTag("${testTagPrefix}_url_input"),
    )

    if (uploadStatus.isNotBlank()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(8.dp))
          .background(
            when {
              uploadError -> DangerRed.copy(alpha = 0.14f)
              uploadIsCloud -> if (glass.isDark) SuccessSoftDark else SuccessSoft
              else -> glass.chipBg
            }
          )
          .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        if (uploadIsCloud && !uploadError) {
          Icon(Icons.Filled.CloudDone, contentDescription = null, tint = if (glass.isDark) SuccessBright else SuccessGreen, modifier = Modifier.size(14.dp))
        }
        Text(
          uploadStatus,
          style = MaterialTheme.typography.labelSmall,
          color = when {
            uploadError -> DangerRed
            uploadIsCloud -> if (glass.isDark) SuccessBright else SuccessGreen
            else -> glass.accentText
          },
        )
      }
    }
  }
}
