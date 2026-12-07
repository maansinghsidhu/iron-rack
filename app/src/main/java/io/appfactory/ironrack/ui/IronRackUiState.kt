package io.appfactory.ironrack.ui

import android.app.Activity
import android.net.Uri
import androidx.annotation.StringRes
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.preferences.AppThemeMode
import io.appfactory.ironrack.data.preferences.IronRackPreferences
import io.appfactory.ironrack.domain.engine.BarbellPlateEngine
import io.appfactory.ironrack.domain.engine.ExerciseProgressPoint
import io.appfactory.ironrack.domain.engine.ProgressiveOverloadEngine
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.BarbellConfig
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MesocycleWeekTarget
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.PlateLoadSolution
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.WarmUpStep
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.platform.AccountState
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.BillingCatalogState
import io.appfactory.ironrack.platform.BillingPlanOption
import io.appfactory.ironrack.platform.CloudSyncState
import io.appfactory.ironrack.platform.DeleteAccountOutcome
import io.appfactory.ironrack.platform.EntitlementSource
import io.appfactory.ironrack.platform.RestTimerState
import kotlinx.serialization.Serializable

enum class IronRackTab(val label: String, val testTag: String) {
    WORKOUT("Lift", "tab_workout"),
    PLATES("Plates", "tab_plates"),
    LIBRARY("Library", "tab_library"),
    PROGRESS("Progress", "tab_progress"),
    SETTINGS("Settings", "tab_settings"),
    ;

    @get:StringRes
    val labelRes: Int
        get() = when (this) {
            WORKOUT -> R.string.nav_workout
            PLATES -> R.string.nav_plates
            LIBRARY -> R.string.nav_library
            PROGRESS -> R.string.nav_progress
            SETTINGS -> R.string.nav_settings
        }
}

enum class IronRackOverlay {
    NONE,
    AUTH,
    SUBSCRIPTION,
}

enum class ExportKind(val fileName: String, val mimeType: String) {
    JSON("ironrack-backup.json", "application/json"),
    CSV("ironrack-history.csv", "text/csv"),
    ENCRYPTED("ironrack-encrypted-backup.irbak", "text/plain"),
}

@Serializable
data class ActiveWorkoutDraft(
    val sessionId: String,
    val title: String,
    val routineId: String? = null,
    val startedAtEpochMs: Long,
    val notes: String = "",
    val sets: List<WorkoutSet> = emptyList(),
)

data class IronRackUiState(
    val selectedTab: IronRackTab = IronRackTab.WORKOUT,
    val activeOverlay: IronRackOverlay = IronRackOverlay.NONE,
    val preferences: IronRackPreferences = IronRackPreferences(),
    val tier: AppTier = AppTier.FREE,
    val entitlementSource: EntitlementSource = EntitlementSource.DEFAULT_FREE,
    val selectedBillingPlan: BillingPlanOption = BillingPlanOption.YEARLY,
    val billingCatalog: BillingCatalogState = BillingCatalogState(),
    val isBillingLive: Boolean = false,
    val accountState: AccountState = AccountState.SignedOut,
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val authBusy: Boolean = false,
    val authError: String? = null,
    val deleteReauthPrompt: DeleteAccountOutcome.RequiresRecentLogin? = null,
    val exercises: List<Exercise> = emptyList(),
    val routines: List<RoutineTemplate> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val activeWorkout: ActiveWorkoutDraft? = null,
    val restTimer: RestTimerState = RestTimerState(),
    val plateTargetWeight: Double = 100.0,
    val selectedAnalyticsExerciseId: String = "barbell_back_squat",
    val activeMesocycle: MesocyclePlan? = null,
    val aiCoachRecommendation: AiCoachRecommendation? = null,
    val isAiCoachLoading: Boolean = false,
    val lastExportPreview: String? = null,
    val lastExportKind: ExportKind? = null,
    val importDraftText: String = "",
    val importReadError: String? = null,
    val statusMessage: String? = null,
) {
    val isPro: Boolean get() = tier == AppTier.PRO

    val weeklyTonnageKg: Double
        get() = ProgressiveOverloadEngine.weeklyTonnageKg(sessions, System.currentTimeMillis())

    val totalPrCount: Int
        get() = sessions.sumOf { it.prCount }

    val barbellConfig: BarbellConfig
        get() {
            val unit = preferences.weightUnit
            val inv =
                if (isPro) {
                    if (unit == WeightUnit.KG) preferences.customKgInventory else preferences.customLbInventory
                } else {
                    if (unit == WeightUnit.KG) {
                        BarbellPlateEngine.standardKgInventory()
                    } else {
                        BarbellPlateEngine.standardLbInventory()
                    }
                }
            return BarbellConfig(
                barWeight = if (unit == WeightUnit.KG) preferences.barWeightKg else preferences.barWeightLb,
                collarWeightPerSide = preferences.collarWeightPerSide,
                unit = unit,
                inventory = inv,
            )
        }

    val plateSolution: PlateLoadSolution
        get() = BarbellPlateEngine.calculateLoad(plateTargetWeight, barbellConfig)

    val warmUpRamp: List<WarmUpStep>
        get() = BarbellPlateEngine.generateWarmUpRamp(plateTargetWeight, barbellConfig)

    val selectedExerciseHistory: List<ExerciseProgressPoint>
        get() =
            ProgressiveOverloadEngine.buildExerciseHistory(
                exerciseId = selectedAnalyticsExerciseId,
                sessions = sessions,
                formula = preferences.oneRmFormula,
            )

    val mesocycleSchedule: List<MesocycleWeekTarget>
        get() = activeMesocycle?.let { ProgressiveOverloadEngine.buildMesocycleSchedule(it) }.orEmpty()

    val symmetryReport: SymmetryReport
        get() =
            ProgressiveOverloadEngine.computeWeeklySymmetry(
                sessions = sessions,
                exercisesById = exercises.associateBy { it.id },
                nowEpochMs = System.currentTimeMillis(),
            )
}

