package io.appfactory.ironrack

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.data.preferences.AppThemeMode
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.AuthProviderType
import io.appfactory.ironrack.platform.BillingPlanOption
import io.appfactory.ironrack.platform.CloudSyncState
import io.appfactory.ironrack.platform.CloudSyncStatus
import io.appfactory.ironrack.platform.DeleteAccountOutcome
import io.appfactory.ironrack.platform.EntitlementSource
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class AuthSyncSubscriptionTest {
    private lateinit var context: Context
    private lateinit var testScope: CoroutineScope
    private lateinit var prefsDir: File
    private lateinit var entitlementDir: File
    private lateinit var viewModelStore: ViewModelStore
    private lateinit var container: AppContainer
    private lateinit var events: MutableList<String>
    private lateinit var fakeAuth: FakeAccountAuthRepository
    private lateinit var fakeSync: FakeCloudSyncRepository
    private lateinit var viewModel: IronRackViewModel

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        prefsDir = Files.createTempDirectory("ir-auth-prefs").toFile()
        entitlementDir = Files.createTempDirectory("ir-auth-ent").toFile()
        viewModelStore = ViewModelStore()
        events = mutableListOf()
        val signedInUser =
            AccountState.SignedIn(
                uid = "user-123",
                displayName = "Iron Lifter",
                email = "lifter@ironrack.test",
                provider = "Email & Password",
                authProviderType = AuthProviderType.EMAIL_PASSWORD,
                isPreviewSession = false,
            )
        fakeAuth = FakeAccountAuthRepository(initialState = signedInUser, events = events)
        fakeSync =
            FakeCloudSyncRepository(
                initialState = CloudSyncState(status = CloudSyncStatus.SYNCED, lastSyncedAtEpochMs = 1_000L),
                events = events,
            )
        val prefsDataStore =
            PreferenceDataStoreFactory.create(scope = testScope) {
                File(prefsDir, "prefs.preferences_pb")
            }
        val entitlementDataStore =
            PreferenceDataStoreFactory.create(scope = testScope) {
                File(entitlementDir, "entitlements.preferences_pb")
            }
        container =
            AppContainer(
                context = context,
                useInMemoryDb = true,
                prefsDataStore = prefsDataStore,
                entitlementDataStore = entitlementDataStore,
                platformOverrides =
                AppPlatformOverrides(
                    accountAuthRepository = fakeAuth,
                    cloudSyncRepository = fakeSync,
                ),
            )
        val factory = IronRackViewModel.Factory(context, container)
        viewModel = ViewModelProvider(viewModelStore, factory)[IronRackViewModel::class.java]
        waitUntil {
            val s = viewModel.uiState.value
            s.accountState is AccountState.SignedIn &&
                s.exercises.isNotEmpty() &&
                s.routines.isNotEmpty() &&
                s.activeMesocycle != null
        }
    }

    @After
    fun tearDown() {
        viewModelStore.clear()
        ShadowLooper.idleMainLooper()
        container.close()
        testScope.cancel()
        prefsDir.deleteRecursively()
        entitlementDir.deleteRecursively()
    }

    @Test
    fun signOutAccount_clearsAccountAndSyncStateWhilePreservingLocalSessions() {
        val savedSession = sampleSession(id = "sess-local-1", title = "Preserved Squat Day")
        runBlocking { container.repository.saveWorkoutSession(savedSession) }
        waitUntil { viewModel.uiState.value.sessions.any { it.id == "sess-local-1" } }

        viewModel.onAction(IronRackAction.SignOutAccount)

        waitUntil {
            viewModel.uiState.value.accountState == AccountState.SignedOut &&
                viewModel.uiState.value.cloudSyncState.status == CloudSyncStatus.IDLE
        }

        assertEquals(1, fakeAuth.signOutCalls)
        assertEquals(1, fakeSync.resetCalls)
        assertEquals(1, viewModel.uiState.value.sessions.size)
        assertEquals("Preserved Squat Day", viewModel.uiState.value.sessions.first().title)
        val dbSessions = runBlocking { container.repository.getSessionsSnapshot() }
        assertEquals(1, dbSessions.size)
        assertEquals("sess-local-1", dbSessions.first().id)
    }

    @Test
    fun requestDeleteAccount_whenRequiresRecentLogin_setsPromptWithoutDeletingCloudData() {
        fakeAuth.requiresRecentLogin = true

        viewModel.onAction(IronRackAction.RequestDeleteAccount)

        waitUntil { viewModel.uiState.value.deleteReauthPrompt != null }

        assertEquals(0, fakeSync.deleteCloudDataCalls)
        assertTrue(viewModel.uiState.value.accountState is AccountState.SignedIn)
        assertEquals(
            DeleteAccountOutcome.RequiresRecentLogin(AuthProviderType.EMAIL_PASSWORD, "lifter@ironrack.test"),
            viewModel.uiState.value.deleteReauthPrompt,
        )
    }

    @Test
    fun reauthenticateAndDeletePassword_deletesCloudDataBeforeAuthUserAndClearsState() {
        fakeAuth.requiresRecentLogin = true
        viewModel.onAction(IronRackAction.RequestDeleteAccount)
        waitUntil { viewModel.uiState.value.deleteReauthPrompt != null }
        assertEquals(0, fakeSync.deleteCloudDataCalls)

        viewModel.onAction(IronRackAction.ReauthenticateAndDeletePassword("strongpass123"))

        waitUntil {
            viewModel.uiState.value.accountState == AccountState.SignedOut &&
                viewModel.uiState.value.deleteReauthPrompt == null
        }

        assertEquals(1, fakeSync.deleteCloudDataCalls)
        assertEquals(CloudSyncStatus.IDLE, viewModel.uiState.value.cloudSyncState.status)
        assertEquals(
            listOf("reauth_password", "delete_cloud_data:user-123", "delete_auth_user:user-123"),
            events,
        )
    }

    @Test
    fun syncCloudNow_passesSerializedJsonAndPreferencesAndUpdatesSyncState() {
        runBlocking {
            container.preferencesRepository.setWeightUnit(WeightUnit.LB)
            container.preferencesRepository.setOneRmFormula(OneRepMaxFormula.BRZYCKI)
            container.preferencesRepository.setDefaultRestSeconds(120)
            container.preferencesRepository.setThemeMode(AppThemeMode.LIGHT)
            container.repository.saveWorkoutSession(sampleSession(id = "sess-sync-1", title = "Bench Sync Test"))
        }
        waitUntil {
            val s = viewModel.uiState.value
            s.sessions.any { it.id == "sess-sync-1" } &&
                s.preferences.weightUnit == WeightUnit.LB &&
                s.preferences.defaultRestSeconds == 120
        }

        viewModel.onAction(IronRackAction.SyncCloudNow)

        waitUntil {
            val s = viewModel.uiState.value
            fakeSync.lastBackupJson != null &&
                s.statusMessage != null &&
                s.cloudSyncState.lastSyncedAtEpochMs == 1_700_000_000_000L
        }

        assertEquals("user-123", fakeSync.lastUid)
        assertEquals(false, fakeSync.lastIsPreviewSession)
        assertEquals(1, fakeSync.lastItemCount)
        assertNotNull(fakeSync.lastBackupJson)
        assertTrue(fakeSync.lastBackupJson!!.contains("Bench Sync Test"))
        assertEquals(
            mapOf<String, Any>(
                "weightUnit" to WeightUnit.LB.name,
                "oneRmFormula" to OneRepMaxFormula.BRZYCKI.name,
                "defaultRestSeconds" to 120,
                "themeMode" to AppThemeMode.LIGHT.name,
            ),
            fakeSync.lastPreferencesMap,
        )
        assertEquals(CloudSyncStatus.SYNCED, viewModel.uiState.value.cloudSyncState.status)
        assertEquals(1_700_000_000_000L, viewModel.uiState.value.cloudSyncState.lastSyncedAtEpochMs)
    }

    @Test
    fun restorePurchasesAndSetTier_updateUiStateTierAndIsPro() {
        assertEquals(AppTier.FREE, viewModel.uiState.value.tier)
        assertFalse(viewModel.uiState.value.isPro)

        viewModel.onAction(IronRackAction.SetTier(AppTier.PRO))
        waitUntil { viewModel.uiState.value.tier == AppTier.PRO }
        assertTrue(viewModel.uiState.value.isPro)

        viewModel.onAction(IronRackAction.RestorePurchases)
        waitUntil { viewModel.uiState.value.statusMessage == "IronRack Pro entitlement restored." }
        assertEquals(AppTier.PRO, viewModel.uiState.value.tier)
        assertTrue(viewModel.uiState.value.isPro)

        viewModel.onAction(IronRackAction.SetTier(AppTier.FREE))
        waitUntil { viewModel.uiState.value.tier == AppTier.FREE }
        assertFalse(viewModel.uiState.value.isPro)
        assertNull(viewModel.uiState.value.aiCoachRecommendation)

        viewModel.onAction(IronRackAction.RestorePurchases)
        waitUntil { viewModel.uiState.value.statusMessage == "Checked purchases: Free Core plan active." }
        assertEquals(AppTier.FREE, viewModel.uiState.value.tier)
        assertFalse(viewModel.uiState.value.isPro)
    }

    @Test
    fun selectBillingPlanAndPurchasePlan_unlocksProAndUpdatesSelectedPlan() {
        assertEquals(BillingPlanOption.YEARLY, viewModel.uiState.value.selectedBillingPlan)
        assertFalse(viewModel.uiState.value.isPro)

        viewModel.onAction(IronRackAction.SelectBillingPlan(BillingPlanOption.MONTHLY))
        waitUntil { viewModel.uiState.value.selectedBillingPlan == BillingPlanOption.MONTHLY }

        viewModel.onAction(IronRackAction.PurchasePlan(BillingPlanOption.MONTHLY, activity = null))
        waitUntil {
            viewModel.uiState.value.isPro &&
                viewModel.uiState.value.entitlementSource == EntitlementSource.LOCAL_PREVIEW_UNLOCK
        }
        assertEquals(AppTier.PRO, viewModel.uiState.value.tier)
    }

    private fun sampleSession(id: String, title: String): WorkoutSession = WorkoutSession(
        id = id,
        title = title,
        startedAtEpochMs = 1_700_000_000_000L,
        completedAtEpochMs = 1_700_003_600_000L,
        sets =
        listOf(
            WorkoutSet(
                id = "${id}_set1",
                sessionId = id,
                exerciseId = "barbell_back_squat",
                exerciseName = "Barbell Back Squat",
                setNumber = 1,
                weightKg = 100.0,
                reps = 5,
                rpe = 8.0,
                setType = SetType.WORKING,
                completed = true,
                isPr = false,
                completedAtEpochMs = 1_700_001_000_000L,
            ),
        ),
    )

    private fun waitUntil(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!predicate()) {
            ShadowLooper.idleMainLooper()
            if (predicate()) return
            if (System.currentTimeMillis() >= deadline) {
                throw AssertionError("Timed out after ${timeoutMs}ms waiting for expected ViewModel state.")
            }
            Thread.sleep(15L)
        }
    }
}
