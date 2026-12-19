package com.example.data

import com.example.data.local.CustomRoutineEntity
import com.example.data.local.FormFitDao
import com.example.data.local.FormFitDatabase
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.WeightEntryEntity
import com.example.data.local.WorkoutLogEntity
import com.example.model.CustomRoutine
import com.example.model.DayActivity
import com.example.model.JointId
import com.example.model.MuscleId
import com.example.model.PersonalRecord
import com.example.model.UserSettings
import com.example.model.WeightPoint
import com.example.model.WorkoutProgressState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FormFitRepository(
    private val dao: FormFitDao,
    private val prefs: PreferencesRepository
) {
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow

    val progressFlow: Flow<WorkoutProgressState> = combine(
        dao.observeWorkoutLogs(),
        prefs.settingsFlow
    ) { logs, settings ->
        computeProgress(logs, settings.weeklyTarget)
    }

    val weightHistoryFlow: Flow<List<WeightPoint>> = dao.observeWeightEntries().map { entries ->
        entries.map {
            WeightPoint(
                id = it.id,
                label = it.label,
                weightKg = it.weightKg,
                timestampMillis = it.recordedAtMillis
            )
        }
    }

    val customRoutinesFlow: Flow<List<CustomRoutine>> = dao.observeCustomRoutines().map { list ->
        list.map {
            CustomRoutine(
                id = it.id,
                name = it.name,
                exerciseIds = it.exerciseIdsCsv.split(",").filter { id -> id.isNotBlank() },
                createdAtMillis = it.createdAtMillis
            )
        }
    }

    val personalRecordsFlow: Flow<Map<String, PersonalRecord>> = dao.observePersonalRecords().map { list ->
        list.associate {
            it.exerciseId to PersonalRecord(
                exerciseId = it.exerciseId,
                bestWeightKg = it.bestWeightKg,
                bestReps = it.bestReps,
                updatedAtMillis = it.updatedAtMillis
            )
        }
    }

    val weeklyMuscleLoadFlow: Flow<Map<MuscleId, Float>> = dao.observeWorkoutLogs().map { logs ->
        val cutoff = FormFitDatabase.epochDayForOffset(6)
        val recent = logs.filter { it.epochDay >= cutoff }
        val totals = mutableMapOf<MuscleId, Float>()
        recent.forEach { log ->
            val name = log.routineName.lowercase()
            val mappedIds = when {
                name.contains("upper body a") || name.contains("push") -> listOf(
                    MuscleId.LATS to 0.85f, MuscleId.SIDE_DELTS to 0.85f, MuscleId.FRONT_DELTS to 0.72f,
                    MuscleId.CHEST to 0.78f, MuscleId.UPPER_BACK to 0.65f, MuscleId.TRICEPS to 0.62f
                )
                name.contains("upper body b") || name.contains("pull") -> listOf(
                    MuscleId.LATS to 0.9f, MuscleId.UPPER_BACK to 0.84f, MuscleId.REAR_DELTS to 0.75f,
                    MuscleId.BICEPS to 0.72f, MuscleId.FOREARMS to 0.52f
                )
                name.contains("lower") || name.contains("leg") -> listOf(
                    MuscleId.QUADS to 0.9f, MuscleId.GLUTES to 0.86f, MuscleId.HAMSTRINGS to 0.82f,
                    MuscleId.CALVES to 0.58f, MuscleId.LOWER_BACK to 0.48f
                )
                name.contains("core") || name.contains("yoga") -> listOf(
                    MuscleId.ABS to 0.72f, MuscleId.OBLIQUES to 0.56f,
                    MuscleId.HIP_FLEXORS to 0.5f, MuscleId.LOWER_BACK to 0.45f
                )
                else -> {
                    val direct = FullExerciseCatalog.extendedExercises.find { it.name.lowercase() == name }
                    if (direct != null) {
                        FullExerciseCatalog.biomechanicsFor(direct).activations.map {
                            it.muscle to (it.peakPercent / 100f) * 0.75f
                        }
                    } else {
                        listOf(MuscleId.ABS to 0.4f, MuscleId.LATS to 0.4f, MuscleId.GLUTES to 0.4f)
                    }
                }
            }
            mappedIds.forEach { (muscle, score) ->
                totals[muscle] = ((totals[muscle] ?: 0f) + score).coerceAtMost(1f)
            }
        }
        totals
    }

    suspend fun ensureSeeded() {
        val seeded = prefs.isSeededFlow.first()
        if (!seeded) {
            FormFitDatabase.seedIfEmpty(dao)
            prefs.markSeeded()
        }
    }

    suspend fun logCompletedWorkout(
        routineName: String,
        durationSeconds: Int,
        setsCompleted: Int
    ) {
        dao.insertWorkoutLog(
            WorkoutLogEntity(
                routineName = routineName,
                completedAtMillis = System.currentTimeMillis(),
                epochDay = FormFitDatabase.epochDayForOffset(0),
                durationSeconds = durationSeconds,
                setsCompleted = setsCompleted
            )
        )
    }

    suspend fun saveCustomRoutine(name: String, exerciseIds: List<String>) {
        if (name.isBlank() || exerciseIds.isEmpty()) return
        dao.insertCustomRoutine(
            CustomRoutineEntity(
                name = name.trim(),
                exerciseIdsCsv = exerciseIds.joinToString(","),
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomRoutine(id: Long) = dao.deleteCustomRoutine(id)

    suspend fun savePersonalRecord(exerciseId: String, weightKg: Float, reps: Int) {
        dao.upsertPersonalRecord(
            PersonalRecordEntity(
                exerciseId = exerciseId,
                bestWeightKg = weightKg,
                bestReps = reps,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun logWeight(weightKg: Float) {
        dao.insertWeightEntry(
            WeightEntryEntity(
                weightKg = weightKg,
                label = FormFitDatabase.formatShortDate(0),
                recordedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateWeight(id: Long, weightKg: Float) = dao.updateWeightEntry(id, weightKg)

    suspend fun completeOnboarding(heightCm: Float, initialWeightKg: Float) {
        prefs.completeOnboarding(heightCm)
        val existingCount = dao.countWeightEntries()
        if (existingCount == 0) {
            logWeight(initialWeightKg)
        } else {
            val entries = dao.observeWeightEntries().first()
            val latest = entries.lastOrNull()
            if (latest != null && kotlin.math.abs(latest.weightKg - initialWeightKg) > 0.05f) {
                dao.updateWeightEntry(latest.id, initialWeightKg)
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) = prefs.setDarkMode(enabled)
    suspend fun setSoundEnabled(enabled: Boolean) = prefs.setSoundEnabled(enabled)
    suspend fun setVoiceEnabled(enabled: Boolean) = prefs.setVoiceEnabled(enabled)
    suspend fun setUseKg(useKg: Boolean) = prefs.setUseKg(useKg)
    suspend fun setHeightCm(cm: Float) = prefs.setHeightCm(cm)
    suspend fun setShoulderWidthCm(cm: Float) = prefs.setShoulderWidthCm(cm)
    suspend fun setHipWidthCm(cm: Float) = prefs.setHipWidthCm(cm)
    suspend fun toggleSensitiveJoint(joint: JointId) = prefs.toggleSensitiveJoint(joint)
    suspend fun setActivePlanId(planId: String) = prefs.setActivePlanId(planId)
    suspend fun toggleBookmark(exerciseId: String) = prefs.toggleBookmark(exerciseId)
    suspend fun setCustomVideoUri(exerciseId: String, uri: String?) = prefs.setCustomVideoUri(exerciseId, uri)

    suspend fun resetAllData() {
        dao.clearWorkoutLogs()
        dao.clearWeightEntries()
        dao.clearCustomRoutines()
        dao.clearPersonalRecords()
        prefs.clearAll()
    }

    private fun computeProgress(
        logs: List<WorkoutLogEntity>,
        weeklyTarget: Int
    ): WorkoutProgressState {
        val countsByDay: Map<Long, Int> = logs.groupingBy { it.epochDay }.eachCount()
        val todayEpoch = FormFitDatabase.epochDayForOffset(0)

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val diffFromMonday = (dayOfWeek + 5) % 7
        cal.add(Calendar.DAY_OF_YEAR, -diffFromMonday)

        val shortDayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val weeklyBars = (0..6).map { offset ->
            val dCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            val epochDay = dCal.timeInMillis / 86_400_000L
            DayActivity(
                dayLabel = shortDayFmt.format(dCal.time).take(1),
                epochDay = epochDay,
                workoutCount = countsByDay[epochDay] ?: 0,
                isToday = epochDay == todayEpoch
            )
        }
        val weeklyCompleted = weeklyBars.sumOf { it.workoutCount }

        var streak = 0
        var daysAgo = if ((countsByDay[todayEpoch] ?: 0) > 0) 0 else 1
        while ((countsByDay[FormFitDatabase.epochDayForOffset(daysAgo)] ?: 0) > 0) {
            streak++
            daysAgo++
        }

        val calendarDays = (27 downTo 0).map { ago ->
            val c = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, -ago)
            }
            val epochDay = c.timeInMillis / 86_400_000L
            DayActivity(
                dayLabel = c.get(Calendar.DAY_OF_MONTH).toString(),
                epochDay = epochDay,
                workoutCount = countsByDay[epochDay] ?: 0,
                isToday = epochDay == todayEpoch
            )
        }

        return WorkoutProgressState(
            weeklyCompleted = weeklyCompleted,
            weeklyTarget = weeklyTarget,
            streakDays = streak,
            weeklyBars = weeklyBars,
            calendarDays = calendarDays,
            totalWorkouts = logs.size
        )
    }
}
