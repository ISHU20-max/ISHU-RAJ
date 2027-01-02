package com.example.ui.components

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.data.model.AppConfig
import com.example.ui.CoimaxFormat
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.GoldSoftBgEnd
import com.example.ui.theme.GoldTextDark
import com.example.ui.theme.IceBlue
import com.example.ui.theme.InputBg
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyMid
import com.example.ui.theme.OceanBlue
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessBright
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SuccessSoftDark
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import androidx.compose.ui.graphics.Color
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val cleanAmount = if (amount > 0.0) String.format(Locale.US, "%.2f", amount) else ""
    return Uri.parse("upi://pay").buildUpon().apply {
      appendQueryParameter("pa", upiId.trim())
      appendQueryParameter("pn", payeeName.trim().ifBlank { "Coimax" })
      appendQueryParameter("tr", txnRef)
      appendQueryParameter("tn", note)
      if (cleanAmount.isNotBlank()) appendQueryParameter("am", cleanAmount)
      appendQueryParameter("cu", "INR")
    }.build()
  }

  fun createPayIntent(uri: Uri, targetPackage: String? = null): Intent =
    Intent(Intent.ACTION_VIEW, uri).apply {
      if (!targetPackage.isNullOrBlank()) setPackage(targetPackage)
    }

  @Suppress("DEPRECATION")
  fun queryInstalledUpiApps(context: Context, uri: Uri): List<UpiAppOption> =
    runCatching {
      val pm = context.packageManager
      val intent = createPayIntent(uri)
      val matches =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
          pm.queryIntentActivities(intent, 0)
        }
      matches.mapNotNull { info ->
        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
        val label = info.loadLabel(pm).toString().ifBlank { pkg }
        UpiAppOption(packageName = pkg, label = label)
      }.distinctBy { it.packageName }
    }.getOrDefault(emptyList())

  fun launchUpiPayment(
    context: Context,
    uri: Uri,
    targetPackage: String? = null,
  ): Boolean {
    if (targetPackage.isNullOrBlank() && queryInstalledUpiApps(context, uri).isEmpty()) return false
    val baseIntent = createPayIntent(uri, targetPackage)
    val launchIntent =
      (if (targetPackage.isNullOrBlank()) Intent.createChooser(baseIntent, "Pay with UPI App") else baseIntent)
        .apply {
          if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    return runCatching {
      context.startActivity(launchIntent)
      true
    }.getOrDefault(false)
  }
}

