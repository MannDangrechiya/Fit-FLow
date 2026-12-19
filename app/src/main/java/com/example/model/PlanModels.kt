package com.example.model

enum class Equipment(val label: String) {
    ALL("All"),
    BODYWEIGHT("Bodyweight"),
    DUMBBELL("Dumbbells"),
    BARBELL("Barbell"),
    CABLE("Cable"),
    MACHINE("Machine")
}

enum class TrainingGoal(val label: String) {
    V_TAPER("V-Taper Recomp"),
    FULL_BODY("Full Body"),
    STRENGTH("Strength"),
    FAT_LOSS("Fat Loss"),
    FLEXIBILITY("Flexibility")
}

data class PlanDay(
    val dayNumber: Int,
    val title: String,
    val subtitle: String,
    val isYogaDay: Boolean = false,
    val exerciseIds: List<String> = emptyList(),
    val yogaFlowId: String? = null
)

data class TrainingPlan(
    val id: String,
    val name: String,
    val goal: TrainingGoal,
    val daysPerWeek: Int,
    val durationWeeks: Int,
    val description: String,
    val equipmentNote: String,
    val days: List<PlanDay>
)

data class CustomRoutine(
    val id: Long,
    val name: String,
    val exerciseIds: List<String>,
    val createdAtMillis: Long
)

data class PersonalRecord(
    val exerciseId: String,
    val bestWeightKg: Float,
    val bestReps: Int,
    val updatedAtMillis: Long
)

enum class MediaSourceType {
    NONE,
    LOCAL_OR_REMOTE_VIDEO
}

data class ExerciseMediaMeta(
    val exerciseId: String,
    val expectedVideoAsset: String,
    val expectedModelAsset: String,
    val customVideoUri: String? = null,
    val sourceType: MediaSourceType = MediaSourceType.NONE
)
