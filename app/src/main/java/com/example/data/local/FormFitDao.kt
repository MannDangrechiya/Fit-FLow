package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FormFitDao {
    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    fun observeWorkoutLogs(): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs")
    suspend fun clearWorkoutLogs()

    @Query("SELECT COUNT(*) FROM workout_logs")
    suspend fun countWorkoutLogs(): Int

    @Query("SELECT * FROM weight_entries ORDER BY recordedAtMillis ASC")
    fun observeWeightEntries(): Flow<List<WeightEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightEntry(entry: WeightEntryEntity)

    @Query("UPDATE weight_entries SET weightKg = :weightKg WHERE id = :id")
    suspend fun updateWeightEntry(id: Long, weightKg: Float)

    @Query("DELETE FROM weight_entries")
    suspend fun clearWeightEntries()

    @Query("SELECT COUNT(*) FROM weight_entries")
    suspend fun countWeightEntries(): Int

    // Custom Routines
    @Query("SELECT * FROM custom_routines ORDER BY createdAtMillis DESC")
    fun observeCustomRoutines(): Flow<List<CustomRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomRoutine(routine: CustomRoutineEntity)

    @Query("DELETE FROM custom_routines WHERE id = :id")
    suspend fun deleteCustomRoutine(id: Long)

    @Query("DELETE FROM custom_routines")
    suspend fun clearCustomRoutines()

    // Personal Records
    @Query("SELECT * FROM personal_records")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecord(pr: PersonalRecordEntity)

    @Query("DELETE FROM personal_records")
    suspend fun clearPersonalRecords()
}
