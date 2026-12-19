package com.example.model

enum class MuscleId(val label: String, val isBackSide: Boolean, val description: String) {
    CHEST("Chest", false, "Pectoralis major & minor — drives horizontal pressing."),
    FRONT_DELTS("Front Delts", false, "Anterior deltoids — flexes and lifts the arms forward."),
    SIDE_DELTS("Side Delts", false, "Lateral deltoids — widens shoulders for the V-taper."),
    BICEPS("Biceps", false, "Elbow flexors — assists pulling and arm stabilization."),
    FOREARMS("Forearms", false, "Grip strength and wrist stability under load."),
    ABS("Core / Abs", false, "Rectus abdominis — braces spine and tightens waist."),
    OBLIQUES("Obliques", false, "Rotational control and lateral trunk stability."),
    HIP_FLEXORS("Hip Flexors", false, "Controls knee lift, lunges, and pelvic tilt."),
    QUADS("Quads", false, "Front thighs — powers squats, lunges, and knee extension."),
    ADDUCTORS("Inner Thighs", false, "Stabilizes stance width and hip alignment."),
    UPPER_BACK("Upper Back", true, "Traps & rhomboids — retracts and stabilizes shoulder blades."),
    REAR_DELTS("Rear Delts", true, "Posterior deltoids — balances posture and shoulder width."),
    LATS("Lats", true, "Latissimus dorsi — key muscle for wide V-taper silhouette."),
    TRICEPS("Triceps", true, "Back of upper arm — powers elbow lockout."),
    LOWER_BACK("Lower Back", true, "Spinal erectors — protects torso during hinges and holds."),
    GLUTES("Glutes", true, "Primary hip extensors — drives standing, jumps, and balance."),
    HAMSTRINGS("Hamstrings", true, "Posterior thighs — controls hip hinge and knee stability."),
    CALVES("Calves", true, "Gastrocnemius & soleus — ankle drive and balance.")
}

enum class JointId(val label: String) {
    NECK("Neck"),
    SHOULDERS("Shoulders"),
    ELBOWS("Elbows"),
    WRISTS("Wrists"),
    LOWER_BACK("Lower Back"),
    HIPS("Hips"),
    KNEES("Knees"),
    ANKLES("Ankles")
}

enum class ActivationTier(val label: String) {
    PRIMARY("Primary"),
    SECONDARY("Secondary"),
    STABILIZER("Stabilizer")
}

enum class StressLevel(val label: String) {
    LOW("Low Load"),
    MODERATE("Moderate"),
    HIGH("High Load")
}

data class MuscleActivation(
    val muscle: MuscleId,
    val tier: ActivationTier,
    val peakPercent: Int,
    val role: String
)

data class JointLoad(
    val joint: JointId,
    val stress: StressLevel,
    val note: String
)

data class PostureAngleCue(
    val label: String,
    val angleText: String,
    val tip: String
)

data class TempoSpec(
    val eccentricSec: Int,
    val pauseSec: Int,
    val concentricSec: Int
) {
    val label: String get() = "${eccentricSec}s lower · ${pauseSec}s pause · ${concentricSec}s drive"
}

data class BreathPattern(
    val inhaleSec: Int,
    val holdSec: Int,
    val exhaleSec: Int,
    val cue: String
) {
    val cycleSeconds: Int get() = (inhaleSec + holdSec + exhaleSec).coerceAtLeast(2)
}

data class MovementBiomechanics(
    val activations: List<MuscleActivation>,
    val jointLoads: List<JointLoad>,
    val postureAngles: List<PostureAngleCue>,
    val tempo: TempoSpec,
    val breath: BreathPattern,
    val saferAlternativeHint: String
)

data class YogaPose(
    val id: String,
    val name: String,
    val sanskritName: String,
    val intent: String,
    val holdSeconds: Int,
    val isBilateral: Boolean,
    val difficulty: Difficulty,
    val benefits: List<String>,
    val alignmentTips: List<String>,
    val commonMistakes: List<String>,
    val coachScript: String,
    val biomechanics: MovementBiomechanics
)

data class YogaFlow(
    val id: String,
    val name: String,
    val intent: String,
    val description: String,
    val durationMinutes: Int,
    val difficulty: Difficulty,
    val poseIds: List<String>
)

data class ActiveYogaState(
    val isActive: Boolean = false,
    val flowName: String = "",
    val poses: List<YogaPose> = emptyList(),
    val currentPoseIndex: Int = 0,
    val currentSide: Int = 0, // 0 = Right/Center, 1 = Left
    val remainingSeconds: Int = 0,
    val totalPoseSeconds: Int = 30,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val elapsedSeconds: Int = 0
) {
    val currentPose: YogaPose? get() = poses.getOrNull(currentPoseIndex)
    val overallProgress: Float
        get() = if (poses.isEmpty()) 0f
        else ((currentPoseIndex.toFloat() + (1f - remainingSeconds.toFloat() / totalPoseSeconds.coerceAtLeast(1))) / poses.size).coerceIn(0f, 1f)
}
