package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Database(
    entities = [
        WorkoutLogEntity::class,
        WeightEntryEntity::class,
        CustomRoutineEntity::class,
        PersonalRecordEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FormFitDatabase : RoomDatabase() {
    abstract fun formFitDao(): FormFitDao

    companion object {
        @Volatile
        private var INSTANCE: FormFitDatabase? = null

        fun getInstance(context: Context): FormFitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FormFitDatabase::class.java,
                    "formfit.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        fun epochDayForOffset(daysAgo: Int): Long {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            return cal.timeInMillis / 86_400_000L
        }

        fun formatShortDate(daysAgo: Int): String {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            return SimpleDateFormat("MMM d", Locale.US).format(cal.time)
        }

        suspend fun seedIfEmpty(dao: FormFitDao) {
            val millisPerDay = 86_400_000L
            val now = System.currentTimeMillis()

            if (dao.countWorkoutLogs() == 0) {
                // Seed realistic initial V-taper training week (4-day streak + workouts this week)
                val seedOffsets = listOf(
                    0 to "Upper Body A",
                    1 to "Core & Mobility",
                    2 to "Lower Body A",
                    3 to "Upper Body B",
                    6 to "Upper Body A",
                    8 to "Lower Body A",
                    10 to "Upper Body B",
                    13 to "Full Body",
                    16 to "Upper Body A"
                )
                seedOffsets.forEachIndexed { idx, (daysAgo, routine) ->
                    dao.insertWorkoutLog(
                        WorkoutLogEntity(
                            routineName = routine,
                            completedAtMillis = now - daysAgo * millisPerDay - (idx * 3600_000L),
                            epochDay = epochDayForOffset(daysAgo),
                            durationSeconds = 1980 + (idx % 3) * 240,
                            setsCompleted = 14 + (idx % 4)
                        )
                    )
                }
            }

            if (dao.countWeightEntries() == 0) {
                val weights = listOf(
                    49 to 70.4f,
                    42 to 70.1f,
                    35 to 69.9f,
                    28 to 69.6f,
                    21 to 69.5f,
                    14 to 69.3f,
                    7 to 69.1f,
                    0 to 69.0f
                )
                weights.forEach { (daysAgo, kg) ->
                    dao.insertWeightEntry(
                        WeightEntryEntity(
                            weightKg = kg,
                            label = formatShortDate(daysAgo),
                            recordedAtMillis = now - daysAgo * millisPerDay
                        )
                    )
                }
            }
        }
    }
}