sealed interface IronRackAction {
    data class SelectTab(val tab: IronRackTab) : IronRackAction

    data class OpenOverlay(val overlay: IronRackOverlay) : IronRackAction

    data object CloseOverlay : IronRackAction

    data object DismissOnboarding : IronRackAction

    data object LoadSampleData : IronRackAction

    data class StartEmptyWorkout(val title: String = "Freestyle Iron Session", val preserveExisting: Boolean = false) :
        IronRackAction

    data class StartRoutineWorkout(val routine: RoutineTemplate) : IronRackAction

    data class AddExerciseToWorkout(val exercise: Exercise) : IronRackAction

    data class AddSetToExercise(val exerciseId: String, val exerciseName: String) : IronRackAction

    data class UpdateSet(
        val setId: String,
        val weightInUnit: Double,
        val reps: Int,
        val rpe: Double?,
        val setType: SetType,
        val supersetGroup: String?,
    ) : IronRackAction

    data class ToggleSetCompleted(val setId: String) : IronRackAction

    data class RemoveSet(val setId: String) : IronRackAction

    data class UpdateWorkoutNotes(val notes: String) : IronRackAction

    data object FinishActiveWorkout : IronRackAction

    data object DiscardActiveWorkout : IronRackAction

    data class DeleteSession(val sessionId: String) : IronRackAction

    data class StartRestTimer(val seconds: Int, val label: String = "Rest Timer") : IronRackAction

    data object AddRest30s : IronRackAction

    data object SkipRestTimer : IronRackAction

    data class SetPlateTargetWeight(val weight: Double) : IronRackAction

    data class StepPlateTargetWeight(val delta: Double) : IronRackAction

    data class SetWeightUnit(val unit: WeightUnit) : IronRackAction

    data class SetBarWeight(val weight: Double) : IronRackAction

    data class SetCollarWeight(val weightPerSide: Double) : IronRackAction

    data class AdjustPlateInventoryPairs(val plateWeight: Double, val delta: Int) : IronRackAction

    data class AddCustomExercise(
        val name: String,
        val primaryMuscle: MuscleGroup,
        val equipment: EquipmentType,
        val cues: String,
    ) : IronRackAction

    data class AddCustomRoutine(
        val name: String,
        val description: String,
        val exerciseIds: List<String>,
        val defaultSets: Int,
        val defaultReps: Int,
    ) : IronRackAction

    data class SelectAnalyticsExercise(val exerciseId: String) : IronRackAction

    data class SaveMesocycle(val name: String, val weeksCount: Int, val currentWeek: Int, val incrementKg: Double) :
        IronRackAction

    data object AdvanceMesocycleWeek : IronRackAction

    data object RunAiMesocycleCoach : IronRackAction

    data object ExportPdfReport : IronRackAction

    data object SharePdfReport : IronRackAction

    data object ExportJsonBackup : IronRackAction

    data class ImportJsonBackup(val rawJson: String) : IronRackAction

    data object ExportCsvHistory : IronRackAction

    data class ExportEncryptedBackup(val passphrase: String) : IronRackAction

    data class ImportEncryptedBackup(val blob: String, val passphrase: String) : IronRackAction

    data class LoadBackupFileFromUri(val uri: Uri) : IronRackAction

    data class UpdateImportDraftText(val text: String) : IronRackAction

    data object ClearImportDraft : IronRackAction

    data object ShareLastExport : IronRackAction

    data object ClearExportCache : IronRackAction

    data class SetTier(val tier: AppTier) : IronRackAction

    data class SelectBillingPlan(val plan: BillingPlanOption) : IronRackAction

    data class PurchasePlan(val plan: BillingPlanOption, val activity: Activity?) : IronRackAction

    data object RestorePurchases : IronRackAction

    data class SetOneRmFormula(val formula: OneRepMaxFormula) : IronRackAction

    data class SetDefaultRestSeconds(val seconds: Int) : IronRackAction

    data class SetThemeMode(val mode: AppThemeMode) : IronRackAction

    data class SetDynamicColor(val enabled: Boolean) : IronRackAction

    data class SetHapticsEnabled(val enabled: Boolean) : IronRackAction

    data class SignInAccount(val activity: Activity?) : IronRackAction

    data class SignInWithEmail(val email: String, val password: String) : IronRackAction

    data class SignUpWithEmail(val displayName: String, val email: String, val password: String) : IronRackAction

    data class SendPasswordReset(val email: String) : IronRackAction

    data object ClearAuthError : IronRackAction

    data object SyncCloudNow : IronRackAction

    data object RestoreFromCloud : IronRackAction

    data object SignOutAccount : IronRackAction

    data object RequestDeleteAccount : IronRackAction

    data class ReauthenticateAndDeleteGoogle(val activity: Activity?) : IronRackAction

    data class ReauthenticateAndDeletePassword(val password: String) : IronRackAction

    data object DismissDeleteReauth : IronRackAction

    data object ClearStatusMessage : IronRackAction
}
