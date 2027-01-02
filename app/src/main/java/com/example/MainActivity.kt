package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PlanSpec
import com.example.ui.AdminAlertHelper
import com.example.ui.CoimaxUiState
import com.example.ui.CoimaxViewModel
import com.example.ui.components.AnimatedDotsLoader
import com.example.ui.components.CoimaxBottomNav
import com.example.ui.components.CoimaxLogo
import com.example.ui.components.CoimaxTab
import com.example.ui.components.DepositDialog
import com.example.ui.components.HomePromoPopupDialog
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.PlanBuyConfirmDialog
import com.example.ui.components.RichStatusPopup
import com.example.ui.components.SupportFab
import com.example.ui.components.WithdrawDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.ScratchScreen
import com.example.ui.screens.TermsScreen
import com.example.ui.screens.TradeScreen
import com.example.ui.theme.CoimaxTheme
import com.example.ui.theme.LocalCoimaxGlass
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.Sapphire
import com.example.ui.theme.SkyBright
import com.example.ui.theme.SurfaceWhite

private object CoimaxRoute {
  const val HOME = "home"
  const val PLANS = "plans"
  const val SCRATCH = "scratch"
  const val TEAM = "team"
  const val PROFILE = "profile"
  const val TRADE = "trade"
  const val HISTORY = "history"
  const val NOTIFICATIONS = "notifications"
  const val TERMS = "terms"
  const val ADMIN = "admin"
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    AdminAlertHelper.ensureChannel(this)
    setContent {
      val vm: CoimaxViewModel = viewModel()
      val state by vm.uiState.collectAsStateWithLifecycle()
      CoimaxTheme(
        darkTheme = state.darkMode,
        themeKey = state.config.appThemeKey,
        buyButtonColorKey = state.config.buyButtonColorKey,
        priceBadgeColorKey = state.config.priceBadgeColorKey,
        uiSurfaceStyle = state.config.uiSurfaceStyle,
        navBarStyle = state.config.navBarStyle,
        buttonStyle = state.config.buttonStyle,
      ) {
        CoimaxApp(vm = vm, state = state)
      }
    }
  }
}

