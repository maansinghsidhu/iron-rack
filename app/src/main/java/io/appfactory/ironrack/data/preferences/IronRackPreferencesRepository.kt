package io.appfactory.ironrack.data.preferences

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.engine.BarbellPlateEngine
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.PlateSpec
import io.appfactory.ironrack.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.ironRackPrefsDataStore by preferencesDataStore(
    name = "ironrack_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)
private val prefsJson = Json { ignoreUnknownKeys = true }

private val KEY_WEIGHT_UNIT = stringPreferencesKey("weight_unit")
private val KEY_ONE_RM_FORMULA = stringPreferencesKey("one_rm_formula")
private val KEY_DEFAULT_REST = intPreferencesKey("default_rest_seconds")
private val KEY_BAR_KG = doublePreferencesKey("bar_weight_kg")
private val KEY_BAR_LB = doublePreferencesKey("bar_weight_lb")
private val KEY_COLLAR_SIDE = doublePreferencesKey("collar_weight_per_side")
private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
private val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
private val KEY_ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
private val KEY_KG_INVENTORY = stringPreferencesKey("kg_plate_inventory")
private val KEY_LB_INVENTORY = stringPreferencesKey("lb_plate_inventory")

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Forged Dark"),
    LIGHT("Chalk Light"),
    ;

    @get:StringRes
    val labelRes: Int
        get() = when (this) {
            SYSTEM -> R.string.theme_system
            DARK -> R.string.theme_dark
            LIGHT -> R.string.theme_light
        }
}

data class IronRackPreferences(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val oneRmFormula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    val defaultRestSeconds: Int = 90,
    val barWeightKg: Double = 20.0,
    val barWeightLb: Double = 45.0,
    val collarWeightPerSide: Double = 0.0,
    val dynamicColor: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val onboardingDismissed: Boolean = false,
    val customKgInventory: List<PlateSpec> = BarbellPlateEngine.standardKgInventory(),
    val customLbInventory: List<PlateSpec> = BarbellPlateEngine.standardLbInventory(),
)

class IronRackPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.ironRackPrefsDataStore)

    val preferences: Flow<IronRackPreferences> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }.map { prefs -> mapPreferences(prefs) }

    suspend fun setWeightUnit(unit: WeightUnit) {
        dataStore.edit { it[KEY_WEIGHT_UNIT] = unit.name }
    }

    suspend fun setOneRmFormula(formula: OneRepMaxFormula) {
        dataStore.edit { it[KEY_ONE_RM_FORMULA] = formula.name }
    }

    suspend fun setDefaultRestSeconds(seconds: Int) {
        dataStore.edit { it[KEY_DEFAULT_REST] = seconds.coerceIn(15, 600) }
    }

    suspend fun setBarWeight(unit: WeightUnit, weight: Double) {
        dataStore.edit {
            if (unit == WeightUnit.KG) {
                it[KEY_BAR_KG] = weight.coerceIn(5.0, 40.0)
            } else {
                it[KEY_BAR_LB] = weight.coerceIn(10.0, 90.0)
            }
        }
    }

    suspend fun setCollarWeightPerSide(weight: Double) {
        dataStore.edit { it[KEY_COLLAR_SIDE] = weight.coerceIn(0.0, 5.0) }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_HAPTICS_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun dismissOnboarding() {
        dataStore.edit { it[KEY_ONBOARDING_DISMISSED] = true }
    }

    suspend fun saveCustomPlateInventory(unit: WeightUnit, inventory: List<PlateSpec>) {
        val encoded = prefsJson.encodeToString(inventory)
        dataStore.edit {
            if (unit == WeightUnit.KG) {
                it[KEY_KG_INVENTORY] = encoded
            } else {
                it[KEY_LB_INVENTORY] = encoded
            }
        }
    }
}

suspend fun IronRackPreferencesRepository.getSnapshot(): IronRackPreferences = preferences.first()

private inline fun <reified T : Enum<T>> parseEnumOrDefault(raw: String?, default: T): T =
    if (raw == null) default else runCatching { enumValueOf<T>(raw) }.getOrDefault(default)

private fun decodeInventory(raw: String?, fallback: List<PlateSpec>): List<PlateSpec> = if (raw == null) {
    fallback
} else {
    runCatching { prefsJson.decodeFromString<List<PlateSpec>>(raw) }.getOrDefault(fallback)
}

private fun mapPreferences(prefs: Preferences): IronRackPreferences = IronRackPreferences(
    weightUnit = parseEnumOrDefault(prefs[KEY_WEIGHT_UNIT], WeightUnit.KG),
    oneRmFormula = parseEnumOrDefault(prefs[KEY_ONE_RM_FORMULA], OneRepMaxFormula.EPLEY),
    defaultRestSeconds = prefs[KEY_DEFAULT_REST] ?: 90,
    barWeightKg = prefs[KEY_BAR_KG] ?: 20.0,
    barWeightLb = prefs[KEY_BAR_LB] ?: 45.0,
    collarWeightPerSide = prefs[KEY_COLLAR_SIDE] ?: 0.0,
    dynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
    hapticsEnabled = prefs[KEY_HAPTICS_ENABLED] ?: true,
    themeMode = parseEnumOrDefault(prefs[KEY_THEME_MODE], AppThemeMode.DARK),
    onboardingDismissed = prefs[KEY_ONBOARDING_DISMISSED] ?: false,
    customKgInventory = decodeInventory(prefs[KEY_KG_INVENTORY], BarbellPlateEngine.standardKgInventory()),
    customLbInventory = decodeInventory(prefs[KEY_LB_INVENTORY], BarbellPlateEngine.standardLbInventory()),
)
