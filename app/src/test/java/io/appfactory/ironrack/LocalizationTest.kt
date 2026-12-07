package io.appfactory.ironrack

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.platform.AppLocaleManager
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class LocalizationTest {
    private lateinit var originalLocale: Locale

    @Before
    fun saveLocale() {
        originalLocale = Locale.getDefault()
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun supportedLocalesContainAllThirteenLanguages() {
        val tags = AppLocaleManager.supportedLocales.map { it.languageTag }
        assertEquals(
            listOf("en", "es", "pt-BR", "fr", "de", "it", "ja", "ko", "zh-CN", "hi", "id", "tr", "ar"),
            tags,
        )
    }

    @Test
    fun normalizeSupportedTagHandlesLegacyIndonesianAndRegionFallbacks() {
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in"))
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in-ID"))
        assertEquals("pt-BR", AppLocaleManager.normalizeSupportedTag("pt"))
        assertEquals("zh-CN", AppLocaleManager.normalizeSupportedTag("zh_Hans_CN"))
        assertEquals("ar", AppLocaleManager.normalizeSupportedTag("ar-SA"))
        assertEquals("", AppLocaleManager.normalizeSupportedTag("xx-UNKNOWN"))
    }

    @Test
    fun arabicLocaleEnablesRtlLayoutDirectionAndLoadsTranslatedStrings() {
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val arContext = AppLocaleManager.createLocalizedContext(appContext, "ar")

        assertEquals(View.LAYOUT_DIRECTION_RTL, arContext.resources.configuration.layoutDirection)
        val enSettings = enContext.getString(R.string.nav_settings)
        val arSettings = arContext.getString(R.string.nav_settings)
        assertTrue(arSettings.isNotBlank())
        assertNotEquals(enSettings, arSettings)
    }

    @Test
    fun allTwelveTargetLocalesResolveCoreStringsWithoutFormatErrors() {
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val enSettings = enContext.getString(R.string.nav_settings)
        val enWorkoutStart = enContext.getString(R.string.workout_start_btn)
        val enSubTitle = enContext.getString(R.string.sub_title)
        val enPplGroup = enContext.getString(R.string.routine_group_ppl)
        val enPending = enContext.getString(R.string.sub_pending_notice)
        val enProUnlocked = enContext.getString(R.string.sub_pro_unlocked)
        for (locale in AppLocaleManager.supportedLocales.filter { it.languageTag != "en" }) {
            val localized = AppLocaleManager.createLocalizedContext(appContext, locale.languageTag)
            val appName = localized.getString(R.string.app_name)
            val settingsTitle = localized.getString(R.string.nav_settings)
            val langTitle = localized.getString(R.string.settings_language_title)
            val workoutStart = localized.getString(R.string.workout_start_btn)
            val subTitle = localized.getString(R.string.sub_title)
            val pplGroup = localized.getString(R.string.routine_group_ppl)
            val recentHeader = localized.getString(R.string.workout_recent_sessions, 3)
            val mesoSub = localized.getString(R.string.analytics_meso_subtitle, "Block", 2, 6)
            val deloadSummary = localized.getString(R.string.coach_summary_deload, "8.5")
            val normalSummary = localized.getString(R.string.coach_summary_normal, "8.0", 5)
            val deloadHeadline = localized.getString(R.string.coach_headline_deload, 78)
            val ctaIntro = localized.getString(R.string.cta_start_intro_7d, "$0.99")
            val introCycle = localized.getString(R.string.plan_intro_then_cycle, "$0.99", "$24.99/yr")
            val introDisclosure = localized.getString(R.string.sub_disclosure_renewal, "$0.99", "$24.99/yr")
            val standardDisclosure = localized.getString(R.string.sub_disclosure_renewal_standard, "$3.99/mo")
            val pendingNotice = localized.getString(R.string.sub_pending_notice)
            val proUnlocked = localized.getString(R.string.sub_pro_unlocked)
            assertFalse("Blank app_name for ${locale.languageTag}", appName.isBlank())
            assertFalse("Blank nav_settings for ${locale.languageTag}", settingsTitle.isBlank())
            assertFalse("Blank settings_language_title for ${locale.languageTag}", langTitle.isBlank())
            assertTrue(
                "Missing count in recentHeader for ${locale.languageTag}: $recentHeader",
                normalizeDigits(recentHeader).contains("3"),
            )
            assertTrue(
                "Missing week in mesoSub for ${locale.languageTag}: $mesoSub",
                normalizeDigits(mesoSub).contains("2") && normalizeDigits(mesoSub).contains("6"),
            )
            assertTrue(
                "Missing RPE in deloadSummary for ${locale.languageTag}: $deloadSummary",
                deloadSummary.contains("8.5"),
            )
            assertTrue(
                "Missing RPE/count in normalSummary for ${locale.languageTag}: $normalSummary",
                normalSummary.contains("8.0") && normalizeDigits(normalSummary).contains("5"),
            )
            assertTrue(
                "Missing fatigue score in deloadHeadline for ${locale.languageTag}: $deloadHeadline",
                normalizeDigits(deloadHeadline).contains("78"),
            )
            assertTrue("Missing intro price in ctaIntro for ${locale.languageTag}", ctaIntro.contains("$0.99"))
            assertTrue(
                "Missing intro/recurring price in introCycle for ${locale.languageTag}",
                introCycle.contains("$0.99") && introCycle.contains("$24.99/yr"),
            )
            assertTrue(
                "Missing renewal disclosure tokens for ${locale.languageTag}: $introDisclosure",
                introDisclosure.contains("$0.99") &&
                    introDisclosure.contains("$24.99/yr") &&
                    introDisclosure.contains("Google Play"),
            )
            assertTrue(
                "Missing standard renewal disclosure tokens for ${locale.languageTag}: $standardDisclosure",
                standardDisclosure.contains("$3.99/mo") && standardDisclosure.contains("Google Play"),
            )
            assertNotEquals("Untranslated sub_pending_notice for ${locale.languageTag}", enPending, pendingNotice)
            assertNotEquals("Untranslated sub_pro_unlocked for ${locale.languageTag}", enProUnlocked, proUnlocked)
            assertNotEquals("Untranslated nav_settings for ${locale.languageTag}", enSettings, settingsTitle)
            assertNotEquals("Untranslated workout_start_btn for ${locale.languageTag}", enWorkoutStart, workoutStart)
            assertNotEquals("Untranslated sub_title for ${locale.languageTag}", enSubTitle, subTitle)
            assertNotEquals("Untranslated routine_group_ppl for ${locale.languageTag}", enPplGroup, pplGroup)
        }
    }

    private fun normalizeDigits(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                in '\u0660'..'\u0669' -> append(('0'.code + (ch.code - '\u0660'.code)).toChar())
                in '\u06F0'..'\u06F9' -> append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
                else -> append(ch)
            }
        }
    }
}
