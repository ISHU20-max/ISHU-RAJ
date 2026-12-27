package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CoimaxDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.DurationUnit
import com.example.data.model.PlanCatalog
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.data.model.RequestStatus
import com.example.data.remote.SupabaseClient
import com.example.data.repository.CoimaxErrorSanitizer
import com.example.data.repository.CoimaxRepository
import com.example.data.repository.HistoryStatusHelper
import com.example.ui.CoimaxFormat
import com.example.ui.components.DynamicQrHelper
import com.example.ui.components.UpiPaymentHelper
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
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
import retrofit2.HttpException
import retrofit2.Response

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
    val localOnlySupabase = SupabaseClient(prefs, rawUrl = "", rawAnonKey = "")
    repo = CoimaxRepository(db.coimaxDao(), prefs, localOnlySupabase)
  }

  @After
  fun tearDown() {
    db.close()
  }

  private fun planByAmount(amount: Int, category: PlanCategory = PlanCategory.INVEST): PlanSpec =
    PlanCatalog.plans.first { it.amount == amount && it.category == category }

  @Test
  fun `catalog contains 12 invest plans up to 1000k and 7 vip plans up to 100k`() {
    val invest = PlanCatalog.plans.filter { it.category == PlanCategory.INVEST }
    val vip = PlanCatalog.plans.filter { it.category == PlanCategory.VIP }
    assertEquals(12, invest.size)
    assertEquals(7, vip.size)
    assertTrue(invest.any { it.amount == 20_000 })
    assertTrue(invest.any { it.amount == 50_000 })
    assertTrue(invest.any { it.amount == 100_000 })
    assertTrue(invest.any { it.amount == 200_000 })
    assertTrue(invest.any { it.amount == 500_000 })
    assertTrue(invest.any { it.amount == 1_000_000 })
    assertEquals(1_000, vip.minOf { it.amount })
    assertEquals(100_000, vip.maxOf { it.amount })
  }

  @Test
  fun `error sanitizer strips raw http status codes and json blobs`() {
    val jsonErr = """{"error":"invalid_grant","error_description":"Invalid login credentials"}"""
    val body400 = jsonErr.toResponseBody("application/json".toMediaType())
    val ex400 = HttpException(Response.error<String>(400, body400))
    val msg400 = CoimaxErrorSanitizer.friendlyMessage(ex400)
    assertFalse("Should not expose raw HTTP 400: $msg400", msg400.contains("400"))
    assertFalse("Should not expose raw JSON braces: $msg400", msg400.contains("{"))

    val body401 = """{"message":"JWT expired"}""".toResponseBody("application/json".toMediaType())
    val ex401 = HttpException(Response.error<String>(401, body401))
    val msg401 = CoimaxErrorSanitizer.friendlyMessage(ex401)
    assertFalse("Should not expose raw HTTP 401: $msg401", msg401.contains("401"))
    assertTrue(msg401.isNotBlank())
  }

  @Test
  fun `history status helper never marks pending or rejected as approved`() {
    assertEquals(
      RequestStatus.PENDING,
      HistoryStatusHelper.resolve("Deposit pending", "pending", 500.0),
    )
    assertEquals(
      RequestStatus.REJECTED,
      HistoryStatusHelper.resolve("Deposit rejected", "rejected", 0.0),
    )
    assertEquals(
      RequestStatus.PENDING,
      HistoryStatusHelper.resolve("Withdraw pending", "", -300.0),
    )
    assertEquals(
      RequestStatus.REJECTED,
      HistoryStatusHelper.resolve("Withdraw refunded", "", 300.0),
    )
    assertEquals(
      RequestStatus.APPROVED,
      HistoryStatusHelper.resolve("Deposit approved", "approved", 500.0),
    )
  }

  @Test
  fun `dynamic qr generates unique payment note and valid bitmap`() {
    val note1 = DynamicQrHelper.generatePaymentNote("CMX123456")
    val note2 = DynamicQrHelper.generatePaymentNote("CMX123456")
    assertTrue(note1.startsWith("CMX-CMX12345-"))
    assertTrue(note2.startsWith("CMX-CMX12345-"))
    assertFalse("Payment notes should vary randomly", note1 == note2)

    val uri = UpiPaymentHelper.buildPayUri("9229840449@fam", 20000.0, "Coimax", note1, note1)
    assertEquals("20000.00", uri.getQueryParameter("am"))
    assertEquals(note1, uri.getQueryParameter("tn"))

    val bmp = DynamicQrHelper.generateQrBitmap(uri.toString(), sizePx = 256)
    assertNotNull(bmp)
    assertEquals(256, bmp!!.width)
    assertEquals(256, bmp.height)
  }

  @Test
  fun `upi app discovery returns installed apps and launches intent cleanly`() {
    val uri = UpiPaymentHelper.buildPayUri("9229840449@fam", 500.0)
    assertTrue(UpiPaymentHelper.queryInstalledUpiApps(context, uri).isEmpty())
    assertFalse(UpiPaymentHelper.launchUpiPayment(context, uri, null))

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
    assertTrue(UpiPaymentHelper.launchUpiPayment(context, uri, "com.phonepe.app"))
    val nextIntent = shadowOf(context as android.app.Application).nextStartedActivity
    assertNotNull(nextIntent)
    assertEquals("com.phonepe.app", nextIntent.`package`)
    assertEquals(uri, nextIntent.data)
    assertTrue(UpiPaymentHelper.launchUpiPayment(context, uri, null))
  }

  @Test
  fun `full user journey with permanent name referral reward and remember me`() = runTest {
    // 1. Inviter signs up
    repo.signUpStart("Ishu", "ishu@example.com", "StrongPass1!", "").getOrThrow()
    val inviterId = repo.restoreSessionUserId()!!
    val inviter = repo.loadUserProfile(inviterId)
    val refCode = inviter.referralCode

    // 2. Referee signs up with inviter's code
    repo.signOut()
    repo.signUpStart("Rahul", "rahul@example.com", "StrongPass1!", refCode).getOrThrow()
    val rahulId = repo.restoreSessionUserId()!!

    // 3. Deposit submission & duplicate UTR rejection
    assertTrue(repo.submitDeposit(rahulId, 1000.0, "UTR123456789").isSuccess)
    assertTrue(repo.submitDeposit(rahulId, 500.0, "UTR123456789").isFailure)
    val dep = repo.getUserDeposits(rahulId).single()
    assertEquals(RequestStatus.PENDING, dep.status)

    // 4. Admin deposit list matches user's real UID
    val adminDep = repo.getAllDepositsAdmin().single()
    assertEquals(repo.loadUserProfile(rahulId).uid, adminDep.userUid)

    // 5. Admin approves deposit -> ₹1000 credited
    assertTrue(repo.reviewDeposit(dep.id, approve = true).isSuccess)
    assertEquals(1000.0, repo.loadUserProfile(rahulId).balance, 0.01)

    // 6. Buy ₹500 Silver plan -> triggers referral bonus for inviter
    val silver = planByAmount(500)
    val gold = planByAmount(1000)
    assertTrue(repo.buyPlan(rahulId, silver).isSuccess)
    assertTrue(repo.buyPlan(rahulId, silver).isFailure)
    assertTrue(repo.buyPlan(rahulId, gold).isFailure)

    val inviterAfter = repo.loadUserProfile(inviterId)
    assertTrue("Inviter should earn referral bonus after referee buys first plan", inviterAfter.referralEarned > 0.0)
    val refs = repo.getMyReferrals(inviterId)
    assertEquals(1, refs.size)
    assertEquals("Rahul", refs.single().referredName)
    assertTrue(refs.single().rewarded)

    // 7. Save UPI & mark notifications read
    assertTrue(repo.updateSavedUpi(rahulId, "rahul@ybl").isSuccess)
    val unreadNotifs = repo.getUserNotifications(rahulId)
    assertTrue(unreadNotifs.any { !it.isRead })
    repo.markAllNotificationsRead(rahulId, unreadNotifs.map { it.id })
    assertTrue(repo.getUserNotifications(rahulId).all { it.isRead })

    // 8. Logout -> Login with Remember Me = false does NOT persist session
    repo.signOut()
    val relogin = repo.signIn("rahul@example.com", "StrongPass1!", rememberMe = false).getOrThrow()
    assertEquals("Rahul", relogin.name)
    assertEquals("rahul@ybl", relogin.savedUpi)
    assertEquals(500.0, relogin.balance, 0.01)
    assertFalse(repo.getRememberMe())

    // 9. Login with Remember Me = true DOES persist
    repo.signIn("rahul@example.com", "StrongPass1!", rememberMe = true).getOrThrow()
    assertTrue(repo.getRememberMe())
  }

  @Test
  fun `admin custom plan supports seconds duration and high percent rate`() = runTest {
    val customPlan = PlanSpec(
      id = "vip_flash_test",
      category = PlanCategory.VIP,
      amount = 1000,
      name = "Flash VIP",
      dailyRate = 2.5, // 250%
      durationValue = 10,
      durationUnit = DurationUnit.SECOND,
      durationSeconds = 10L,
      imageUrl = "https://example.com/vip.png",
    )
    val saved = repo.upsertCatalogPlan(customPlan).getOrThrow()
    assertEquals(2.5, saved.dailyRate, 0.001)
    assertEquals(DurationUnit.SECOND, saved.durationUnit)
    assertEquals(10L, saved.durationSeconds)
    assertTrue(repo.getCatalogPlans(includeInactive = true).any { it.id == "vip_flash_test" })

    repo.deleteCatalogPlan("vip_flash_test").getOrThrow()
    assertFalse(repo.getCatalogPlans(includeInactive = true).any { it.id == "vip_flash_test" })
  }

  @Test
  fun `ist midnight payout credits only users with active plans and never double credits`() = runTest {
    repo.signUpStart("Alice", "alice@example.com", "Password123", "").getOrThrow()
    val aliceId = repo.restoreSessionUserId()!!
    repo.submitDeposit(aliceId, 1500.0, "ALICEUTR1234").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(aliceId).single().id, approve = true).getOrThrow()
    repo.buyPlan(aliceId, planByAmount(1000)).getOrThrow()

    val plan = db.coimaxDao().getPlansForUser(aliceId).single()
    db.coimaxDao().updatePlan(plan.copy(startedAtMs = plan.startedAtMs - 86_400_000L))

    repo.signOut()
    repo.signUpStart("Bob", "bob@example.com", "Password123", "").getOrThrow()
    val bobId = repo.restoreSessionUserId()!!
    repo.submitDeposit(bobId, 1000.0, "BOBUTR123456").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(bobId).single().id, approve = true).getOrThrow()

    val aliceAfter1 = repo.loadUserProfile(aliceId)
    assertEquals(520.0, aliceAfter1.balance, 0.01)
    assertEquals(1, repo.getActivePlans(aliceId).single().daysCredited)

    val aliceAfter2 = repo.loadUserProfile(aliceId)
    assertEquals(520.0, aliceAfter2.balance, 0.01)
    assertEquals(1000.0, repo.loadUserProfile(bobId).balance, 0.01)
  }

  @Test
  fun `scratch cards reward 50 first then 49 bonus and trade and withdraw refund work`() = runTest {
    repo.signUpStart("Sam", "sam@example.com", "Password123", "").getOrThrow()
    val samId = repo.restoreSessionUserId()!!

    assertEquals(50, repo.claimScratchCard(samId).getOrThrow())
    assertTrue(repo.claimScratchCard(samId).isFailure)

    repo.submitDeposit(samId, 500.0, "SAMUTR123456").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(samId).single().id, approve = true).getOrThrow()
    repo.buyPlan(samId, planByAmount(500)).getOrThrow()
    assertEquals(49, repo.claimScratchCard(samId).getOrThrow())
    assertTrue(repo.claimScratchCard(samId).isFailure)

    repo.submitDeposit(samId, 500.0, "SAMUTR999999").getOrThrow()
    repo.reviewDeposit(repo.getUserDeposits(samId).first { it.utr == "SAMUTR999999" }.id, approve = true).getOrThrow()

    assertTrue(repo.tradeCoin(samId, isBuy = true, qty = 2, currentPrice = 100.0).isSuccess)
    assertTrue(repo.tradeCoin(samId, isBuy = false, qty = 1, currentPrice = 120.0).isSuccess)
    assertEquals(519.0, repo.loadUserProfile(samId).balance, 0.01)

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
