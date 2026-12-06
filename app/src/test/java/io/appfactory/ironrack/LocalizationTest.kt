package io.appfactory.ironrack

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.platform.AppLocaleManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class LocalizationTest {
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
            assertFalse("Blank app_name for ${locale.languageTag}", appName.isBlank())
            assertFalse("Blank nav_settings for ${locale.languageTag}", settingsTitle.isBlank())
            assertFalse("Blank settings_language_title for ${locale.languageTag}", langTitle.isBlank())
            assertTrue("Missing count in recentHeader for ${locale.languageTag}", recentHeader.contains("3"))
            assertTrue(
                "Missing week in mesoSub for ${locale.languageTag}",
                mesoSub.contains("2") && mesoSub.contains("6"),
            )
            assertNotEquals("Untranslated nav_settings for ${locale.languageTag}", enSettings, settingsTitle)
            assertNotEquals("Untranslated workout_start_btn for ${locale.languageTag}", enWorkoutStart, workoutStart)
            assertNotEquals("Untranslated sub_title for ${locale.languageTag}", enSubTitle, subTitle)
            assertNotEquals("Untranslated routine_group_ppl for ${locale.languageTag}", enPplGroup, pplGroup)
        }
    }
}
