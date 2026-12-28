package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuthStep
import com.example.ui.CoimaxUiState
import com.example.ui.components.BackendStatusChip
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldLight
import com.example.ui.theme.InputBg
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.Sapphire
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
  state: CoimaxUiState,
  onStepChange: (AuthStep) -> Unit,
  onSignIn: (String, String, Boolean) -> Unit,
  onSignUp: (String, String, String, String) -> Unit,
  onVerifyOtp: (String) -> Unit,
  onResendOtp: () -> Unit,
  onSendForgotOtp: (String) -> Unit,
  onConfirmForgotOtp: (String, String, String) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  val bgColors = listOf(glass.headerStart, glass.headerMid, glass.headerEnd)
  Box(
    modifier = Modifier.fillMaxSize().background(Brush.linearGradient(bgColors)),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(listOf(glass.accentGlow.copy(alpha = 0.25f), glass.accentGlow.copy(alpha = 0f))),
        radius = size.width * 0.45f,
        center = Offset(size.width * 0.9f, size.height * 0.08f),
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(GoldLight.copy(alpha = 0.22f), GoldLight.copy(alpha = 0f))),
        radius = size.width * 0.36f,
        center = Offset(size.width * 0.1f, size.height * 0.9f),
      )
    }

    Column(
      modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      GlassCard(modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(), cornerRadius = 28.dp) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CoimaxLogo(size = 76.dp, logoUrl = state.config.appLogoUrl)
          Spacer(Modifier.height(12.dp))
          Text(
            text = when (state.authStep) {
              AuthStep.Login -> state.config.appName.ifBlank { "Coimax" }
              AuthStep.SignUp -> "Create Account"
              is AuthStep.OtpVerify -> "Verify OTP"
              AuthStep.ForgotPassword -> "Forgot Password"
              is AuthStep.ResetPasswordOtp -> "Enter Reset OTP"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = glass.titleText,
          )
          Text(
            text = when (state.authStep) {
              AuthStep.Login -> "Welcome back! Sign in to continue"
              AuthStep.SignUp -> "Join ${state.config.appName.ifBlank { "Coimax" }} in seconds"
              is AuthStep.OtpVerify -> "Enter the 6-digit code sent to ${state.authStep.destination}"
              AuthStep.ForgotPassword -> "We'll send a 6-digit OTP to your email (no browser needed)"
              is AuthStep.ResetPasswordOtp -> "Enter OTP sent to ${state.authStep.email} & set a new password"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = glass.mutedText,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(10.dp))
          BackendStatusChip(mode = state.backendMode)
          Spacer(Modifier.height(18.dp))

          when (val step = state.authStep) {
            AuthStep.Login -> LoginForm(state, onSignIn, onStepChange)
            AuthStep.SignUp -> SignUpForm(state, onSignUp, onStepChange)
            is AuthStep.OtpVerify -> OtpForm(state, onVerifyOtp, onResendOtp) { onStepChange(AuthStep.Login) }
            AuthStep.ForgotPassword -> ForgotEmailForm(state, onSendForgotOtp) { onStepChange(AuthStep.Login) }
            is AuthStep.ResetPasswordOtp -> ResetOtpForm(
              state = state,
              email = step.email,
              onConfirm = onConfirmForgotOtp,
              onResend = { onSendForgotOtp(step.email) },
              onBack = { onStepChange(AuthStep.Login) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AuthField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  isPassword: Boolean = false,
  keyboardType: KeyboardType = KeyboardType.Text,
  testTag: String,
) {
  val glass = LocalCoimaxGlass.current
  var visible by remember { mutableStateOf(false) }
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = { Text(placeholder) },
    singleLine = true,
    visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
    keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
    trailingIcon = if (isPassword) {
      {
        IconButton(onClick = { visible = !visible }) {
          Icon(
            imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
            contentDescription = if (visible) "Hide password" else "Show password",
            tint = glass.mutedText,
          )
        }
      }
    } else null,
    shape = RoundedCornerShape(14.dp),
    colors = OutlinedTextFieldDefaults.colors(
      unfocusedContainerColor = glass.inputBg,
      focusedContainerColor = glass.inputBg,
      unfocusedBorderColor = glass.border,
      focusedBorderColor = LocalCoimaxGlass.current.accentBright,
      focusedTextColor = glass.titleText,
      unfocusedTextColor = glass.titleText,
    ),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  )
}

@Composable
private fun LoginForm(
  state: CoimaxUiState,
  onSignIn: (String, String, Boolean) -> Unit,
  onStepChange: (AuthStep) -> Unit,
) {
  val glass = LocalCoimaxGlass.current
  var identifier by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var rememberMe by remember(state.rememberMe) { mutableStateOf(state.rememberMe) }

  AuthField(identifier, { identifier = it.trim() }, "Email Address", "you@example.com", keyboardType = KeyboardType.Email, testTag = "login_id_input")
  Spacer(Modifier.height(10.dp))
  AuthField(password, { password = it }, "Password", "Enter password", isPassword = true, testTag = "login_password_input")
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.minimumInteractiveComponentSize().clickable { rememberMe = !rememberMe }.testTag("remember_me_checkbox"),
    ) {
      Checkbox(
        checked = rememberMe,
        onCheckedChange = { rememberMe = it },
        colors = CheckboxDefaults.colors(checkedColor = LocalCoimaxGlass.current.accentPrimary),
      )
      Text("Remember me", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp), color = glass.titleText)
    }
    Box(
      modifier = Modifier.minimumInteractiveComponentSize().clickable { onStepChange(AuthStep.ForgotPassword) }.padding(horizontal = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text("Forgot Password?", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = glass.accentText)
    }
  }
  AuthFeedback(state.authError, state.authInfo)
  Spacer(Modifier.height(6.dp))
  GradientButton(
    text = if (state.isBusy) "Signing in..." else "Login",
    enabled = !state.isBusy,
    onClick = { onSignIn(identifier.trim(), password, rememberMe) },
    testTag = "login_submit_button",
  )
  Spacer(Modifier.height(12.dp))
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text("New here? ", style = MaterialTheme.typography.bodyMedium, color = glass.mutedText)
    Box(
      modifier = Modifier.minimumInteractiveComponentSize().clickable { onStepChange(AuthStep.SignUp) }.padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text("Create Account", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = glass.accentText)
    }
  }
}

@Composable
private fun SignUpForm(
  state: CoimaxUiState,
  onSignUp: (String, String, String, String) -> Unit,
  onStepChange: (AuthStep) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var identifier by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var refCode by remember { mutableStateOf("") }

  AuthField(name, { if (it.length <= 24) name = it }, "Full Name (Permanent)", "Your real name", testTag = "signup_name_input")
  Spacer(Modifier.height(10.dp))
  AuthField(identifier, { identifier = it.trim() }, "Email Address", "you@example.com", keyboardType = KeyboardType.Email, testTag = "signup_id_input")
  Spacer(Modifier.height(10.dp))
  AuthField(password, { password = it }, "Password", "Min 8 characters", isPassword = true, testTag = "signup_password_input")
  Spacer(Modifier.height(10.dp))
  AuthField(refCode, { refCode = it.uppercase().take(12) }, "Referral Code (optional)", "Enter code if any", testTag = "signup_ref_input")
  AuthFeedback(state.authError, state.authInfo)
  Spacer(Modifier.height(10.dp))
  GradientButton(
    text = if (state.isBusy) "Creating account..." else "Sign Up",
    enabled = !state.isBusy,
    onClick = { onSignUp(name, identifier, password, refCode) },
    testTag = "signup_submit_button",
  )
  Spacer(Modifier.height(12.dp))
  Row(verticalAlignment = Alignment.CenterVertically) {
    Text("Already have an account? ", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
    Box(
      modifier = Modifier.minimumInteractiveComponentSize().clickable { onStepChange(AuthStep.Login) }.padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text("Login", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = LocalCoimaxGlass.current.accentText)
    }
  }
}

@Composable
private fun OtpForm(
  state: CoimaxUiState,
  onVerifyOtp: (String) -> Unit,
  onResendOtp: () -> Unit,
  onBack: () -> Unit,
) {
  var otp by remember { mutableStateOf("") }
  var cooldown by remember { mutableIntStateOf(30) }
  LaunchedEffect(cooldown) {
    if (cooldown > 0) { delay(1_000L); cooldown-- }
  }

  AuthField(otp, { otp = it.filter { c -> c.isDigit() }.take(6) }, "6-Digit OTP", "123456", keyboardType = KeyboardType.Number, testTag = "otp_input")
  AuthFeedback(state.authError, state.authInfo)
  Spacer(Modifier.height(10.dp))
  GradientButton(
    text = if (state.isBusy) "Verifying..." else "Verify & Continue",
    enabled = !state.isBusy,
    onClick = { onVerifyOtp(otp) },
    testTag = "otp_submit_button",
  )
  Spacer(Modifier.height(8.dp))
  Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier.testTag("otp_resend_button").minimumInteractiveComponentSize()
        .clickable(enabled = cooldown == 0 && !state.isBusy) { onResendOtp(); cooldown = 30 }
        .padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(if (cooldown > 0) "Resend in ${cooldown}s" else "Resend OTP", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (cooldown == 0) LocalCoimaxGlass.current.accentText else TextMuted)
    }
    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onBack).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
      Text("Back to Login", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = TextMuted)
    }
  }
}

