package io.appfactory.ironrack.data.repository

import androidx.room.withTransaction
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class IronRackRepository(internal val database: IronRackDatabase) {
    val allExercises: Flow<List<Exercise>> =
        database.customExerciseDao().observeAll().map { customEntities ->
            val builtInIds = ExerciseCatalog.exercisesById.keys
            val customExercises =
                customEntities
                    .map { it.toDomain() }
                    .filter { it.id !in builtInIds }
                    .distinctBy { it.id }
            ExerciseCatalog.builtInExercises + customExercises
        }

    val allRoutines: Flow<List<RoutineTemplate>> =
        database.customRoutineDao().observeAll().map { customEntities ->
            val builtInIds = StarterPrograms.builtInRoutines.mapTo(HashSet()) { it.id }
            val customRoutines =
                customEntities
                    .map { it.toDomain() }
                    .filter { it.id !in builtInIds }
                    .distinctBy { it.id }
            StarterPrograms.builtInRoutines + customRoutines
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
        val setsBySession =
            database
                .workoutDao()
                .getAllSetsSnapshot()
                .map { it.toDomain() }
                .groupBy { it.sessionId }
        return sessions.map { it.toDomain(setsBySession[it.id].orEmpty()) }
    }

    suspend fun saveWorkoutSession(
        session: WorkoutSession,
        formula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    ): WorkoutSession = database.withTransaction {
        val historicalSets =
            database
                .workoutDao()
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
        finalSession
    }

    suspend fun deleteSession(sessionId: String) {
        database.workoutDao().deleteSession(sessionId)
    }

    suspend fun addCustomExercise(exercise: Exercise) {
        val safeId =
            if (exercise.id.isBlank() || exercise.id in ExerciseCatalog.exercisesById) {
                "custom_${UUID.randomUUID()}"
            } else {
                exercise.id
            }
        val normalized = exercise.copy(id = safeId, isCustom = true)
        database.customExerciseDao().upsert(normalized.toEntity())
    }

    suspend fun addCustomRoutine(routine: RoutineTemplate) {
        val builtInIds = StarterPrograms.builtInRoutines.mapTo(HashSet()) { it.id }
        val safeId =
            if (routine.id.isBlank() || routine.id in builtInIds) {
                "routine_${UUID.randomUUID()}"
            } else {
                routine.id
            }
        val normalized = routine.copy(id = safeId, isBuiltIn = false)
        database.customRoutineDao().upsert(normalized.toEntity())
    }

    suspend fun saveMesocycle(plan: MesocyclePlan) {
        database.mesocycleDao().upsert(plan.toEntity())
    }

    suspend fun loadSampleTrainingData(nowEpochMs: Long = System.currentTimeMillis()) {
        database.withTransaction {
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
    }
}

suspend fun IronRackRepository.exportJsonBackup(nowEpochMs: Long = System.currentTimeMillis()): String {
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

suspend fun IronRackRepository.importJsonBackup(rawJson: String): Result<Int> =
    WorkoutExportCodec.decodeJson(rawJson).mapCatching { payload ->
        persistImportedPayload(database, payload)
    }

private suspend fun persistImportedPayload(database: IronRackDatabase, payload: IronRackBackupPayload): Int {
    val builtInExerciseIds = ExerciseCatalog.exercisesById.keys
    val builtInRoutineIds = StarterPrograms.builtInRoutines.mapTo(HashSet()) { it.id }
    val safeExercises =
        payload.customExercises
            .filter { it.id.isNotBlank() && it.id !in builtInExerciseIds }
            .distinctBy { it.id }
            .map { it.copy(isCustom = true) }
    val safeRoutines =
        payload.customRoutines
            .filter { it.id.isNotBlank() && it.id !in builtInRoutineIds }
            .distinctBy { it.id }
            .map { it.copy(isBuiltIn = false) }
    val safeSessions = payload.sessions.distinctBy { it.id }

    database.withTransaction {
        if (safeExercises.isNotEmpty()) {
            database.customExerciseDao().upsertAll(safeExercises.map { it.toEntity() })
        }
        if (safeRoutines.isNotEmpty()) {
            database.customRoutineDao().upsertAll(safeRoutines.map { it.toEntity() })
        }
        for (session in safeSessions) {
            database.workoutDao().upsertSession(session.toEntity())
            database.workoutDao().upsertSets(session.sets.map { it.toEntity() })
        }
        payload.activeMesocycle?.let { database.mesocycleDao().upsert(it.toEntity()) }
    }
    return safeSessions.size
}

suspend fun IronRackRepository.exportCsvHistory(): String = WorkoutExportCodec.exportCsv(getSessionsSnapshot())

suspend fun IronRackRepository.exportEncryptedBackup(passphrase: String): Result<String> {
    val json = exportJsonBackup()
    return EncryptedBackupEngine.encrypt(json, passphrase)
}

suspend fun IronRackRepository.importEncryptedBackup(blob: String, passphrase: String): Result<Int> =
    EncryptedBackupEngine.decrypt(blob, passphrase).fold(
        onSuccess = { json -> importJsonBackup(json) },
        onFailure = { Result.failure(it) },
    )
