package com.example.model

enum class ExerciseCategory(val label: String) {
    ALL("All"),
    UPPER("Upper"),
    CORE("Core"),
    LOWER("Lower")
}

enum class Difficulty(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class VisualGuideType {
    PULL_VERTICAL,
    PUSH_HORIZONTAL,
    RAISE_LATERAL,
    PRESS_OVERHEAD,
    ROW_HORIZONTAL,
    PLANK_HOLD,
    CORE_ALTERNATING,
    SQUAT,
    HINGE,
    CALF_RAISE
}

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val category: ExerciseCategory,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val formTips: List<String>,
    val commonMistakes: List<String>,
    val coachScript: String,
    val difficulty: Difficulty,
    val targetMuscles: List<String>,
    val visualGuide: VisualGuideType,
    val isUpperRender: Boolean
)

data class UserSettings(
    val onboardingCompleted: Boolean = false,
    val darkMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val useKg: Boolean = true,
    val heightCm: Float = 172.7f, // ~5'8"
    val shoulderWidthCm: Float = 117f,
    val hipWidthCm: Float = 86f,
    val weeklyTarget: Int = 5,
    val sensitiveJoints: Set<JointId> = emptySet(),
    val activePlanId: String = "v_taper_recomp",
    val bookmarkedIds: Set<String> = emptySet(),
    val customVideoUris: Map<String, String> = emptyMap()
) {
    val shoulderHipRatio: Float
        get() = if (hipWidthCm > 0f) shoulderWidthCm / hipWidthCm else 0f
}

data class DayActivity(
    val dayLabel: String,
    val epochDay: Long,
    val workoutCount: Int,
    val isToday: Boolean = false
)

data class WorkoutProgressState(
    val weeklyCompleted: Int = 0,
    val weeklyTarget: Int = 5,
    val streakDays: Int = 0,
    val weeklyBars: List<DayActivity> = emptyList(),
    val calendarDays: List<DayActivity> = emptyList(),
    val totalWorkouts: Int = 0
)

data class WeightPoint(
    val id: Long,
    val label: String,
    val weightKg: Float,
    val timestampMillis: Long
)

data class ActiveWorkoutState(
    val isActive: Boolean = false,
    val routineName: String = "Upper Body A",
    val exercises: List<Exercise> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val isResting: Boolean = false,
    val restRemainingSeconds: Int = 0,
    val restTotalSeconds: Int = 0,
    val completedSetsTotal: Int = 0,
    val isFinished: Boolean = false,
    val elapsedSeconds: Int = 0
) {
    val currentExercise: Exercise?
        get() = exercises.getOrNull(currentExerciseIndex)

    val totalSetsPlanned: Int
        get() = exercises.sumOf { it.sets }.coerceAtLeast(1)

    val overallProgress: Float
        get() = (completedSetsTotal.toFloat() / totalSetsPlanned.toFloat()).coerceIn(0f, 1f)
}
