package io.appfactory.ironrack

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import io.appfactory.ironrack.data.local.IronRackDatabase
import io.appfactory.ironrack.data.local.toEntity
import io.appfactory.ironrack.data.repository.IronRackRepository
import io.appfactory.ironrack.data.repository.importJsonBackup
import io.appfactory.ironrack.domain.catalog.ExerciseCatalog
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.engine.EncryptedBackupEngine
import io.appfactory.ironrack.domain.engine.IronRackBackupPayload
import io.appfactory.ironrack.domain.engine.WorkoutExportCodec
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.domain.model.parseLocaleDecimal
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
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
class IronRackP0FixesTest {
    private lateinit var context: Context
    private lateinit var database: IronRackDatabase
    private lateinit var repository: IronRackRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = IronRackDatabase.createInMemory(context)
        repository = IronRackRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun encryptedBackupEngine_exposesMagicPrefixAndTrimsOnDecrypt() {
        assertEquals("IRONRACK_AES256GCM_V1:", EncryptedBackupEngine.MAGIC_PREFIX)
        val plaintext = "{\"schemaVersion\":1,\"exportedAtEpochMs\":1000}"
        val blob = EncryptedBackupEngine.encrypt(plaintext, "strong-pass-42").getOrThrow()
        assertTrue(blob.startsWith(EncryptedBackupEngine.MAGIC_PREFIX))

        val decrypted = EncryptedBackupEngine.decrypt("  $blob\n", "strong-pass-42")
        assertTrue(decrypted.isSuccess)
        assertEquals(plaintext, decrypted.getOrThrow())

        val invalidHeader = EncryptedBackupEngine.decrypt("{\"salt\":\"a\",\"cipher\":\"b\"}", "strong-pass-42")
        assertTrue(invalidHeader.isFailure)
    }

    @Test
    fun workoutExportCodec_rejectsMalformedAndExtremeBoundsPayloads() {
        val now = 1_700_000_000_000L
        val validSet = testSet(id = "set_1", sessionId = "sess_1", weightKg = 100.0, reps = 5, rpe = 8.5)
        val validSession =
            WorkoutSession(
                id = "sess_1",
                title = "Squat Day",
                startedAtEpochMs = now,
                sets = listOf(validSet),
            )

        val badPayloads =
            listOf(
                IronRackBackupPayload(schemaVersion = 99, exportedAtEpochMs = now),
                IronRackBackupPayload(
                    exportedAtEpochMs = now,
                    sessions = listOf(validSession.copy(sets = listOf(validSet.copy(sessionId = "other_sess")))),
                ),
                IronRackBackupPayload(
                    exportedAtEpochMs = now,
                    sessions = listOf(validSession.copy(sets = listOf(validSet.copy(weightKg = 99_999.0)))),
                ),
                IronRackBackupPayload(
                    exportedAtEpochMs = now,
                    sessions = listOf(validSession.copy(sets = listOf(validSet.copy(reps = -3)))),
                ),
                IronRackBackupPayload(
                    exportedAtEpochMs = now,
                    sessions = listOf(validSession.copy(title = "A".repeat(250))),
                ),
                IronRackBackupPayload(
                    exportedAtEpochMs = now,
                    sessions = listOf(validSession.copy(sets = listOf(validSet.copy(rpe = 11.5)))),
                ),
            )
        badPayloads.forEach { payload ->
            assertTrue(WorkoutExportCodec.decodeJson(WorkoutExportCodec.encodeJson(payload)).isFailure)
        }
    }

    @Test
    fun ironRackRepository_importJsonBackup_deduplicatesBuiltInIdsAndPreservesIntegrity() = runBlocking {
        val now = 1_700_000_000_000L
        val collidingEx = testExercise(id = "barbell_bench_press", name = "Shadow Bench")
        val validEx = testExercise(id = "custom_belt_squat", name = "Pit Shark Belt Squat")
        val builtInRoutineId = StarterPrograms.builtInRoutines.first().id
        val collidingRoutine = testRoutine(id = builtInRoutineId, name = "Shadow Routine")
        val validRoutine = testRoutine(id = "custom_routine_unique", name = "My Custom Split")
        val payload =
            IronRackBackupPayload(
                exportedAtEpochMs = now,
                customExercises = listOf(collidingEx, validEx),
                customRoutines = listOf(collidingRoutine, validRoutine),
                sessions =
                listOf(
                    WorkoutSession(
                        id = "imported_sess_1",
                        title = "Imported Heavy Session",
                        startedAtEpochMs = now,
                        sets = listOf(testSet("imp_set_1", "imported_sess_1", 102.5, 5, 8.0)),
                    ),
                ),
            )

        val res = repository.importJsonBackup(WorkoutExportCodec.encodeJson(payload))
        assertTrue(res.isSuccess)
        assertEquals(1, res.getOrThrow())

        database.customExerciseDao().upsert(collidingEx.toEntity())
        database.customRoutineDao().upsert(collidingRoutine.toEntity())

        val exercises = repository.allExercises.first()
        assertEquals(exercises.map { it.id }.distinct().size, exercises.size)
        assertFalse(exercises.first { it.id == "barbell_bench_press" }.isCustom)
        assertTrue(exercises.any { it.id == "custom_belt_squat" })
        assertEquals(ExerciseCatalog.builtInExercises.size + 1, exercises.size)

        val routines = repository.allRoutines.first()
        assertEquals(routines.map { it.id }.distinct().size, routines.size)
        assertTrue(routines.first { it.id == builtInRoutineId }.isBuiltIn)
        assertTrue(routines.any { it.id == "custom_routine_unique" })
    }

