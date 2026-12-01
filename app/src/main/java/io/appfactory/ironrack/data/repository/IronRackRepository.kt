package io.appfactory.ironrack.data.repository

import io.appfactory.ironrack.data.local.IronRackDatabase
import io.appfactory.ironrack.data.local.toDomain
import io.appfactory.ironrack.data.local.toEntity
import io.appfactory.ironrack.domain.catalog.ExerciseCatalog
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.engine.EncryptedBackupEngine
import io.appfactory.ironrack.domain.engine.IronRackBackupPayload
import io.appfactory.ironrack.domain.engine.ProgressiveOverloadEngine
import io.appfactory.ironrack.domain.engine.WorkoutExportCodec
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class IronRackRepository(
    private val database: IronRackDatabase,
) {
    val allExercises: Flow<List<Exercise>> =
        database.customExerciseDao().observeAll().map { customEntities ->
            ExerciseCatalog.builtInExercises + customEntities.map { it.toDomain() }
        }

    val allRoutines: Flow<List<RoutineTemplate>> =
        database.customRoutineDao().observeAll().map { customEntities ->
            StarterPrograms.builtInRoutines + customEntities.map { it.toDomain() }
        }

    val sessions: Flow<List<WorkoutSession>> =
        combine(
            database.workoutDao().observeSessions(),
            database.workoutDao().observeAllSets(),
        ) { sessionEntities, setEntities ->
            val setsBySession = setEntities.map { it.toDomain() }.groupBy { it.sessionId }
            sessionEntities.map { entity ->
                entity.toDomain(setsBySession[entity.id].orEmpty())
            }
        }

    val activeMesocycle: Flow<MesocyclePlan?> =
        database.mesocycleDao().observeActive().map { it?.toDomain() }

    suspend fun getSessionsSnapshot(): List<WorkoutSession> {
        val sessions = database.workoutDao().getSessionsSnapshot()
        val setsBySession = database.workoutDao().getAllSetsSnapshot().map { it.toDomain() }.groupBy { it.sessionId }
        return sessions.map { it.toDomain(setsBySession[it.id].orEmpty()) }
    }

    suspend fun getAllExercisesSnapshot(): List<Exercise> =
        ExerciseCatalog.builtInExercises + database.customExerciseDao().getAllSnapshot().map { it.toDomain() }

    suspend fun saveWorkoutSession(
        session: WorkoutSession,
        formula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    ): WorkoutSession {
        val historicalSets =
            database.workoutDao()
                .getAllSetsSnapshot()
                .map { it.toDomain() }
                .filter { it.sessionId != session.id }
                .groupBy { it.exerciseId }

        val evaluatedSets =
            session.sets.map { set ->
                val prEval =
                    ProgressiveOverloadEngine.evaluatePr(
                        candidate = set,
                        historicalSetsForExercise = historicalSets[set.exerciseId].orEmpty(),
                        formula = formula,
                    )
                set.copy(isPr = prEval.isAnyPr)
            }

        val finalSession = session.copy(sets = evaluatedSets)
        database.workoutDao().upsertSession(finalSession.toEntity())
        database.workoutDao().upsertSets(evaluatedSets.map { it.toEntity() })
        return finalSession
    }

    suspend fun deleteSession(sessionId: String) {
        database.workoutDao().deleteSession(sessionId)
    }

    suspend fun addCustomExercise(exercise: Exercise) {
        val normalized = exercise.copy(id = exercise.id.ifBlank { "custom_${UUID.randomUUID()}" }, isCustom = true)
        database.customExerciseDao().upsert(normalized.toEntity())
    }

    suspend fun addCustomRoutine(routine: RoutineTemplate) {
        val normalized = routine.copy(id = routine.id.ifBlank { "routine_${UUID.randomUUID()}" }, isBuiltIn = false)
        database.customRoutineDao().upsert(normalized.toEntity())
    }

    suspend fun saveMesocycle(plan: MesocyclePlan) {
        database.mesocycleDao().upsert(plan.toEntity())
    }

    suspend fun loadSampleTrainingData(nowEpochMs: Long = System.currentTimeMillis()) {
        val sampleSessions = StarterPrograms.buildSampleSessions(nowEpochMs)
        for (session in sampleSessions) {
            database.workoutDao().upsertSession(session.toEntity())
            database.workoutDao().upsertSets(session.sets.map { it.toEntity() })
        }
        val existingMeso = database.mesocycleDao().getActiveSnapshot()
        if (existingMeso == null) {
            database.mesocycleDao().upsert(StarterPrograms.defaultMesocycle(nowEpochMs).toEntity())
        }
    }

    suspend fun exportJsonBackup(nowEpochMs: Long = System.currentTimeMillis()): String {
        val payload =
            IronRackBackupPayload(
                exportedAtEpochMs = nowEpochMs,
                customExercises = database.customExerciseDao().getAllSnapshot().map { it.toDomain() },
                customRoutines = database.customRoutineDao().getAllSnapshot().map { it.toDomain() },
                sessions = getSessionsSnapshot(),
                activeMesocycle = database.mesocycleDao().getActiveSnapshot()?.toDomain(),
            )
        return WorkoutExportCodec.encodeJson(payload)
    }

    suspend fun importJsonBackup(rawJson: String): Result<Int> =
        WorkoutExportCodec.decodeJson(rawJson).mapCatching { payload ->
            if (payload.customExercises.isNotEmpty()) {
                database.customExerciseDao().upsertAll(payload.customExercises.map { it.toEntity() })
            }
            if (payload.customRoutines.isNotEmpty()) {
                database.customRoutineDao().upsertAll(payload.customRoutines.map { it.toEntity() })
            }
            for (session in payload.sessions) {
                database.workoutDao().upsertSession(session.toEntity())
                database.workoutDao().upsertSets(session.sets.map { it.toEntity() })
            }
            payload.activeMesocycle?.let { database.mesocycleDao().upsert(it.toEntity()) }
            payload.sessions.size
        }

    suspend fun exportCsvHistory(): String = WorkoutExportCodec.exportCsv(getSessionsSnapshot())

    suspend fun importCsvHistory(csvText: String): Result<Int> =
        WorkoutExportCodec.importCsv(csvText).mapCatching { sessions ->
            for (session in sessions) {
                database.workoutDao().upsertSession(session.toEntity())
                database.workoutDao().upsertSets(session.sets.map { it.toEntity() })
            }
            sessions.size
        }

    suspend fun exportEncryptedBackup(passphrase: String): Result<String> {
        val json = exportJsonBackup()
        return EncryptedBackupEngine.encrypt(json, passphrase)
    }

    suspend fun importEncryptedBackup(blob: String, passphrase: String): Result<Int> =
        EncryptedBackupEngine.decrypt(blob, passphrase).fold(
            onSuccess = { json -> importJsonBackup(json) },
            onFailure = { Result.failure(it) },
        )
}
