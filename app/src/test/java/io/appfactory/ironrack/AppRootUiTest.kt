package io.appfactory.ironrack

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.ui.AppRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
        container.restTimerController.skip()
        container.database.close()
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
        waitUntilNodeWithTag("tier_switch_pro")
        composeRule.onNodeWithTag("tier_switch_pro").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodes(hasTestTag("tier_switch_pro") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("tab_progress").performClick()
        waitUntilNodeWithTag("mesocycle_planner_card")
        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("mesocycle_planner_card"))
        composeRule.onNodeWithTag("mesocycle_planner_card").assertIsDisplayed()

        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("btn_run_ai_coach"))
        composeRule.onNodeWithTag("btn_run_ai_coach").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_run_ai_coach").performClick()

        waitUntilNodeWithTag("ai_coach_result")
        composeRule.onNodeWithTag("analytics_screen").performScrollToNode(hasTestTag("ai_coach_result"))
        composeRule.onNodeWithTag("ai_coach_result").assertIsDisplayed()
    }

    private fun waitUntilNodeWithTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitUntilText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