    @Test
    fun parseLocaleDecimal_parsesCommaAndDotAndRejectsInvalid() {
        assertEquals(102.5, parseLocaleDecimal("102.5")!!, 0.0001)
        assertEquals(102.5, parseLocaleDecimal("102,5")!!, 0.0001)
        assertEquals(45.25, parseLocaleDecimal("  45,25 ")!!, 0.0001)
        assertNull(parseLocaleDecimal(""))
        assertNull(parseLocaleDecimal("   "))
        assertNull(parseLocaleDecimal("abc"))
        assertNull(parseLocaleDecimal("NaN"))
        assertNull(parseLocaleDecimal("Infinity"))
    }

    @Test
    fun workoutSetVolumeKg_guardsNonFiniteAndOverflow() {
        val base = testSet(id = "s", sessionId = "sess", weightKg = 100.0, reps = 5, rpe = null)
        assertEquals(500.0, base.volumeKg, 0.01)
        assertEquals(0.0, base.copy(weightKg = Double.POSITIVE_INFINITY).volumeKg, 0.0)
        assertEquals(0.0, base.copy(weightKg = Double.NaN).volumeKg, 0.0)
        assertEquals(0.0, base.copy(weightKg = Double.MAX_VALUE, reps = 2).volumeKg, 0.0)
    }

    @Test
    fun ironRackViewModel_persistsActiveDraftAcrossSavedStateHandleAndPreservesOnLaunch() {
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val prefsDir = Files.createTempDirectory("ir-p0-prefs").toFile()
        val entDir = Files.createTempDirectory("ir-p0-ent").toFile()
        val prefsDs = PreferenceDataStoreFactory.create(scope = testScope) { File(prefsDir, "prefs.preferences_pb") }
        val entDs = PreferenceDataStoreFactory.create(scope = testScope) { File(entDir, "entitlements.preferences_pb") }
        val container =
            AppContainer(
                context = context,
                useInMemoryDb = true,
                prefsDataStore = prefsDs,
                entitlementDataStore = entDs,
                platformOverrides =
                AppPlatformOverrides(
                    accountAuthRepository = FakeAccountAuthRepository(),
                    cloudSyncRepository = FakeCloudSyncRepository(),
                ),
            )
        try {
            val savedStateHandle = SavedStateHandle()
            val vm1 = IronRackViewModel(context, container, savedStateHandle)
            vm1.onAction(IronRackAction.StartEmptyWorkout(title = "Saved Squat Block"))
            ShadowLooper.idleMainLooper()

            val originalSessionId = vm1.uiState.value.activeWorkout?.sessionId
            assertNotNull(originalSessionId)

            val vm2 = IronRackViewModel(context, container, savedStateHandle)
            assertEquals(originalSessionId, vm2.uiState.value.activeWorkout?.sessionId)
            assertEquals("Saved Squat Block", vm2.uiState.value.activeWorkout?.title)

            vm2.onAction(IronRackAction.StartEmptyWorkout(preserveExisting = true))
            assertEquals(originalSessionId, vm2.uiState.value.activeWorkout?.sessionId)
        } finally {
            container.close()
            testScope.cancel()
            prefsDir.deleteRecursively()
            entDir.deleteRecursively()
        }
    }
}

private fun testSet(id: String, sessionId: String, weightKg: Double, reps: Int, rpe: Double?): WorkoutSet = WorkoutSet(
    id = id,
    sessionId = sessionId,
    exerciseId = "barbell_back_squat",
    exerciseName = "Barbell Back Squat",
    setNumber = 1,
    weightKg = weightKg,
    reps = reps,
    rpe = rpe,
)

private fun testExercise(id: String, name: String): Exercise = Exercise(
    id = id,
    name = name,
    primaryMuscle = MuscleGroup.CHEST,
    equipment = EquipmentType.BARBELL,
    isCustom = true,
)

private fun testRoutine(id: String, name: String): RoutineTemplate = RoutineTemplate(
    id = id,
    name = name,
    programGroup = "Custom",
    description = "Test routine",
    exerciseIds = listOf("barbell_bench_press"),
)