@Composable
private fun CoimaxApp(vm: CoimaxViewModel, state: CoimaxUiState) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  var showDeposit by remember { mutableStateOf(false) }
  var showWithdraw by remember { mutableStateOf(false) }
  var pendingBuyPlan by remember { mutableStateOf<PlanSpec?>(null) }
  var promoShownKey by remember { mutableStateOf("") }
  var showPromoPopup by remember { mutableStateOf(false) }

  var askedAdminNotif by remember { mutableStateOf(false) }
  val notifPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission(),
  ) { }

  LaunchedEffect(state.user?.id, state.user?.role) {
    val user = state.user ?: return@LaunchedEffect
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        user.role.equals("admin", ignoreCase = true) &&
        !askedAdminNotif
    ) {
      askedAdminNotif = true
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  LaunchedEffect(state.snackMessage) {
    val msg = state.snackMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    vm.clearSnack()
  }

  // Trigger Admin Home Promo Pop-up once per message per session when active, auto mode, & unexpired
  LaunchedEffect(
    state.user?.id,
    state.config.popupEnabled,
    state.config.popupMode,
    state.config.popupTitle,
    state.config.popupMessage,
    state.config.popupLinkUrl,
    state.config.popupExpiresAtMs,
  ) {
    val uid = state.user?.id ?: return@LaunchedEffect
    val cfg = state.config
    val active =
      cfg.popupEnabled &&
        cfg.popupMode != "manual" &&
        (cfg.popupMessage.isNotBlank() || cfg.popupImageUrl.isNotBlank() || cfg.popupLinkUrl.isNotBlank()) &&
        (cfg.popupExpiresAtMs == 0L || System.currentTimeMillis() <= cfg.popupExpiresAtMs)
    val key = "$uid|${cfg.popupTitle}|${cfg.popupMessage}|${cfg.popupLinkUrl}|${cfg.popupExpiresAtMs}"
    if (active && promoShownKey != key) {
      promoShownKey = key
      showPromoPopup = true
    }
  }

  val openSupport: () -> Unit = {
    val rawUrl = state.config.supportTg.trim()
    val isSafeHttp = rawUrl.startsWith("https://") || rawUrl.startsWith("http://")
    val launched =
      if (isSafeHttp) {
        runCatching {
          val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(intent)
        }.isSuccess
      } else {
        false
      }
    if (!launched) {
      vm.showModal(
        "Support",
        if (rawUrl.isNotBlank()) "Contact support at:\n$rawUrl" else "Support link is not configured yet.",
      )
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    when {
      state.isBootstrapping -> CoimaxSplashScreen(state.config.appName, state.config.appLogoUrl)
      state.user == null -> {
        AuthScreen(
          state = state,
          onStepChange = vm::setAuthStep,
          onSignIn = vm::signIn,
          onSignUp = vm::signUp,
          onVerifyOtp = vm::verifyOtp,
          onResendOtp = vm::resendOtp,
          onSendForgotOtp = vm::sendForgotOtp,
          onConfirmForgotOtp = vm::confirmForgotOtp,
        )
      }
      else -> {
        AuthenticatedShell(
          state = state,
          vm = vm,
          snackbarHostState = snackbarHostState,
          onOpenDeposit = { showDeposit = true },
          onOpenWithdraw = { showWithdraw = true },
          onRequestBuyPlan = { plan -> pendingBuyPlan = plan },
          onOpenSupport = openSupport,
        )
      }
    }

    if (state.user == null) {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
      ) { data ->
        CoimaxSnackbar(message = data.visuals.message)
      }
    }

    // Home Promo Pop-up configured by Admin
    if (showPromoPopup && state.user != null) {
      HomePromoPopupDialog(
        config = state.config,
        onDismiss = { showPromoPopup = false },
      )
    }

    // Plan Buy Confirmation Pop-up
    pendingBuyPlan?.let { plan ->
      val user = state.user
      if (user != null) {
        PlanBuyConfirmDialog(
          plan = plan,
          walletBalance = user.balance,
          onDismiss = { pendingBuyPlan = null },
          onConfirm = {
            pendingBuyPlan = null
            vm.buyPlan(plan)
          },
        )
      } else {
        pendingBuyPlan = null
      }
    }

    // Rich Status Pop-up (Green Tick Success / Insufficient Balance / Clean Error)
    state.richPopup?.let { popup ->
      RichStatusPopup(
        popup = popup,
        onDismiss = vm::dismissModal,
        onDepositNow = {
          vm.dismissModal()
          showDeposit = true
        },
      )
    }

    if (showDeposit && state.user != null) {
      val currentUser = state.user!!
      val knownPhone = state.savedGatewayPhone.ifBlank { currentUser.phone }
      DepositDialog(
        config = state.config,
        userUid = currentUser.uid,
        knownPhone = knownPhone,
        savedUpi = currentUser.savedUpi,
        isBusy = state.isBusy,
        isLiveBackend = state.backendMode == com.example.data.model.BackendMode.SUPABASE_LIVE,
        onCreateGatewayPayin = vm::createGatewayPayin,
        onDismiss = { showDeposit = false },
        onSubmit = { amount, utr ->
          vm.submitDeposit(amount, utr) { showDeposit = false }
        },
      )
    }

    if (showWithdraw && state.user != null) {
      val currentUser = state.user!!
      WithdrawDialog(
        config = state.config,
        availableBalance = currentUser.balance,
        savedUpi = currentUser.savedUpi,
        isBusy = state.isBusy,
        onDismiss = { showWithdraw = false },
        onSubmit = { amount, upiId ->
          vm.submitWithdraw(amount, upiId) { showWithdraw = false }
        },
      )
    }
  }
}

@Composable
private fun CoimaxSplashScreen(appName: String, logoUrl: String) {
  val glass = com.example.ui.theme.LocalCoimaxGlass.current
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Brush.linearGradient(listOf(glass.headerStart, glass.headerMid, glass.headerEnd))),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
      CoimaxLogo(size = 84.dp, logoUrl = logoUrl)
      Text(
        text = appName.ifBlank { stringResource(R.string.app_name) },
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        color = SurfaceWhite,
      )
      com.example.ui.components.IosLoadingIndicator(color = SurfaceWhite, size = 30.dp)
    }
  }
}

