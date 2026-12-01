package io.appfactory.ironrack.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomExerciseDao {
    @Query("SELECT * FROM custom_exercises ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomExerciseEntity>>

    @Query("SELECT * FROM custom_exercises ORDER BY name ASC")
    suspend fun getAllSnapshot(): List<CustomExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CustomExerciseEntity>)

    @Query("DELETE FROM custom_exercises WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomRoutineDao {
    @Query("SELECT * FROM custom_routines ORDER BY name ASC")
    fun observeAll(): Flow<List<CustomRoutineEntity>>

    @Query("SELECT * FROM custom_routines ORDER BY name ASC")
    suspend fun getAllSnapshot(): List<CustomRoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomRoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CustomRoutineEntity>)

    @Query("DELETE FROM custom_routines WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_sessions ORDER BY startedAtEpochMs DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY completedAtEpochMs ASC, setNumber ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtEpochMs DESC")
    suspend fun getSessionsSnapshot(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sets ORDER BY completedAtEpochMs ASC, setNumber ASC")
    suspend fun getAllSetsSnapshot(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSets(sets: List<WorkoutSetEntity>)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteSet(setId: String)
}

@Dao
interface MesocycleDao {
    @Query("SELECT * FROM mesocycle_plans ORDER BY startedAtEpochMs DESC LIMIT 1")
    fun observeActive(): Flow<MesocyclePlanEntity?>

    @Query("SELECT * FROM mesocycle_plans ORDER BY startedAtEpochMs DESC LIMIT 1")
    suspend fun getActiveSnapshot(): MesocyclePlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(plan: MesocyclePlanEntity)
}
