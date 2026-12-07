package io.appfactory.ironrack

import android.app.Activity
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.BillingCatalogState
import io.appfactory.ironrack.platform.BillingPlanOption
import io.appfactory.ironrack.platform.BillingProductOffer
import io.appfactory.ironrack.platform.DistributionInfo
import io.appfactory.ironrack.platform.EntitlementRepository
import io.appfactory.ironrack.platform.EntitlementSource
import io.appfactory.ironrack.ui.AppRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.nio.file.Files

@Config(qualifiers = "w412dp-h915dp")
@RunWith(RobolectricTestRunner::class)
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testScope: CoroutineScope
    private lateinit var prefsDir: File
    private lateinit var entitlementDir: File
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        prefsDir = Files.createTempDirectory("ir-prefs").toFile()
        entitlementDir = Files.createTempDirectory("ir-entitlements").toFile()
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
            )
    }

    @After
    fun tearDown() {
        container.close()
        testScope.cancel()
        prefsDir.deleteRecursively()
        entitlementDir.deleteRecursively()
    }

    @Test
    fun appRoot_startsWorkoutLogsSetAndSavesSession() {
        composeRule.setContent {
            AppRoot(container = container)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("IRONRACK").assertIsDisplayed()

        waitUntilNodeWithTag("btn_start_routine_ppl_push")
        composeRule.onNodeWithTag("btn_start_empty_workout").performClick()

        waitUntilNodeWithTag("btn_complete_set_1")
        composeRule.onNodeWithTag("btn_complete_set_1").performClick()

        waitUntilNodeWithTag("rest_timer_banner")
        composeRule.onNodeWithTag("rest_timer_banner").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_finish_workout").performClick()

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag("active_workout_card").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("workout_screen").performScrollToNode(hasText("Freestyle Iron Session"))
        composeRule.onNodeWithText("RECENT SESSIONS (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Freestyle Iron Session").assertIsDisplayed()
        composeRule.onNodeWithTag("active_workout_card").assertDoesNotExist()
    }

    @Test
    fun appRoot_plateCalculatorAndRestTimerFlow() {
        composeRule.setContent {
            AppRoot(container = container)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_plates").performClick()
        waitUntilNodeWithTag("barbell_sleeve_canvas")
        composeRule.onNodeWithTag("barbell_sleeve_canvas").assertIsDisplayed()

        composeRule.onNodeWithTag("plate_calculator_screen").performScrollToNode(hasTestTag("btn_plate_plus_big"))
        composeRule.onNodeWithTag("btn_plate_plus_big").performClick()
        composeRule.onNodeWithTag("plate_achieved_weight").assertTextEquals("110 kg")

        composeRule.onNodeWithTag("plate_calculator_screen").performScrollToNode(hasTestTag("btn_rest_90s"))
        composeRule.onNodeWithTag("btn_rest_90s").performClick()

        waitUntilNodeWithTag("rest_timer_banner")
        composeRule.onNodeWithTag("rest_timer_banner").assertIsDisplayed()

        composeRule.onNodeWithTag("rest_timer_skip").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag("rest_timer_banner").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("rest_timer_banner").assertDoesNotExist()
    }

    @Test
    fun appRoot_proPreviewUnlocksMesocycleAndAiCoach() {
        composeRule.setContent {
            AppRoot(container = container)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_settings").performClick()
        waitUntilNodeWithTag("settings_screen")
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("developer_preview_toggle"))
        composeRule.onNodeWithTag("developer_preview_toggle").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("settings_bottom_spacer"))
        waitUntilNodeWithTag("tier_switch_pro")
        composeRule.onNodeWithTag("tier_switch_pro").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            container.entitlementRepository.tier.value == io.appfactory.ironrack.platform.AppTier.PRO
        }
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("tier_switch_pro"))
        composeRule.onNodeWithTag("tier_switch_pro").assertIsSelected()

        composeRule.onNodeWithTag("tab_progress").performClick()
        waitUntilNodeWithTag("analytics_screen")
        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("mesocycle_planner_card"))
        composeRule.onNodeWithTag("mesocycle_planner_card").assertIsDisplayed()

        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("btn_run_ai_coach"))
        composeRule.onNodeWithTag("btn_run_ai_coach").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_run_ai_coach").performClick()

        waitUntilNodeWithTag("ai_coach_result")
        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("ai_coach_result"))
        composeRule.onNodeWithTag("ai_coach_result").assertIsDisplayed()
    }

    @Test
    fun appRoot_settingsOpensSubscriptionAndPrivacyDialogs() {
        composeRule.setContent {
            AppRoot(container = container)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_settings").performClick()
        waitUntilNodeWithTag("settings_screen")
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("btn_open_subscription"))
        composeRule.onNodeWithTag("btn_open_subscription").performClick()

        waitUntilNodeWithTag("subscription_screen")
        composeRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_plan_badge").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_subscription_upgrade").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule
                .onAllNodes(hasTestTag("subscription_plan_badge") and hasText("PRO ACTIVE"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("subscription_plan_badge").performScrollTo().assertTextEquals("PRO ACTIVE")

        composeRule.onNodeWithTag("btn_subscription_back").performScrollTo().performClick()
        waitUntilNodeWithTag("settings_screen")

        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("btn_privacy_policy"))
        composeRule.onNodeWithTag("btn_privacy_policy").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule
                .onAllNodes(hasAnyAncestor(isDialog()) and hasText("Privacy Policy"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNode(hasAnyAncestor(isDialog()) and hasText("Privacy Policy")).assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodes(isDialog()).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun appRoot_playAuthScreenAllowsEmailSignUpAndLogout() {
        if (DistributionInfo.IS_FOSS) return

        composeRule.setContent {
            AppRoot(container = container)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_settings").performClick()
        waitUntilNodeWithTag("btn_open_auth")
        composeRule.onNodeWithTag("btn_open_auth").performClick()

        waitUntilNodeWithTag("auth_screen")
        composeRule.onNodeWithTag("auth_mode_signup").performClick()
        waitUntilNodeWithTag("input_auth_name")
        composeRule.onNodeWithTag("input_auth_email").performScrollTo().performTextInput("lifter@ironrack.app")
        composeRule.onNodeWithTag("input_auth_password").performScrollTo().performTextInput("ironrack123")
        composeRule.onNodeWithTag("btn_auth_submit").performScrollTo().performClick()

        waitUntilNodeWithTag("btn_logout")
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("btn_logout"))
        composeRule.onNodeWithTag("btn_logout").assertIsDisplayed().performClick()

        waitUntilNodeWithTag("btn_confirm_logout")
        composeRule.onNodeWithTag("btn_confirm_logout").performClick()

        waitUntilNodeWithTag("btn_open_auth")
        composeRule.onNodeWithTag("btn_open_auth").assertIsDisplayed()
    }

    @Test
    fun appRoot_liveBillingOffersRenderIntroAndStandardDisclosures() {
        if (DistributionInfo.IS_FOSS) return

        val liveContainer =
            AppContainer(
                context = ApplicationProvider.getApplicationContext(),
                useInMemoryDb = true,
                platformOverrides =
                AppPlatformOverrides(
                    entitlementRepository = FakeLiveBillingEntitlementRepository(),
                ),
            )
        try {
            composeRule.setContent {
                AppRoot(container = liveContainer)
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("tab_settings").performClick()
            waitUntilNodeWithTag("btn_open_subscription")
            composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("btn_open_subscription"))
            composeRule.onNodeWithTag("btn_open_subscription").performClick()

            waitUntilNodeWithTag("sub_renewal_disclosure")
            composeRule.onNodeWithTag("sub_renewal_disclosure")
                .performScrollTo()
                .assertTextContains("7-day intro at $0.99", substring = true)

            composeRule.onNodeWithTag("plan_monthly").performScrollTo().performClick()
            composeRule.onNodeWithTag("sub_renewal_disclosure")
                .performScrollTo()
                .assertTextContains("Auto-renews unless canceled anytime in Google Play", substring = true)
        } finally {
            liveContainer.close()
        }
    }

    private fun waitUntilNodeWithTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }
}

private class FakeLiveBillingEntitlementRepository : EntitlementRepository {
    private val _tier = MutableStateFlow(AppTier.FREE)
    private val _source = MutableStateFlow(EntitlementSource.DEFAULT_FREE)
    private val _selectedPlan = MutableStateFlow(BillingPlanOption.YEARLY)
    private val _billingCatalog =
        MutableStateFlow(
            BillingCatalogState(
                isConnected = true,
                offers =
                mapOf(
                    BillingPlanOption.MONTHLY to BillingProductOffer(BillingPlanOption.MONTHLY, "$3.99"),
                    BillingPlanOption.YEARLY to
                        BillingProductOffer(
                            plan = BillingPlanOption.YEARLY,
                            formattedPrice = "$24.99",
                            introFormattedPrice = "$0.99",
                            introPeriodIso = "P1W",
                        ),
                    BillingPlanOption.LIFETIME to BillingProductOffer(BillingPlanOption.LIFETIME, "$49.99"),
                ),
            ),
        )

    override val tier: StateFlow<AppTier> = _tier.asStateFlow()
    override val source: StateFlow<EntitlementSource> = _source.asStateFlow()
    override val selectedPlan: StateFlow<BillingPlanOption> = _selectedPlan.asStateFlow()
    override val billingCatalog: StateFlow<BillingCatalogState> = _billingCatalog.asStateFlow()
    override val isBillingLive: Boolean = true

    override suspend fun setPreviewTier(tier: AppTier) {
        _tier.value = tier
    }

    override suspend fun selectPlan(plan: BillingPlanOption) {
        _selectedPlan.value = plan
    }

    override suspend fun purchaseOrPreviewUpgrade(plan: BillingPlanOption, activity: Activity?): Result<AppTier> {
        _tier.value = AppTier.PRO
        _source.value = EntitlementSource.PLAY_BILLING
        return Result.success(AppTier.PRO)
    }

    override suspend fun restorePurchases(): Result<AppTier> = Result.success(_tier.value)

    override suspend fun refreshEntitlements() = Unit
}
