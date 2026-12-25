package com.example.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.model.AppConfig
import com.example.ui.CoimaxFormat
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.InputBg
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.delay

fun copyToClipboard(context: Context, label: String, text: String) {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

data class UpiAppOption(
  val packageName: String,
  val label: String,
)

object UpiPaymentHelper {
  fun buildPayUri(
    upiId: String,
    amount: Double,
    payeeName: String = "Coimax",
    note: String = "Coimax Deposit",
    txnRef: String = "CMX${System.currentTimeMillis()}",
  ): Uri {
    val cleanAmount = String.format(java.util.Locale.US, "%.2f", amount)
    return Uri.parse("upi://pay")
      .buildUpon()
      .appendQueryParameter("pa", upiId.trim())
      .appendQueryParameter("pn", payeeName.trim())
      .appendQueryParameter("tr", txnRef)
      .appendQueryParameter("tn", note)
      .appendQueryParameter("am", cleanAmount)
      .appendQueryParameter("cu", "INR")
      .build()
  }

  fun createPayIntent(uri: Uri, targetPackage: String? = null): Intent =
    Intent(Intent.ACTION_VIEW, uri).apply {
      if (!targetPackage.isNullOrBlank()) {
        setPackage(targetPackage)
      }
    }

  @Suppress("DEPRECATION")
  fun queryInstalledUpiApps(context: Context, uri: Uri): List<UpiAppOption> {
    return runCatching {
      val pm = context.packageManager
      val intent = createPayIntent(uri)
      val matches =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
          pm.queryIntentActivities(intent, 0)
        }
      matches
        .mapNotNull { info ->
          val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
          val label = info.loadLabel(pm).toString().ifBlank { pkg }
          UpiAppOption(packageName = pkg, label = label)
        }
        .distinctBy { it.packageName }
    }.getOrDefault(emptyList())
  }

  fun launchUpiPayment(
    context: Context,
    uri: Uri,
    targetPackage: String? = null,
  ): Boolean {
    if (targetPackage.isNullOrBlank() && queryInstalledUpiApps(context, uri).isEmpty()) {
      return false
    }
    val baseIntent = createPayIntent(uri, targetPackage)
    val launchIntent =
      if (targetPackage.isNullOrBlank()) {
        Intent.createChooser(baseIntent, "Pay with UPI App")
      } else {
        baseIntent
      }.apply {
        if (context !is android.app.Activity) {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      }
    return runCatching {
      context.startActivity(launchIntent)
      true
    }.getOrDefault(false)
  }
}

@Composable
fun CoimaxAlertDialog(
  title: String,
  message: String,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(24.dp), color = SurfaceWhite) {
      Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.CenterStart),
          )
          IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), modifier = Modifier.size(20.dp))
          }
        }
        Spacer(Modifier.height(10.dp))
        Box(
          modifier = Modifier.size(60.dp).clip(CircleShape).background(IceBlue),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Filled.Info, contentDescription = null, tint = SkyPrimary, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
        GradientButton(text = "Close", onClick = onDismiss, testTag = "alert_close_button")
      }
    }
  }
}

