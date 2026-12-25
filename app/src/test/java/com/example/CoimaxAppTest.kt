package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CoimaxDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.RequestStatus
import com.example.data.remote.SupabaseClient
import com.example.data.repository.CoimaxRepository
import com.example.ui.CoimaxFormat
import com.example.ui.components.UpiPaymentHelper
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoimaxAppTest {
  private lateinit var context: Context
  private lateinit var db: CoimaxDatabase
  private lateinit var prefs: SessionPreferences
  private lateinit var repo: CoimaxRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, CoimaxDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    prefs = SessionPreferences(context)
    // Pass empty overrides so tests run isolated in local Room mode without touching live Supabase
    val localOnlySupabase = SupabaseClient(prefs, rawUrl = "", rawAnonKey = "")
    repo = CoimaxRepository(db.coimaxDao(), prefs, localOnlySupabase)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `upi payment uri contains all required parameters and formats amount properly`() {
    val uri = UpiPaymentHelper.buildPayUri(
      upiId = "9229840449@fam",
      amount = 500.0,
      payeeName = "Coimax",
      note = "Coimax Deposit",
      txnRef = "CMX12345",
    )
    assertEquals("upi", uri.scheme)
    assertEquals("pay", uri.host)
    assertEquals("9229840449@fam", uri.getQueryParameter("pa"))
    assertEquals("Coimax", uri.getQueryParameter("pn"))
    assertEquals("500.00", uri.getQueryParameter("am"))
    assertEquals("INR", uri.getQueryParameter("cu"))
    assertEquals("CMX12345", uri.getQueryParameter("tr"))
    assertEquals("Coimax Deposit", uri.getQueryParameter("tn"))
  }

  @Test
  fun `upi app discovery returns installed apps and launches intent cleanly`() {
    val uri = UpiPaymentHelper.buildPayUri("9229840449@fam", 500.0)
    // Before registering any UPI handler, launch returns false instead of opening empty chooser
    assertTrue(UpiPaymentHelper.queryInstalledUpiApps(context, uri).isEmpty())
    assertFalse(UpiPaymentHelper.launchUpiPayment(context, uri, null))

    // Register mock GPay & PhonePe handlers in Robolectric PackageManager
    val pm = shadowOf(context.packageManager)
    val filter = android.content.IntentFilter(Intent.ACTION_VIEW).apply {
      addCategory(Intent.CATEGORY_DEFAULT)
      addDataScheme("upi")
      addDataAuthority("pay", null)
    }
    listOf(
      Triple("com.google.android.apps.nbu.paisa.user", "com.google.android.apps.nbu.paisa.user.PayActivity", "GPay"),
      Triple("com.phonepe.app", "com.phonepe.app.PayActivity", "PhonePe"),
    ).forEach { (pkg, cls, label) ->
      val activityInfo = ActivityInfo().apply {
        packageName = pkg
        name = cls
        nonLocalizedLabel = label
        exported = true
        applicationInfo = android.content.pm.ApplicationInfo().apply {
          packageName = pkg
          nonLocalizedLabel = label
        }
      }
      val component = android.content.ComponentName(pkg, cls)
      pm.addOrUpdateActivity(activityInfo)
      pm.addIntentFilterForActivity(component, filter)
    }

    val found = UpiPaymentHelper.queryInstalledUpiApps(context, uri)
    assertEquals(2, found.size)
    assertTrue(found.any { it.packageName == "com.google.android.apps.nbu.paisa.user" })
    assertTrue(found.any { it.packageName == "com.phonepe.app" })

    // Direct package launch succeeds
    val launched = UpiPaymentHelper.launchUpiPayment(context, uri, "com.phonepe.app")
    assertTrue(launched)
    val nextIntent = shadowOf(context as android.app.Application).nextStartedActivity
    assertNotNull(nextIntent)
    assertEquals("com.phonepe.app", nextIntent.`package`)
    assertEquals(uri, nextIntent.data)

    // Chooser launch succeeds
    val chooserLaunched = UpiPaymentHelper.launchUpiPayment(context, uri, null)
    assertTrue(chooserLaunched)
    val chooserIntent = shadowOf(context as android.app.Application).nextStartedActivity
    assertEquals(Intent.ACTION_CHOOSER, chooserIntent.action)
  }

  @Test
  fun `full user journey deposit approve buy plan logout login persists everything`() = runTest {
    // 1. Sign up (email only)
    assertTrue(repo.signUpStart("Rahul", "rahul@example.com", "StrongPass1!", "").isSuccess)
    val userId = repo.restoreSessionUserId()!!

    // 2. Deposit submission & duplicate UTR rejection
    assertTrue(repo.submitDeposit(userId, 1000.0, "UTR123456789").isSuccess)
    assertTrue(repo.submitDeposit(userId, 500.0, "UTR123456789").isFailure)
    val dep = repo.getUserDeposits(userId).single()
    assertEquals(RequestStatus.PENDING, dep.status)

    // 3. Admin approves deposit -> ₹1000 credited
    assertTrue(repo.reviewDeposit(dep.id, approve = true).isSuccess)
    assertEquals(1000.0, repo.loadUserProfile(userId).balance, 0.01)

    // 4. Buy ₹500 Silver plan -> ₹500 deducted + 1 bonus scratch card
    assertTrue(repo.buyPlan(userId, 500, "Silver").isSuccess)
    // Duplicate plan rejected
    assertTrue(repo.buyPlan(userId, 500, "Silver").isFailure)
    // Plan > balance rejected (₹500 left, ₹1000 Gold fails)
    assertTrue(repo.buyPlan(userId, 1000, "Gold").isFailure)

    val beforeLogout = repo.loadUserProfile(userId)
    assertEquals(500.0, beforeLogout.balance, 0.01)
    assertEquals(1, beforeLogout.scratchExtra)
    assertEquals(1, repo.getActivePlans(userId).size)

    // 5. Save UPI & update name
    assertTrue(repo.updateSavedUpi(userId, "rahul@ybl").isSuccess)
    assertTrue(repo.updateName(userId, "Rahul Kumar").isSuccess)

    // 6. Logout -> Login: NOTHING resets
    repo.signOut()
    assertEquals(null, repo.restoreSessionUserId())

    val relogin = repo.signIn("rahul@example.com", "StrongPass1!").getOrThrow()
    assertEquals("Rahul Kumar", relogin.name)
    assertEquals("rahul@ybl", relogin.savedUpi)
    assertEquals(500.0, relogin.balance, 0.01)
    assertEquals(1, relogin.scratchExtra)
    assertEquals(1, repo.getActivePlans(relogin.id).size)
  }

  @Test
  fun `ist midnight payout credits only users with active plans and never double credits`() = runTest {
    // User A buys ₹1000 plan yesterday (IST)
    repo.signUpStart("Alice", "alice@example.com", "Password123", "").getOrThrow()
    val aliceId = repo.restoreSessionUserId()!!
    repo.submitDeposit(aliceId, 1500.0, "ALICEUTR1234").getOrThrow()
    val aliceDep = repo.getUserDeposits(aliceId).single()
    repo.reviewDeposit(aliceDep.id, approve = true).getOrThrow()
    repo.buyPlan(aliceId, 1000, "Gold").getOrThrow() // ₹500 left, 2% daily = ₹20/day

    // Shift Alice's plan start back by 1 IST calendar day (simulating 12:00 AM IST crossing)
    val plan = db.coimaxDao().getPlansForUser(aliceId).single()
    db.coimaxDao().updatePlan(plan.copy(startedAtMs = plan.startedAtMs - 86_400_000L))

    // User B signs up with balance but buys NO plan
    repo.signOut()
    repo.signUpStart("Bob", "bob@example.com", "Password123", "").getOrThrow()
    val bobId = repo.restoreSessionUserId()!!
    repo.submitDeposit(bobId, 1000.0, "BOBUTR123456").getOrThrow()
    val bobDep = repo.getUserDeposits(bobId).single()
    repo.reviewDeposit(bobDep.id, approve = true).getOrThrow()

    // Reload Alice twice -> credited EXACTLY ₹20 once (never double-credited)
    val aliceAfter1 = repo.loadUserProfile(aliceId)
    assertEquals(520.0, aliceAfter1.balance, 0.01)
    assertEquals(1, repo.getActivePlans(aliceId).single().daysCredited)

    val aliceAfter2 = repo.loadUserProfile(aliceId)
    assertEquals(520.0, aliceAfter2.balance, 0.01)
    assertEquals(1, repo.getActivePlans(aliceId).single().daysCredited)

    // Bob has NO plan -> balance stays ₹1000 (₹0 plan income)
    val bobAfter = repo.loadUserProfile(bobId)
    assertEquals(1000.0, bobAfter.balance, 0.01)
  }

  @Test
  fun `scratch cards reward 50 first then 49 bonus and trade and withdraw refund work`() = runTest {
    repo.signUpStart("Sam", "sam@example.com", "Password123", "").getOrThrow()
    val samId = repo.restoreSessionUserId()!!

    // Daily scratch card gives ₹50
    val win1 = repo.claimScratchCard(samId).getOrThrow()
    assertEquals(50, win1)
    // No bonus cards yet -> second claim fails
    assertTrue(repo.claimScratchCard(samId).isFailure)

    // Deposit ₹500 -> buy ₹500 plan -> unlocks 1 bonus card giving ₹49
    repo.submitDeposit(samId, 500.0, "SAMUTR123456").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(samId).single().id, approve = true).getOrThrow()
    repo.buyPlan(samId, 500, "Silver").getOrThrow()
    val win2 = repo.claimScratchCard(samId).getOrThrow()
    assertEquals(49, win2)
    assertTrue(repo.claimScratchCard(samId).isFailure)

    // Balance: 50 + 500 - 500 + 49 = ₹99; deposit ₹500 more to test Trade + Withdraw refund
    repo.submitDeposit(samId, 500.0, "SAMUTR999999").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(samId).first { it.utr == "SAMUTR999999" }.id, approve = true).getOrThrow()

    // Trade buy 2 coins @ ₹100 = ₹200 -> balance ₹399, qty 2
    assertTrue(repo.tradeCoin(samId, isBuy = true, qty = 2, currentPrice = 100.0).isSuccess)
    var p = repo.loadUserProfile(samId)
    assertEquals(399.0, p.balance, 0.01)
    assertEquals(2, p.coinQty)

    // Sell 1 coin @ ₹120 -> balance ₹519, qty 1
    assertTrue(repo.tradeCoin(samId, isBuy = false, qty = 1, currentPrice = 120.0).isSuccess)
    p = repo.loadUserProfile(samId)
    assertEquals(519.0, p.balance, 0.01)
    assertEquals(1, p.coinQty)

    // Withdraw ₹300 held -> balance ₹219; Admin rejects -> refunded back to ₹519
    assertTrue(repo.submitWithdraw(samId, 300.0, "sam@paytm").isSuccess)
    assertEquals(219.0, repo.loadUserProfile(samId).balance, 0.01)
    val wit = repo.getUserWithdrawals(samId).single()
    assertTrue(repo.reviewWithdraw(wit.id, approve = false).isSuccess)
    assertEquals(519.0, repo.loadUserProfile(samId).balance, 0.01)
  }

  @Test
  fun `ist midnight countdown and iso timestamp parser handle supabase formats`() {
    val secs = CoimaxFormat.secondsUntilMidnightIst()
    assertTrue("Countdown must be 0..86400s, got $secs", secs in 0L..86_400L)

    val msUtc = CoimaxFormat.parseIsoToMs("2026-12-25T18:30:00.123456+00:00")
    val msZ = CoimaxFormat.parseIsoToMs("2026-12-25T18:30:00.123Z")
    val msIst = CoimaxFormat.parseIsoToMs("2026-12-26T00:00:00.123+05:30")
    assertEquals(msUtc, msZ)
    assertEquals(msUtc, msIst)
    assertEquals("2026-12-26", CoimaxFormat.todayKeyIst(msUtc))
  }

  @Test
  fun `supabase url normalization handles bare project id and blocks secret keys`() {
    val normalized = SupabaseClient(prefs, rawUrl = "mmwcrgerooltzrwxfidd", rawAnonKey = "test_public_key_placeholder")
    assertEquals("https://mmwcrgerooltzrwxfidd.supabase.co", normalized.supabaseUrl)
    assertTrue(normalized.isConfigured)

    val blockedSecret = SupabaseClient(prefs, rawUrl = "mmwcrgerooltzrwxfidd", rawAnonKey = "sb_secret_blocked")
    assertFalse(blockedSecret.isConfigured)
  }
}