@Composable
private fun AuthenticatedShell(
  state: CoimaxUiState,
  vm: CoimaxViewModel,
  snackbarHostState: SnackbarHostState,
  onOpenDeposit: () -> Unit,
  onOpenWithdraw: () -> Unit,
  onRequestBuyPlan: (PlanSpec) -> Unit,
  onOpenSupport: () -> Unit,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: CoimaxRoute.HOME

  val tabRoutes = remember { CoimaxTab.entries.map { it.route }.toSet() }
  val navigateTo: (String) -> Unit = { route ->
    if (route == CoimaxRoute.HOME) {
      if (currentRoute != CoimaxRoute.HOME) {
        val popped = navController.popBackStack(CoimaxRoute.HOME, inclusive = false)
        if (!popped) {
          navController.navigate(CoimaxRoute.HOME) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
          }
        }
      }
    } else if (route != currentRoute) {
      if (route in tabRoutes) {
        navController.navigate(route) {
          popUpTo(CoimaxRoute.HOME) { inclusive = false }
          launchSingleTop = true
        }
      } else {
        navController.navigate(route) { launchSingleTop = true }
      }
    }
  }
  val goBack: () -> Unit = {
    if (!navController.popBackStack()) {
      navigateTo(CoimaxRoute.HOME)
    }
  }

  val showSupportFab =
    currentRoute in setOf(
      CoimaxRoute.HOME,
      CoimaxRoute.PLANS,
      CoimaxRoute.TRADE,
      CoimaxRoute.TEAM,
      CoimaxRoute.PROFILE,
    )

  LiquidGlassBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val isExpanded = maxWidth >= 840.dp
      val showBottomNav = !isExpanded && currentRoute != CoimaxRoute.ADMIN

      val navHostContent: @Composable (Modifier) -> Unit = { hostModifier ->
        NavHost(
          navController = navController,
          startDestination = CoimaxRoute.HOME,
          modifier = hostModifier,
          enterTransition = { fadeIn() },
          exitTransition = { fadeOut() },
        ) {
          composable(CoimaxRoute.HOME) {
            HomeScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onToggleHideBalance = vm::toggleHideBalance,
              onToggleDarkMode = vm::toggleDarkMode,
              onOpenDeposit = onOpenDeposit,
              onOpenWithdraw = onOpenWithdraw,
              onOpenTrade = { navigateTo(CoimaxRoute.TRADE) },
              onOpenHistory = { navigateTo(CoimaxRoute.HISTORY) },
              onOpenPlans = { navigateTo(CoimaxRoute.PLANS) },
              onOpenRefer = { navigateTo(CoimaxRoute.TEAM) },
              onOpenNotifications = { navigateTo(CoimaxRoute.NOTIFICATIONS) },
              onBuyPlan = onRequestBuyPlan,
            )
          }
          composable(CoimaxRoute.PLANS) {
            PlansScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
              onBuyPlan = onRequestBuyPlan,
            )
          }
          composable(CoimaxRoute.SCRATCH) {
            ScratchScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
              onClaimScratch = vm::claimScratchCard,
            )
          }
          composable(CoimaxRoute.TEAM) {
            ReferScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
            )
          }
          composable(CoimaxRoute.PROFILE) {
            ProfileScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
              onToggleDarkMode = vm::toggleDarkMode,
              onOpenDeposit = onOpenDeposit,
              onOpenWithdraw = onOpenWithdraw,
              onNavigate = navigateTo,
              onSaveUpi = vm::saveUpiId,
              onUpdateAvatar = vm::updateAvatarUri,
              onOpenAdmin = { navigateTo(CoimaxRoute.ADMIN) },
              onLogout = vm::signOut,
            )
          }
          composable(CoimaxRoute.TRADE) {
            TradeScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
              onTrade = vm::tradeCoin,
            )
          }
          composable(CoimaxRoute.HISTORY) {
            HistoryScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onBack = goBack,
            )
          }
          composable(CoimaxRoute.NOTIFICATIONS) {
            NotificationsScreen(
              state = state,
              onRefresh = vm::refreshAll,
              onMarkAllRead = vm::markAllNotificationsRead,
              onBack = goBack,
            )
          }
          composable(CoimaxRoute.TERMS) {
            TermsScreen(onBack = goBack)
          }
          composable(CoimaxRoute.ADMIN) {
            AdminPanelScreen(
              state = state,
              onBack = goBack,
              onPrepare = vm::prepareAdminPanel,
              onClaimOrUnlock = vm::claimOrUnlockAdmin,
              onLock = vm::lockAdmin,
              onRefresh = vm::refreshAdminData,
              onReviewDeposit = vm::reviewDeposit,
              onReviewWithdraw = vm::reviewWithdraw,
              onUpsertPlan = vm::adminUpsertPlan,
              onDeletePlan = vm::adminDeletePlan,
              onReorderPlans = vm::adminReorderPlans,
              onBroadcastNotification = vm::adminBroadcastNotification,
              onCreditDueIncomeNow = vm::adminCreditDueIncomeNow,
              onUpdateConfig = vm::updateGlobalConfig,
              onSaveGatewayConfig = vm::saveGatewayConfig,
              onClearGatewayKeys = vm::clearGatewayKeys,
              onUploadImage = vm::uploadAdminImage,
              onToggleDarkMode = vm::toggleDarkMode,
            )
          }
        }
      }

      if (isExpanded) {
        val glass = LocalCoimaxGlass.current
        Row(modifier = Modifier.fillMaxSize()) {
          NavigationRail(
            containerColor = glass.navTop,
            header = {
              Column(
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                CoimaxLogo(size = 42.dp, logoUrl = state.config.appLogoUrl)
              }
            },
            modifier = Modifier.fillMaxHeight().testTag("coimax_nav_rail"),
          ) {
            CoimaxTab.entries.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTo(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                    contentDescription = label,
                  )
                },
                label = { Text(label, maxLines = 1) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = SkyBright,
                    selectedTextColor = SkyBright,
                    indicatorColor = glass.chipBg,
                    unselectedIconColor = glass.mutedText,
                    unselectedTextColor = glass.mutedText,
                  ),
                modifier = Modifier.testTag("rail_item_${tab.route}"),
              )
            }
          }
          Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            navHostContent(Modifier.fillMaxSize().widthIn(max = 600.dp))
            if (showSupportFab) {
              SupportFab(
                onClick = onOpenSupport,
                modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(20.dp),
              )
            }
            SnackbarHost(
              hostState = snackbarHostState,
              modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
            ) { data ->
              CoimaxSnackbar(message = data.visuals.message)
            }
          }
        }
      } else {
        Box(modifier = Modifier.fillMaxSize()) {
          navHostContent(Modifier.fillMaxSize().widthIn(max = 600.dp).align(Alignment.TopCenter))

          if (showSupportFab) {
            SupportFab(
              onClick = onOpenSupport,
              modifier =
                Modifier.align(Alignment.BottomEnd)
                  .navigationBarsPadding()
                  .padding(end = 16.dp, bottom = if (showBottomNav) 108.dp else 20.dp),
            )
          }

          if (showBottomNav) {
            CoimaxBottomNav(
              currentRoute = currentRoute,
              onNavigate = navigateTo,
              modifier = Modifier.align(Alignment.BottomCenter).widthIn(max = 600.dp),
            )
          }

          SnackbarHost(
            hostState = snackbarHostState,
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = if (showBottomNav) 108.dp else 18.dp),
          ) { data ->
            CoimaxSnackbar(message = data.visuals.message)
          }
        }
      }
    }
  }
}

@Composable
private fun CoimaxSnackbar(message: String) {
  Snackbar(
    shape = RoundedCornerShape(16.dp),
    containerColor = NavyDeep,
    contentColor = SurfaceWhite,
  ) {
    Text(text = message, style = MaterialTheme.typography.bodyMedium)
  }
}