@Composable
fun DepositDialog(
  config: AppConfig,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (Double, String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val presets = listOf(300, 500, 1000, 5000, 10000, 50000)
  var amountText by remember { mutableStateOf("") }
  var utrText by remember { mutableStateOf("") }
  var copied by remember { mutableStateOf(false) }
  var qrSaved by remember { mutableStateOf(false) }
  var isSavingQr by remember { mutableStateOf(false) }
  var showTimer by remember { mutableStateOf(false) }
  var secondsLeft by remember { mutableIntStateOf(300) }
  var localError by remember { mutableStateOf("") }
  val sampleUpiUri = remember(config.upiId) { UpiPaymentHelper.buildPayUri(config.upiId, 1.0) }
  val installedUpiApps = remember(context, sampleUpiUri) { UpiPaymentHelper.queryInstalledUpiApps(context, sampleUpiUri) }

  val triggerUpiLaunch: (String?) -> Unit = { targetPkg ->
    val amt = amountText.toDoubleOrNull() ?: 0.0
    if (amt < config.minDep || amt > config.maxDep) {
      localError = "Enter amount between ₹${config.minDep.toInt()} and ₹${config.maxDep.toInt()}."
    } else {
      val uri = UpiPaymentHelper.buildPayUri(upiId = config.upiId, amount = amt)
      val launched = UpiPaymentHelper.launchUpiPayment(context, uri, targetPkg)
      if (launched) {
        localError = ""
        showTimer = true
      } else {
        localError = "No UPI app found on this device. Scan or save the QR, or copy the UPI ID to pay."
      }
    }
  }

  val performSaveQr: () -> Unit = {
    if (!isSavingQr) {
      isSavingQr = true
      scope.launch {
        val ok = saveQrDrawableToGallery(context, R.drawable.img_qr_upi)
        isSavingQr = false
        if (ok) {
          qrSaved = true
          Toast.makeText(context, "QR saved to Gallery (Pictures/Coimax)", Toast.LENGTH_SHORT).show()
        } else {
          localError = "Could not save QR image. Please try again."
        }
      }
    }
  }

  val legacyWritePermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) performSaveQr()
      else localError = "Storage permission is needed to save QR on older Android versions."
    }

  LaunchedEffect(copied) {
    if (copied) {
      delay(2000L)
      copied = false
    }
  }
  LaunchedEffect(qrSaved) {
    if (qrSaved) {
      delay(2500L)
      qrSaved = false
    }
  }
  LaunchedEffect(showTimer) {
    if (showTimer) {
      secondsLeft = 300
      while (secondsLeft > 0) {
        delay(1000L)
        secondsLeft--
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
      shape = RoundedCornerShape(26.dp),
      color = SurfaceWhite,
    ) {
      Column(
        modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(if (showTimer) "Complete Payment" else "Deposit Funds", style = MaterialTheme.typography.titleLarge)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
          }
        }

        if (showTimer) {
          Spacer(Modifier.height(6.dp))
          CircularProgressIndicator(color = SkyPrimary, strokeWidth = 3.5.dp, modifier = Modifier.size(40.dp))
          Spacer(Modifier.height(8.dp))
          val mm = (secondsLeft / 60).toString().padStart(2, '0')
          val ss = (secondsLeft % 60).toString().padStart(2, '0')
          Text("$mm:$ss", style = MaterialTheme.typography.headlineMedium, color = SkyPrimary)
          Text(
            "Amount: ₹${amountText.ifBlank { "0" }} · Pay via UPI then enter UTR below",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = { showTimer = false; localError = "" },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, BorderSoft),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Text("Change Amount", style = MaterialTheme.typography.labelMedium, color = OceanBlue)
            }
            OutlinedButton(
              onClick = { triggerUpiLaunch(null) },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, SkyPrimary),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = SkyPrimary, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Open UPI", style = MaterialTheme.typography.labelMedium, color = SkyPrimary)
            }
          }
          Spacer(Modifier.height(10.dp))
        } else {
          Text("Scan QR or copy UPI ID to add balance", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
          Spacer(Modifier.height(10.dp))
        }

        Image(
          painter = painterResource(R.drawable.img_qr_upi),
          contentDescription = stringResource(R.string.cd_upi_qr),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(if (showTimer) 140.dp else 186.dp)
              .clip(RoundedCornerShape(16.dp)),
        )

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
          onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              performSaveQr()
            } else {
              val hasPerm =
                ContextCompat.checkSelfPermission(
                  context,
                  Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) == PackageManager.PERMISSION_GRANTED
              if (hasPerm) performSaveQr()
              else legacyWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
          },
          enabled = !isSavingQr,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, if (qrSaved) SuccessGreen else BorderSoft),
          modifier = Modifier.testTag("save_qr_button").minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (qrSaved) Icons.Filled.Check else Icons.Filled.Download,
            contentDescription = if (qrSaved) "QR Saved" else "Save QR",
            tint = if (qrSaved) SuccessGreen else OceanBlue,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = when {
              isSavingQr -> "Saving..."
              qrSaved -> "Saved to Gallery"
              else -> "Save QR"
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (qrSaved) SuccessGreen else OceanBlue,
          )
        }

        Spacer(Modifier.height(10.dp))
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(listOf(GoldSoftBg, GoldSoftBgEnd)))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = config.upiId,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = GoldTextDark,
            modifier = Modifier.weight(1f),
          )
          Box(
            modifier =
              Modifier.testTag("copy_upi_button")
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (copied) SuccessGreen else GoldTextDark)
                .clickable {
                  copyToClipboard(context, "UPI ID", config.upiId)
                  copied = true
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(14.dp))
              Text(if (copied) "Copied" else "Copy", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
            }
          }
        }

        if (!showTimer) {
          Spacer(Modifier.height(12.dp))
          Text("Select Amount", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.fillMaxWidth())
          Spacer(Modifier.height(6.dp))
          presets.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { preset ->
                val selected = amountText == preset.toString()
                Surface(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .padding(vertical = 3.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) NavyMid else IceBlue,
                  border = if (selected) BorderStroke(1.5.dp, SkyPrimary) else null,
                  onClick = {
                    amountText = preset.toString()
                    localError = ""
                  },
                ) {
                  Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                      "₹${if (preset >= 1000) "${preset / 1000}k" else preset}",
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                      color = if (selected) SurfaceWhite else OceanBlue,
                    )
                  }
                }
              }
            }
          }

          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = amountText,
            onValueChange = {
              amountText = it.filter { ch -> ch.isDigit() }
              localError = ""
            },
            label = { Text("Custom amount (₹${config.minDep.toInt()}–₹${config.maxDep.toInt()})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
            modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input"),
          )

          Spacer(Modifier.height(10.dp))
          if (installedUpiApps.isNotEmpty()) {
            Text("Quick Pay via Installed UPI App", style = MaterialTheme.typography.labelMedium, color = TextMuted, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            installedUpiApps.take(4).chunked(2).forEach { pair ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { app ->
                  OutlinedButton(
                    onClick = { triggerUpiLaunch(app.packageName) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().padding(vertical = 2.dp),
                  ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(app.label, maxLines = 1, style = MaterialTheme.typography.labelMedium, color = OceanBlue)
                  }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
              }
            }
            Spacer(Modifier.height(8.dp))
          }
          GradientButton(
            text = "Open UPI App to Pay",
            isSuccess = true,
            onClick = { triggerUpiLaunch(null) },
            testTag = "open_upi_app_button",
          )
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = utrText,
          onValueChange = {
            utrText = it.filter { ch -> ch.isLetterOrDigit() }.take(24)
            localError = ""
          },
          label = { Text("UPI Transaction ID / UTR") },
          placeholder = { Text("Enter 12-digit UTR") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
          modifier = Modifier.fillMaxWidth().testTag("deposit_utr_input"),
        )

        if (localError.isNotBlank()) {
          Spacer(Modifier.height(6.dp))
          Text(localError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(14.dp))
        GradientButton(
          text = if (isBusy) "Submitting..." else "Submit Deposit",
          enabled = !isBusy,
          onClick = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            if (amt < config.minDep || amt > config.maxDep) {
              localError = "Enter amount between ₹${config.minDep.toInt()} and ₹${config.maxDep.toInt()}."
              return@GradientButton
            }
            if (utrText.length < 8) {
              localError = "Enter valid UTR / Transaction ID (min 8 characters)."
              return@GradientButton
            }
            onSubmit(amt, utrText)
          },
          testTag = "submit_deposit_button",
        )
      }
    }
  }
}

