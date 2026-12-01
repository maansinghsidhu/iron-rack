package io.appfactory.ironrack

import io.appfactory.ironrack.domain.catalog.ExerciseCatalog
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.engine.BarbellPlateEngine
import io.appfactory.ironrack.domain.engine.EncryptedBackupEngine
import io.appfactory.ironrack.domain.engine.HeuristicMesocycleCoachEngine
import io.appfactory.ironrack.domain.engine.IronRackBackupPayload
import io.appfactory.ironrack.domain.engine.OneRepMaxEngine
import io.appfactory.ironrack.domain.engine.ProgressiveOverloadEngine
import io.appfactory.ironrack.domain.engine.WorkoutExportCodec
import io.appfactory.ironrack.domain.model.BarbellConfig
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.PlateSpec
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IronRackDomainEngineTest {
    @Test
    fun oneRepMaxEngine_calculatesEpleyBrzyckiLombardiAndSingleRep() {
        assertEquals(133.3, OneRepMaxEngine.estimate(100.0, 10, OneRepMaxFormula.EPLEY), 0.01)
        assertEquals(112.5, OneRepMaxEngine.estimate(100.0, 5, OneRepMaxFormula.BRZYCKI), 0.01)
        assertEquals(125.9, OneRepMaxEngine.estimate(100.0, 10, OneRepMaxFormula.LOMBARDI), 0.01)

        assertEquals(142.5, OneRepMaxEngine.estimate(142.5, 1, OneRepMaxFormula.EPLEY), 0.01)
        assertEquals(142.5, OneRepMaxEngine.estimate(142.5, 1, OneRepMaxFormula.BRZYCKI), 0.01)
        assertEquals(142.5, OneRepMaxEngine.estimate(142.5, 1, OneRepMaxFormula.LOMBARDI), 0.01)

        val all = OneRepMaxEngine.estimateAll(100.0, 5)
        assertEquals(116.7, all.epley, 0.01)
        assertEquals(112.5, all.brzycki, 0.01)
        assertEquals(117.5, all.lombardi, 0.01)
        assertEquals(80.0, OneRepMaxEngine.workingWeightForPercent(100.0, 80), 0.01)
    }

    @Test
    fun oneRepMaxEngine_handlesZeroNegativeAndNonFiniteGuards() {
        assertEquals(0.0, OneRepMaxEngine.estimate(0.0, 5), 0.0)
        assertEquals(0.0, OneRepMaxEngine.estimate(-80.0, 5), 0.0)
        assertEquals(0.0, OneRepMaxEngine.estimate(100.0, 0), 0.0)
        assertEquals(0.0, OneRepMaxEngine.estimate(100.0, -3), 0.0)
        assertEquals(0.0, OneRepMaxEngine.estimate(Double.NaN, 5), 0.0)
        assertEquals(0.0, OneRepMaxEngine.estimate(Double.POSITIVE_INFINITY, 5), 0.0)
        assertEquals(0.0, OneRepMaxEngine.workingWeightForPercent(Double.NaN, 75), 0.0)
        assertEquals(0.0, OneRepMaxEngine.workingWeightForPercent(100.0, 0), 0.0)
    }

    @Test
    fun barbellPlateEngine_calculatesStandardKgAndLbLoads() {
        val kgSolution =
            BarbellPlateEngine.calculateLoad(
                targetWeight = 100.0,
                config = BarbellPlateEngine.defaultConfig(WeightUnit.KG),
            )
        assertEquals(100.0, kgSolution.achievedWeight, 0.01)
        assertEquals(0.0, kgSolution.remainder, 0.01)
        assertEquals(listOf(25.0, 15.0), kgSolution.perSidePlates.map { it.weight })

        val lbSolution =
            BarbellPlateEngine.calculateLoad(
                targetWeight = 225.0,
                config = BarbellPlateEngine.defaultConfig(WeightUnit.LB),
            )
        assertEquals(225.0, lbSolution.achievedWeight, 0.01)
        assertEquals(0.0, lbSolution.remainder, 0.01)
        assertEquals(listOf(45.0, 45.0), lbSolution.perSidePlates.map { it.weight })
    }

    @Test
    fun barbellPlateEngine_handlesEmptyBarAndCollarWeights() {
        val kgConfig = BarbellPlateEngine.defaultConfig(WeightUnit.KG)
        val exactBar = BarbellPlateEngine.calculateLoad(20.0, kgConfig)
        assertEquals(20.0, exactBar.achievedWeight, 0.01)
        assertEquals(0.0, exactBar.remainder, 0.01)
        assertTrue(exactBar.perSidePlates.isEmpty())

        val belowBar = BarbellPlateEngine.calculateLoad(15.0, kgConfig)
        assertEquals(20.0, belowBar.achievedWeight, 0.01)
        assertEquals(-5.0, belowBar.remainder, 0.01)
        assertTrue(belowBar.perSidePlates.isEmpty())

        val collarConfig =
            kgConfig.copy(collarWeightPerSide = 2.5)
        val collared = BarbellPlateEngine.calculateLoad(100.0, collarConfig)
        assertEquals(5.0, collared.collarsTotal, 0.01)
        assertEquals(100.0, collared.achievedWeight, 0.01)
        assertEquals(0.0, collared.remainder, 0.01)
        assertEquals(listOf(25.0, 10.0, 2.5), collared.perSidePlates.map { it.weight })
    }

    @Test
    fun barbellPlateEngine_respectsRestrictedProPlateInventory() {
        val restrictedInventory =
            listOf(
                PlateSpec(25.0, WeightUnit.KG, 0xFFDC2626, 1.0f, 1.0f, availablePairs = 0),
                PlateSpec(20.0, WeightUnit.KG, 0xFF2563EB, 1.0f, 0.88f, availablePairs = 2),
                PlateSpec(5.0, WeightUnit.KG, 0xFFE5E7EB, 0.64f, 0.62f, availablePairs = 1),
            )
        val config =
            BarbellConfig(
                barWeight = 20.0,
                collarWeightPerSide = 0.0,
                unit = WeightUnit.KG,
                inventory = restrictedInventory,
            )

        val fallbackLoad = BarbellPlateEngine.calculateLoad(100.0, config)
        assertEquals(100.0, fallbackLoad.achievedWeight, 0.01)
        assertEquals(0.0, fallbackLoad.remainder, 0.01)
        assertEquals(listOf(20.0, 20.0), fallbackLoad.perSidePlates.map { it.weight })

        val cappedLoad = BarbellPlateEngine.calculateLoad(140.0, config)
        assertEquals(110.0, cappedLoad.achievedWeight, 0.01)
        assertEquals(30.0, cappedLoad.remainder, 0.01)
        assertEquals(listOf(20.0, 20.0, 5.0), cappedLoad.perSidePlates.map { it.weight })
    }

    @Test
    fun barbellPlateEngine_generatesFiveStepWarmUpRamp() {
        val ramp =
            BarbellPlateEngine.generateWarmUpRamp(
                workingWeight = 100.0,
                config = BarbellPlateEngine.defaultConfig(WeightUnit.KG),
            )

        assertEquals(5, ramp.size)
        assertEquals(listOf(40, 60, 75, 85, 100), ramp.map { it.percentOfWorking })
        assertEquals(listOf(40.0, 60.0, 75.0, 85.0, 100.0), ramp.map { it.targetWeight })
        assertEquals(
            listOf(25.0, 15.0),
            ramp
                .last()
                .solution.perSidePlates
                .map { it.weight },
        )
    }

    @Test
    fun progressiveOverloadEngine_evaluatesPrAndIgnoresWarmups() {
        val prior =
            listOf(
                makeSet("s1", "sess1", "barbell_back_squat", 100.0, 5, 8.0),
            )
        val firstEverPr =
            ProgressiveOverloadEngine.evaluatePr(
                candidate = makeSet("s0", "sess0", "barbell_back_squat", 80.0, 5, 7.0),
                historicalSetsForExercise = emptyList(),
            )
        assertTrue(firstEverPr.isAnyPr)
        assertTrue(firstEverPr.isWeightPr)

        val heavierPr =
            ProgressiveOverloadEngine.evaluatePr(
                candidate = makeSet("s2", "sess2", "barbell_back_squat", 105.0, 5, 8.5),
                historicalSetsForExercise = prior,
            )
        assertTrue(heavierPr.isWeightPr)
        assertTrue(heavierPr.isOneRmPr)
        assertTrue(heavierPr.isVolumePr)

        val nonPr =
            ProgressiveOverloadEngine.evaluatePr(
                candidate = makeSet("s3", "sess2", "barbell_back_squat", 90.0, 5, 7.0),
                historicalSetsForExercise = prior,
            )
        assertFalse(nonPr.isAnyPr)

        val warmupPr =
            ProgressiveOverloadEngine.evaluatePr(
                candidate = makeSet("s4", "sess2", "barbell_back_squat", 150.0, 5, 7.0, SetType.WARMUP),
                historicalSetsForExercise = prior,
            )
        assertFalse(warmupPr.isAnyPr)
    }

    @Test
    fun progressiveOverloadEngine_buildsSortedHistoryAndWeeklyTonnage() {
        val now = 1_700_000_000_000L
        val dayMs = 86_400_000L
        val oldSession =
            WorkoutSession(
                id = "old",
                title = "Old Squat",
                startedAtEpochMs = now - 10L * dayMs,
                sets = listOf(makeSet("o1", "old", "barbell_back_squat", 100.0, 5, 8.0)),
            )
        val recentSession =
            WorkoutSession(
                id = "recent",
                title = "Recent Squat",
                startedAtEpochMs = now - 2L * dayMs,
                sets =
                    listOf(
                        makeSet("rw", "recent", "barbell_back_squat", 60.0, 5, 5.0, SetType.WARMUP),
                        makeSet("r1", "recent", "barbell_back_squat", 110.0, 5, 8.5),
                        makeSet("r2", "recent", "barbell_bench_press", 80.0, 8, 8.0),
                    ),
            )

        val history =
            ProgressiveOverloadEngine.buildExerciseHistory(
                exerciseId = "barbell_back_squat",
                sessions = listOf(recentSession, oldSession),
                formula = OneRepMaxFormula.EPLEY,
            )
        assertEquals(2, history.size)
        assertEquals(oldSession.startedAtEpochMs, history[0].epochMs)
        assertEquals(100.0, history[0].topWeightKg, 0.01)
        assertEquals(recentSession.startedAtEpochMs, history[1].epochMs)
        assertEquals(110.0, history[1].topWeightKg, 0.01)
        assertEquals(550.0, history[1].sessionVolumeKg, 0.01)

        val tonnage = ProgressiveOverloadEngine.weeklyTonnageKg(listOf(oldSession, recentSession), now)
        assertEquals(110.0 * 5 + 80.0 * 8, tonnage, 0.01)
    }

    @Test
    fun progressiveOverloadEngine_buildsMesocycleScheduleWithDeloadWeek() {
        val plan =
            MesocyclePlan(
                id = "meso_6",
                name = "6-Week Block",
                focusGoal = "Strength",
                weeksCount = 6,
                currentWeek = 2,
                progressionIncrementKg = 2.5,
                deloadWeekNumber = 6,
                targetRpeStart = 7.0,
                targetRpeEnd = 9.0,
            )

        val schedule = ProgressiveOverloadEngine.buildMesocycleSchedule(plan)
        assertEquals(6, schedule.size)
        assertTrue(schedule.dropLast(1).none { it.isDeload })

        val deload = schedule.last()
        assertEquals(6, deload.weekNumber)
        assertTrue(deload.isDeload)
        assertEquals(65, deload.intensityPercent)
        assertEquals(0.55, deload.volumeMultiplier, 0.01)
        assertEquals(6.0, deload.targetRpe, 0.01)
        assertTrue(schedule[4].intensityPercent > schedule[0].intensityPercent)
    }

    @Test
    fun progressiveOverloadEngine_computesWeeklySymmetryReport() {
        val now = 1_700_000_000_000L
        val emptyReport =
            ProgressiveOverloadEngine.computeWeeklySymmetry(
                sessions = emptyList(),
                exercisesById = ExerciseCatalog.exercisesById,
                nowEpochMs = now,
            )
        assertEquals(0, emptyReport.balanceScore)
        assertEquals(0, emptyReport.pushSets)

        val session =
            WorkoutSession(
                id = "sym_1",
                title = "Full Body",
                startedAtEpochMs = now - 86_400_000L,
                sets =
                    (1..6).map { makeSet("b$it", "sym_1", "barbell_bench_press", 80.0, 8, 8.0) } +
                        (1..6).map { makeSet("r$it", "sym_1", "barbell_row", 80.0, 8, 8.0) } +
                        (1..5).map { makeSet("q$it", "sym_1", "barbell_back_squat", 110.0, 5, 8.0) },
            )
        val report =
            ProgressiveOverloadEngine.computeWeeklySymmetry(
                sessions = listOf(session),
                exercisesById = ExerciseCatalog.exercisesById,
                nowEpochMs = now,
            )
        assertEquals(6, report.pushSets)
        assertEquals(6, report.pullSets)
        assertEquals(5, report.lowerSets)
        assertEquals(1.0, report.pushPullRatio, 0.01)
        assertTrue(report.balanceScore > 0)
    }

    @Test
    fun workoutExportCodec_roundTripsJsonBackup() {
        val now = 1_700_000_000_000L
        val payload =
            IronRackBackupPayload(
                exportedAtEpochMs = now,
                customExercises =
                    listOf(
                        Exercise(
                            id = "custom_1",
                            name = "Belt Squat",
                            primaryMuscle = MuscleGroup.QUADS,
                            equipment = EquipmentType.MACHINE,
                            isCustom = true,
                        ),
                    ),
                customRoutines =
                    listOf(
                        RoutineTemplate(
                            id = "custom_routine_1",
                            name = "Weekend Pump",
                            programGroup = "Custom",
                            description = "Upper pump",
                            exerciseIds = listOf("barbell_bench_press"),
                        ),
                    ),
                sessions = StarterPrograms.buildSampleSessions(now),
                activeMesocycle = StarterPrograms.defaultMesocycle(now),
            )

        val encoded = WorkoutExportCodec.encodeJson(payload)
        val decoded = WorkoutExportCodec.decodeJson(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(payload, decoded.getOrThrow())
        assertTrue(WorkoutExportCodec.decodeJson("   ").isFailure)
        assertTrue(WorkoutExportCodec.decodeJson("{not-json").isFailure)
    }

    @Test
    fun workoutExportCodec_roundTripsCsvWithEscaping() {
        val now = 1_700_000_000_000L
        val session =
            WorkoutSession(
                id = "csv_sess_1",
                title = "Push, Heavy \"A\"",
                startedAtEpochMs = now,
                completedAtEpochMs = now,
                sets =
                    listOf(
                        makeSet(
                            id = "s1",
                            sessionId = "csv_sess_1",
                            exerciseId = "barbell_bench_press",
                            weightKg = 100.0,
                            reps = 5,
                            rpe = 8.5,
                            isPr = true,
                            exerciseName = "Barbell Bench Press",
                        ),
                        makeSet(
                            id = "s2",
                            sessionId = "csv_sess_1",
                            exerciseId = "overhead_press",
                            weightKg = 60.0,
                            reps = 8,
                            rpe = 8.0,
                            exerciseName = "Barbell Overhead Press",
                        ),
                    ),
            )

        val csv = WorkoutExportCodec.exportCsv(listOf(session))
        val imported = WorkoutExportCodec.importCsv(csv)
        assertTrue(imported.isSuccess)
        val restored = imported.getOrThrow()
        assertEquals(1, restored.size)
        assertEquals("Push, Heavy \"A\"", restored[0].title)
        assertEquals(2, restored[0].sets.size)
        assertEquals(100.0, restored[0].sets[0].weightKg, 0.01)
        assertTrue(restored[0].sets[0].isPr)
    }

    @Test
    fun encryptedBackupEngine_roundTripsAesGcmAndRejectsWrongPassphrase() {
        val plaintext = "{\"schemaVersion\":1,\"sessions\":[]}"
        val passphrase = "ironrack-vault-pass"

        val encrypted = EncryptedBackupEngine.encrypt(plaintext, passphrase)
        assertTrue(encrypted.isSuccess)
        val blob = encrypted.getOrThrow()
        assertTrue(blob.startsWith("IRONRACK_AES256GCM_V1:"))

        val decrypted = EncryptedBackupEngine.decrypt(blob, passphrase)
        assertTrue(decrypted.isSuccess)
        assertEquals(plaintext, decrypted.getOrThrow())

        val wrongPass = EncryptedBackupEngine.decrypt(blob, "wrong-passphrase")
        assertTrue(wrongPass.isFailure)

        val tooShort = EncryptedBackupEngine.encrypt(plaintext, "12345")
        assertTrue(tooShort.isFailure)
    }

    @Test
    fun heuristicMesocycleCoachEngine_returnsBaselineWhenEmptyAndDeloadOnHighRpe() {
        val baseline =
            HeuristicMesocycleCoachEngine.analyze(
                sessions = emptyList(),
                exercisesById = ExerciseCatalog.exercisesById,
                mesocycle = null,
                unit = WeightUnit.KG,
            )
        assertEquals("Baseline Calibration Week", baseline.headline)
        assertFalse(baseline.deloadRecommended)
        assertEquals(15, baseline.fatigueScore)
        assertTrue(baseline.progressionTargets.isNotEmpty())

        val now = 1_700_000_000_000L
        val highRpeSessions =
            (1..4).map { idx ->
                WorkoutSession(
                    id = "heavy_$idx",
                    title = "Heavy Block $idx",
                    startedAtEpochMs = now - idx * 86_400_000L,
                    sets =
                        listOf(
                            makeSet("h_${idx}_1", "heavy_$idx", "barbell_back_squat", 140.0, 5, 9.5),
                            makeSet("h_${idx}_2", "heavy_$idx", "barbell_bench_press", 105.0, 5, 9.5),
                        ),
                )
            }
        val highRpeRec =
            HeuristicMesocycleCoachEngine.analyze(
                sessions = highRpeSessions,
                exercisesById = ExerciseCatalog.exercisesById,
                mesocycle = StarterPrograms.defaultMesocycle(now),
                unit = WeightUnit.KG,
                nowEpochMs = now,
            )
        assertTrue(highRpeRec.deloadRecommended)
        assertTrue(highRpeRec.fatigueScore >= 78)
        assertTrue(highRpeRec.headline.contains("Deload Recommended"))
    }

    @Test
    fun catalogAndStarterPrograms_haveExpectedCountsAndValidReferences() {
        val exercises = ExerciseCatalog.builtInExercises
        assertTrue(exercises.size >= 120)
        assertEquals(exercises.size, exercises.map { it.id }.distinct().size)

        val routines = StarterPrograms.builtInRoutines
        assertEquals(6, routines.size)
        for (routine in routines) {
            assertTrue(routine.exerciseIds.isNotEmpty())
            for (exId in routine.exerciseIds) {
                assertTrue("Missing exercise $exId", ExerciseCatalog.exercisesById.containsKey(exId))
            }
        }
    }

    @Suppress("LongParameterList")
    private fun makeSet(
        id: String,
        sessionId: String,
        exerciseId: String,
        weightKg: Double,
        reps: Int,
        rpe: Double,
        setType: SetType = SetType.WORKING,
        isPr: Boolean = false,
        exerciseName: String = exerciseId,
    ): WorkoutSet =
        WorkoutSet(
            id = id,
            sessionId = sessionId,
            exerciseId = exerciseId,
            exerciseName = exerciseName,
            setNumber = 1,
            weightKg = weightKg,
            reps = reps,
            rpe = rpe,
            setType = setType,
            completed = true,
            isPr = isPr,
            completedAtEpochMs = 1_700_000_000_000L,
        )
}