@Composable
private fun ForgotEmailForm(
  state: CoimaxUiState,
  onSendOtp: (String) -> Unit,
  onBack: () -> Unit,
) {
  var email by remember { mutableStateOf("") }
  AuthField(email, { email = it.trim() }, "Registered Email", "you@example.com", keyboardType = KeyboardType.Email, testTag = "forgot_id_input")
  AuthFeedback(state.authError, state.authInfo)
  Spacer(Modifier.height(10.dp))
  GradientButton(
    text = if (state.isBusy) "Sending OTP..." else "Send 6-Digit OTP",
    enabled = !state.isBusy,
    onClick = { onSendOtp(email) },
    testTag = "forgot_submit_button",
  )
  Spacer(Modifier.height(10.dp))
  Box(modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onBack).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
    Text("Back to Login", style = MaterialTheme.typography.labelLarge, color = LocalCoimaxGlass.current.accentText)
  }
}

@Composable
private fun ResetOtpForm(
  state: CoimaxUiState,
  email: String,
  onConfirm: (String, String, String) -> Unit,
  onResend: () -> Unit,
  onBack: () -> Unit,
) {
  var otp by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }
  var cooldown by remember { mutableIntStateOf(30) }
  LaunchedEffect(cooldown) {
    if (cooldown > 0) { delay(1_000L); cooldown-- }
  }

  AuthField(otp, { otp = it.filter { c -> c.isDigit() }.take(6) }, "6-Digit OTP Code", "123456", keyboardType = KeyboardType.Number, testTag = "reset_otp_input")
  Spacer(Modifier.height(10.dp))
  AuthField(newPassword, { newPassword = it }, "New Password", "Min 8 characters", isPassword = true, testTag = "reset_new_password_input")
  AuthFeedback(state.authError, state.authInfo)
  Spacer(Modifier.height(10.dp))
  GradientButton(
    text = if (state.isBusy) "Updating..." else "Verify OTP & Save Password",
    isSuccess = true,
    enabled = !state.isBusy,
    onClick = { onConfirm(email, otp, newPassword) },
    testTag = "reset_confirm_button",
  )
  Spacer(Modifier.height(8.dp))
  Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier.minimumInteractiveComponentSize()
        .clickable(enabled = cooldown == 0 && !state.isBusy) { onResend(); cooldown = 30 }
        .padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(if (cooldown > 0) "Resend in ${cooldown}s" else "Resend OTP", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = if (cooldown == 0) LocalCoimaxGlass.current.accentText else TextMuted)
    }
    Box(modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onBack).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
      Text("Back to Login", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = TextMuted)
    }
  }
}

@Composable
private fun AuthFeedback(error: String, info: String) {
  if (error.isNotBlank()) {
    Spacer(Modifier.height(6.dp))
    Text(error, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = DangerRed, textAlign = TextAlign.Center)
  } else if (info.isNotBlank()) {
    Spacer(Modifier.height(6.dp))
    Text(info, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = SuccessGreen, textAlign = TextAlign.Center)
  }
}