private suspend fun saveQrDrawableToGallery(context: Context, drawableRes: Int): Boolean =
  withContext(Dispatchers.IO) {
    runCatching {
      val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes) ?: return@runCatching false
      val filename = "Coimax_UPI_QR_${System.currentTimeMillis()}.jpg"
      val resolver = context.contentResolver
      val values =
        ContentValues().apply {
          put(MediaStore.Images.Media.DISPLAY_NAME, filename)
          put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Coimax")
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
        }
      val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
      try {
        resolver.openOutputStream(uri)?.use { out ->
          if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
            error("Failed to compress QR bitmap")
          }
        } ?: error("Failed to open output stream")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
        }
        true
      } catch (e: Exception) {
        resolver.delete(uri, null, null)
        throw e
      }
    }.getOrDefault(false)
  }

@Composable
fun WithdrawDialog(
  config: AppConfig,
  availableBalance: Double,
  savedUpi: String,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (Double, String) -> Unit,
) {
  val presets = listOf(300, 500, 1000, 5000, 10000, 50000)
  var amountText by remember { mutableStateOf("") }
  var upiText by remember(savedUpi) { mutableStateOf(savedUpi) }
  var localError by remember { mutableStateOf("") }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
      shape = RoundedCornerShape(26.dp),
      color = SurfaceWhite,
    ) {
      Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Withdraw Funds", style = MaterialTheme.typography.titleLarge)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
          }
        }
        Text(
          "Available balance: ${CoimaxFormat.rupee(availableBalance)}",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted,
        )
        Spacer(Modifier.height(10.dp))
        presets.chunked(3).forEach { row ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { preset ->
              val selected = amountText == preset.toString()
              Surface(
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().padding(vertical = 3.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) NavyMid else IceBlue,
                onClick = {
                  amountText = preset.toString()
                  localError = ""
                },
              ) {
                Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                  Text(
                    "₹${if (preset >= 1000) "${preset / 1000}k" else preset}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = if (selected) SurfaceWhite else OceanBlue,
                  )
                }
              }
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = {
            amountText = it.filter { ch -> ch.isDigit() }
            localError = ""
          },
          label = { Text("Amount (₹${config.minWit.toInt()}–₹${config.maxWit.toInt()})") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = upiText,
          onValueChange = {
            upiText = it.trim()
            localError = ""
          },
          label = { Text("Your UPI ID") },
          placeholder = { Text("example@upi / @paytm / @ybl") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = InputBg, focusedContainerColor = InputBg, unfocusedBorderColor = BorderSoft, focusedBorderColor = SkyPrimary),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_upi_input"),
        )
        if (localError.isNotBlank()) {
          Spacer(Modifier.height(6.dp))
          Text(localError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(14.dp))
        GradientButton(
          text = if (isBusy) "Submitting..." else "Submit Withdrawal",
          enabled = !isBusy,
          onClick = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            if (amt < config.minWit || amt > config.maxWit) {
              localError = "Amount must be between ₹${config.minWit.toInt()} and ₹${config.maxWit.toInt()}."
              return@GradientButton
            }
            if (amt > availableBalance) {
              localError = "Insufficient balance (${CoimaxFormat.rupee(availableBalance)})."
              return@GradientButton
            }
            if (!upiText.contains("@") || upiText.length < 5) {
              localError = "Enter a valid UPI ID (e.g. name@upi)."
              return@GradientButton
            }
            onSubmit(amt, upiText)
          },
          testTag = "submit_withdraw_button",
        )
      }
    }
  }
}

@Composable
fun EditNameDialog(
  currentName: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  Dialog(onDismissRequest = onDismiss) {
    Surface(shape = RoundedCornerShape(24.dp), color = SurfaceWhite) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Edit Display Name", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { if (it.length <= 24) name = it },
          label = { Text("Full Name") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("edit_name_input"),
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(14.dp),
            color = IceBlue,
            onClick = onDismiss,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("Cancel", style = MaterialTheme.typography.labelLarge, color = OceanBlue)
            }
          }
          Box(modifier = Modifier.weight(1f)) {
            GradientButton(text = "Save", onClick = { onSave(name); onDismiss() }, testTag = "save_name_button")
          }
        }
      }
    }
  }
}
