package io.appfactory.ironrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomExerciseEntity::class,
        CustomRoutineEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        MesocyclePlanEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class IronRackDatabase : RoomDatabase() {
    abstract fun customExerciseDao(): CustomExerciseDao

    abstract fun customRoutineDao(): CustomRoutineDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun mesocycleDao(): MesocycleDao

    companion object {
        private const val DB_NAME = "ironrack.db"

        @Volatile
        private var instance: IronRackDatabase? = null

        fun getInstance(context: Context): IronRackDatabase = instance ?: synchronized(this) {
            instance ?: Room
                .databaseBuilder(
                    context.applicationContext,
                    IronRackDatabase::class.java,
                    DB_NAME,
                ).build()
                .also { instance = it }
        }

        fun createInMemory(context: Context): IronRackDatabase = Room
            .inMemoryDatabaseBuilder(
                context.applicationContext,
                IronRackDatabase::class.java,
            ).allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
    }
}