@Composable
fun DepositDialog(
  config: AppConfig,
  userUid: String,
  isBusy: Boolean,
  isLiveBackend: Boolean = false,
  onCreateGatewayPayin: ((Double, String, (Result<Pair<String, String>>) -> Unit) -> Unit)? = null,
  onDismiss: () -> Unit,
  onSubmit: (Double, String) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val dialogBg = if (glass.isDark) Color(0xFF151C28) else SurfaceWhite
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val presets = listOf(300, 1000, 5000, 20000, 50000, 100000)
  var amountText by remember { mutableStateOf("1000") }
  var phoneText by remember { mutableStateOf("") }
  var utrText by remember { mutableStateOf("") }
  var gatewayOrderRef by remember { mutableStateOf("") }
  val paymentNote = remember(userUid) { DynamicQrHelper.generatePaymentNote(userUid) }
  var copiedUpi by remember { mutableStateOf(false) }
  var copiedNote by remember { mutableStateOf(false) }
  var qrSaved by remember { mutableStateOf(false) }
  var isSavingQr by remember { mutableStateOf(false) }
  var showTimer by remember { mutableStateOf(false) }
  var secondsLeft by remember { mutableIntStateOf(300) }
  var localError by remember { mutableStateOf("") }

  val parsedAmount = amountText.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0
  val liveUpiUri = remember(config.upiId, config.appName, parsedAmount, paymentNote) {
    UpiPaymentHelper.buildPayUri(
      upiId = config.upiId,
      amount = parsedAmount,
      payeeName = config.appName,
      note = paymentNote,
      txnRef = paymentNote,
    )
  }
  val dynamicQrBitmap = remember(liveUpiUri) {
    DynamicQrHelper.generateQrBitmap(liveUpiUri.toString(), sizePx = 520)
  }
  val installedUpiApps = remember(context, config.upiId) {
    UpiPaymentHelper.queryInstalledUpiApps(context, UpiPaymentHelper.buildPayUri(config.upiId, 1.0))
  }

  val triggerUpiLaunch: (String?) -> Unit = { targetPkg ->
    if (parsedAmount < config.minDep || parsedAmount > config.maxDep) {
      localError = "Enter amount between ₹${config.minDep.toInt()} and ₹${config.maxDep.toInt()}."
    } else {
      val launched = UpiPaymentHelper.launchUpiPayment(context, liveUpiUri, targetPkg)
      if (launched) {
        localError = ""
        showTimer = true
      } else {
        localError = "No UPI app found. Scan or save the dynamic QR below, or copy UPI ID to pay."
      }
    }
  }

  val performSaveQr: () -> Unit = {
    val bmp = dynamicQrBitmap
    if (!isSavingQr && bmp != null) {
      isSavingQr = true
      scope.launch {
        val ok = DynamicQrHelper.saveBitmapToGallery(context, bmp, "Coimax_QR_${parsedAmount.toInt()}")
        isSavingQr = false
        if (ok) {
          qrSaved = true
          Toast.makeText(context, "Dynamic QR saved to Gallery!", Toast.LENGTH_SHORT).show()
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

  LaunchedEffect(copiedUpi) { if (copiedUpi) { delay(1800L); copiedUpi = false } }
  LaunchedEffect(copiedNote) { if (copiedNote) { delay(1800L); copiedNote = false } }
  LaunchedEffect(qrSaved) { if (qrSaved) { delay(2200L); qrSaved = false } }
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
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
      shape = RoundedCornerShape(26.dp),
      color = dialogBg,
      border = if (glass.isDark) BorderStroke(1.dp, glass.glassBorderTop) else null,
    ) {
      Column(
        modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(if (showTimer) "Complete Payment" else "Deposit Funds", style = MaterialTheme.typography.titleLarge, color = glass.titleText)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = glass.titleText)
          }
        }

        if (showTimer) {
          Spacer(Modifier.height(4.dp))
          com.example.ui.components.IosLoadingIndicator(color = SuccessGreen, size = 34.dp)
          Spacer(Modifier.height(6.dp))
          val mm = (secondsLeft / 60).toString().padStart(2, '0')
          val ss = (secondsLeft % 60).toString().padStart(2, '0')
          Text("$mm:$ss", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen)
          Text(
            "Paying ${CoimaxFormat.rupee(parsedAmount)} · Note: $paymentNote",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(8.dp))
          OutlinedButton(
            onClick = { showTimer = false; localError = "" },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Text("Change Amount", style = MaterialTheme.typography.labelMedium, color = glass.accentText)
          }
          Spacer(Modifier.height(8.dp))
        } else {
          Text(
            if (parsedAmount > 0) "Dynamic QR locked for ${CoimaxFormat.rupee(parsedAmount)}"
            else "Enter amount to generate your dynamic QR",
            style = MaterialTheme.typography.bodyMedium,
            color = if (parsedAmount > 0) SuccessGreen else TextMuted,
            fontWeight = if (parsedAmount > 0) FontWeight.Bold else FontWeight.Normal,
          )
          Spacer(Modifier.height(8.dp))
        }

        // Dynamic QR Code Card
        Box(
          modifier = Modifier
            .size(if (showTimer) 150.dp else 192.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceWhite)
            .border(2.dp, if (parsedAmount > 0) SuccessGreen.copy(alpha = 0.55f) else BorderSoft, RoundedCornerShape(18.dp))
            .padding(8.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (dynamicQrBitmap != null) {
            Image(
              bitmap = dynamicQrBitmap.asImageBitmap(),
              contentDescription = stringResource(R.string.cd_upi_qr),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            com.example.ui.components.IosLoadingIndicator(color = glass.accentPrimary, size = 28.dp)
          }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
          onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
              performSaveQr()
            } else {
              val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
              if (hasPerm) performSaveQr()
              else legacyWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
          },
          enabled = !isSavingQr && dynamicQrBitmap != null,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, if (qrSaved) SuccessGreen else glass.border),
          modifier = Modifier.testTag("save_qr_button").minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (qrSaved) Icons.Filled.Check else Icons.Filled.Download,
            contentDescription = if (qrSaved) "QR Saved" else "Save QR",
            tint = if (qrSaved) SuccessGreen else glass.accentText,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            if (qrSaved) "Saved!" else "Save QR",
            style = MaterialTheme.typography.labelLarge,
            color = if (qrSaved) SuccessGreen else glass.accentText,
          )
        }

        Spacer(Modifier.height(10.dp))
        // Unique Auto UPI Payment Note (read-only view + copy)
        Row(
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(if (glass.isDark) SuccessSoftDark else SuccessSoft.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("UPI Payment Note", style = MaterialTheme.typography.labelSmall, color = if (glass.isDark) SuccessBright else SuccessGreen)
            Text(paymentNote, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = glass.titleText)
          }
          Box(
            modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp))
              .background(if (copiedNote) SuccessGreen else NavyMid)
              .clickable { copyToClipboard(context, "Payment Note", paymentNote); copiedNote = true }
              .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(if (copiedNote) "Copied" else "Copy", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite)
          }
        }

        if (config.showUpiIdCopy) {
          Spacer(Modifier.height(8.dp))
          // UPI ID Copy Bar
          Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(listOf(GoldSoftBg, GoldSoftBgEnd)))
              .padding(horizontal = 12.dp, vertical = 8.dp),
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
              modifier = Modifier.testTag("copy_upi_button").minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (copiedUpi) SuccessGreen else GoldTextDark)
                .clickable { copyToClipboard(context, "UPI ID", config.upiId); copiedUpi = true }
                .padding(horizontal = 12.dp, vertical = 7.dp),
              contentAlignment = Alignment.Center,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(14.dp))
                Text(if (copiedUpi) "Copied" else "Copy", style = MaterialTheme.typography.labelMedium, color = SurfaceWhite)
              }
            }
          }
        }

        if (!showTimer) {
          Spacer(Modifier.height(10.dp))
          presets.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { preset ->
                val selected = amountText == preset.toString()
                Surface(
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().padding(vertical = 2.dp),
                  shape = RoundedCornerShape(12.dp),
                  color = if (selected) NavyMid else glass.chipBg,
                  border = if (selected) BorderStroke(1.5.dp, SkyPrimary) else null,
                  onClick = { amountText = preset.toString(); localError = "" },
                ) {
                  Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                      "₹${if (preset >= 1000) "${preset / 1000}K" else preset}",
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                      color = if (selected) SurfaceWhite else glass.accentText,
                    )
                  }
                }
              }
            }
          }
          Spacer(Modifier.height(6.dp))
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; localError = "" },
            label = { Text("Custom amount (₹${config.minDep.toInt()}–₹${config.maxDep.toInt()})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              unfocusedContainerColor = glass.inputBg,
              focusedContainerColor = glass.inputBg,
              unfocusedBorderColor = glass.border,
              focusedBorderColor = SkyPrimary,
              focusedTextColor = glass.titleText,
              unfocusedTextColor = glass.titleText,
            ),
            modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input"),
          )
          Spacer(Modifier.height(8.dp))
          if (config.showDirectUpiButton) {
            if (installedUpiApps.isNotEmpty()) {
              installedUpiApps.take(4).chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  pair.forEach { app ->
                    OutlinedButton(
                      onClick = { triggerUpiLaunch(app.packageName) },
                      shape = RoundedCornerShape(12.dp),
                      border = BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.45f)),
                      modifier = Modifier.weight(1f).minimumInteractiveComponentSize().padding(vertical = 2.dp),
                    ) {
                      Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = OceanBlue, modifier = Modifier.size(14.dp))
                      Spacer(Modifier.width(4.dp))
                      Text(app.label, maxLines = 1, style = MaterialTheme.typography.labelMedium, color = OceanBlue)
                    }
                  }
                  if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
              }
              Spacer(Modifier.height(6.dp))
            }
            GradientButton(
              text = "Open UPI App (${CoimaxFormat.rupee(parsedAmount)})",
              isSuccess = true,
              onClick = { triggerUpiLaunch(null) },
              testTag = "open_upi_app_button",
            )
          }
          if (isLiveBackend && onCreateGatewayPayin != null) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
              value = phoneText,
              onValueChange = { phoneText = it.filter { ch -> ch.isDigit() }.take(10); localError = "" },
              label = { Text("Mobile Number (for Online Gateway)") },
              placeholder = { Text("10-digit number") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = glass.inputBg,
                focusedContainerColor = glass.inputBg,
                unfocusedBorderColor = glass.border,
                focusedBorderColor = SkyPrimary,
                focusedTextColor = glass.titleText,
                unfocusedTextColor = glass.titleText,
              ),
              modifier = Modifier.fillMaxWidth().testTag("gateway_phone_input"),
            )
            Spacer(Modifier.height(6.dp))
            GradientButton(
              text = if (isBusy) "Creating Order..." else "Pay Online (Instant UPI Gateway)",
              isGold = true,
              isLoading = isBusy,
              enabled = !isBusy,
              onClick = {
                if (parsedAmount < config.minDep || parsedAmount > config.maxDep) {
                  localError = "Enter amount between ₹${config.minDep.toInt()} and ₹${config.maxDep.toInt()}."
                  return@GradientButton
                }
                if (phoneText.length != 10) {
                  localError = "Enter a valid 10-digit mobile number for online gateway."
                  return@GradientButton
                }
                localError = ""
                onCreateGatewayPayin(parsedAmount, phoneText) { result ->
                  result.onSuccess { (checkoutUrl, orderRef) ->
                    gatewayOrderRef = orderRef
                    if (checkoutUrl.startsWith("https://", ignoreCase = true)) {
                      val opened = runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl)).apply {
                          if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                        true
                      }.getOrDefault(false)
                      if (opened) {
                        showTimer = true
                        Toast.makeText(context, "Order $orderRef created!", Toast.LENGTH_SHORT).show()
                      } else {
                        localError = "Could not open checkout link. Please try again."
                      }
                    } else {
                      localError = "Gateway did not return a valid HTTPS checkout link."
                    }
                  }.onFailure { err ->
                    localError = err.message ?: "Online gateway is currently unavailable."
                  }
                }
              },
              testTag = "pay_via_gateway_api_button",
            )
            if (gatewayOrderRef.isNotBlank()) {
              Spacer(Modifier.height(3.dp))
              Text(
                "Order Ref: $gatewayOrderRef",
                style = MaterialTheme.typography.labelSmall,
                color = SuccessGreen,
                textAlign = TextAlign.Center,
              )
            }
          }
          val gatewayUrl = config.paymentGatewayUrl.trim()
          if (config.paymentGatewayEnabled && gatewayUrl.startsWith("https://", ignoreCase = true)) {
            Spacer(Modifier.height(8.dp))
            GradientButton(
              text = config.paymentGatewayLabel.ifBlank { "Pay Online (Card / UPI)" },
              onClick = {
                val opened = runCatching {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(gatewayUrl)).apply {
                    if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                  context.startActivity(intent)
                  true
                }.getOrDefault(false)
                if (opened) {
                  localError = ""
                  showTimer = true
                } else {
                  localError = "Could not open the payment link. Please check your browser."
                }
              },
              testTag = "open_payment_gateway_button",
            )
            Spacer(Modifier.height(3.dp))
            Text(
              "After paying online, paste your UTR / Payment ID below.",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
              textAlign = TextAlign.Center,
            )
          }
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = utrText,
          onValueChange = { utrText = it.filter { ch -> ch.isLetterOrDigit() }.take(24); localError = "" },
          label = { Text("UPI Transaction ID / UTR") },
          placeholder = { Text("Enter 12-digit UTR") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = glass.inputBg,
            focusedContainerColor = glass.inputBg,
            unfocusedBorderColor = glass.border,
            focusedBorderColor = SkyPrimary,
            focusedTextColor = glass.titleText,
            unfocusedTextColor = glass.titleText,
          ),
          modifier = Modifier.fillMaxWidth().testTag("deposit_utr_input"),
        )
        if (localError.isNotBlank()) {
          Spacer(Modifier.height(6.dp))
          Text(localError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(12.dp))
        GradientButton(
          text = if (isBusy) "Submitting..." else "Submit Deposit",
          isSuccess = true,
          enabled = !isBusy,
          onClick = {
            if (parsedAmount < config.minDep || parsedAmount > config.maxDep) {
              localError = "Enter amount between ₹${config.minDep.toInt()} and ₹${config.maxDep.toInt()}."
              return@GradientButton
            }
            if (utrText.length < 8) {
              localError = "Enter valid UTR / Transaction ID (min 8 characters)."
              return@GradientButton
            }
            onSubmit(parsedAmount, utrText)
          },
          testTag = "submit_deposit_button",
        )
      }
    }
  }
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
  val glass = LocalCoimaxGlass.current
  val dialogBg = if (glass.isDark) Color(0xFF151C28) else SurfaceWhite
  val presets = listOf(300, 1000, 5000, 10000, 50000, 100000)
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
      color = dialogBg,
      border = if (glass.isDark) BorderStroke(1.dp, glass.glassBorderTop) else null,
    ) {
      Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Withdraw Funds", style = MaterialTheme.typography.titleLarge, color = glass.titleText)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = glass.titleText)
          }
        }
        Text("Available balance: ${CoimaxFormat.rupee(availableBalance)}", style = MaterialTheme.typography.bodyMedium, color = if (glass.isDark) SuccessBright else SuccessGreen, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        presets.chunked(3).forEach { row ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { preset ->
              val selected = amountText == preset.toString()
              Surface(
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().padding(vertical = 2.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) NavyMid else glass.chipBg,
                onClick = { amountText = preset.toString(); localError = "" },
              ) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                  Text(
                    "₹${if (preset >= 1000) "${preset / 1000}K" else preset}",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = if (selected) SurfaceWhite else glass.accentText,
                  )
                }
              }
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; localError = "" },
          label = { Text("Amount (₹${config.minWit.toInt()}–₹${config.maxWit.toInt()})") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = glass.inputBg,
            focusedContainerColor = glass.inputBg,
            unfocusedBorderColor = glass.border,
            focusedBorderColor = SkyPrimary,
            focusedTextColor = glass.titleText,
            unfocusedTextColor = glass.titleText,
          ),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = upiText,
          onValueChange = { upiText = it.trim(); localError = "" },
          label = { Text("Your UPI ID") },
          placeholder = { Text("example@upi / @paytm / @ybl") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = glass.inputBg,
            focusedContainerColor = glass.inputBg,
            unfocusedBorderColor = glass.border,
            focusedBorderColor = SkyPrimary,
            focusedTextColor = glass.titleText,
            unfocusedTextColor = glass.titleText,
          ),
          modifier = Modifier.fillMaxWidth().testTag("withdraw_upi_input"),
        )
        if (localError.isNotBlank()) {
          Spacer(Modifier.height(6.dp))
          Text(localError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(14.dp))
        GradientButton(
          text = if (isBusy) "Submitting..." else "Submit Withdrawal",
          isSuccess = true,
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
