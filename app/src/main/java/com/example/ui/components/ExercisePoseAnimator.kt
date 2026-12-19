package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.FullExerciseCatalog
import com.example.model.VisualGuideType
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintPrimary
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Single pose keyframe for skeletal animation.
 *
 * Angle convention (degrees, 0° = straight down, +90° = right, -90° = left, ±180° = straight up):
 * - [torsoAngleDeg]: hip -> shoulder vector angle relative to straight UP (0° = upright, + = leaning right)
 * - [upperArmDeg]: L, R shoulder -> elbow absolute angles from straight DOWN
 * - [forearmDeg]: L, R elbow -> wrist absolute angles from straight DOWN
 * - [thighDeg]: L, R hip -> knee absolute angles from straight DOWN
 * - [shinDeg]: L, R knee -> ankle absolute angles from straight DOWN
 * - [headOffsetX], [headOffsetY]: subtle head offset in normalized skeleton units
 */
data class PoseKeyframe(
    val torsoAngleDeg: Float,
    val upperArmDeg: List<Float>,
    val forearmDeg: List<Float>,
    val thighDeg: List<Float>,
    val shinDeg: List<Float>,
    val headOffsetX: Float,
    val headOffsetY: Float,
    val durationMs: Int
)

enum class PoseScene {
    STANDING_FRONT,
    STANDING_SIDE,
    HANGING_BAR,
    FLOOR_PRONE,
    FLOOR_SUPINE,
    BENCH_SUPINE,
    SEATED_ROW,
    SEATED_PULLDOWN,
    CALF_RAISE_SIDE
}

enum class PoseJoint {
    SHOULDER_L,
    SHOULDER_R,
    ELBOW_L,
    ELBOW_R,
    WRIST_L,
    WRIST_R,
    HIP,
    KNEE_L,
    KNEE_R,
    ANKLE_L,
    ANKLE_R,
    HEAD
}

data class FrameJointHint(
    val frameIndex: Int,
    val joint: PoseJoint,
    val label: String,
    val offsetX: Float = 0f,
    val offsetY: Float = -24f
)

data class PoseSequence(
    val frames: List<PoseKeyframe>,
    val loop: Boolean = true,
    val jointHints: String,
    val scene: PoseScene = PoseScene.STANDING_FRONT,
    val activeJoints: Set<PoseJoint> = emptySet(),
    val frameHints: List<FrameJointHint> = emptyList(),
    val showBarbell: Boolean = false,
    val showDumbbells: Boolean = false
)

private fun kf(
    torso: Float,
    uaL: Float,
    uaR: Float,
    faL: Float,
    faR: Float,
    thL: Float,
    thR: Float,
    shL: Float,
    shR: Float,
    hx: Float = 0f,
    hy: Float = 0f,
    ms: Int = 450
): PoseKeyframe = PoseKeyframe(
    torsoAngleDeg = torso,
    upperArmDeg = listOf(uaL, uaR),
    forearmDeg = listOf(faL, faR),
    thighDeg = listOf(thL, thR),
    shinDeg = listOf(shL, shR),
    headOffsetX = hx,
    headOffsetY = hy,
    durationMs = ms
)

private fun symKf(
    torso: Float,
    ua: Float,
    fa: Float,
    th: Float,
    sh: Float,
    hx: Float = 0f,
    hy: Float = 0f,
    ms: Int = 450
): PoseKeyframe = kf(torso, -ua, ua, -fa, fa, -th, th, -sh, sh, hx, hy, ms)

private fun sideKf(
    torso: Float,
    ua: Float,
    fa: Float,
    th: Float,
    sh: Float,
    hx: Float = 0f,
    hy: Float = 0f,
    ms: Int = 450
): PoseKeyframe = kf(torso, ua, ua, fa, fa, th, th, sh, sh, hx, hy, ms)

object ExercisePoseCatalog {

    val sequences: Map<String, PoseSequence> = mapOf(
        // 1. PULL-UPS (Front view, hanging from overhead bar with IK hand pinning)
        "pull_ups" to PoseSequence(
            scene = PoseScene.HANGING_BAR,
            jointHints = "elbows track back",
            activeJoints = setOf(PoseJoint.SHOULDER_L, PoseJoint.SHOULDER_R, PoseJoint.ELBOW_L, PoseJoint.ELBOW_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.SHOULDER_R, "active hang", 24f, 6f),
                FrameJointHint(2, PoseJoint.ELBOW_R, "elbows track down", 22f, -4f),
                FrameJointHint(4, PoseJoint.HEAD, "chin over bar", 0f, -28f),
                FrameJointHint(6, PoseJoint.ELBOW_L, "slow lower", -22f, -4f)
            ),
            frames = listOf(
                symKf(torso = 0f, ua = 160f, fa = 176f, th = 6f, sh = -4f, hy = 0.00f, ms = 650),
                symKf(torso = 0f, ua = 152f, fa = 174f, th = 7f, sh = -5f, hy = 0.14f, ms = 280),
                symKf(torso = 0f, ua = 128f, fa = 170f, th = 9f, sh = -7f, hy = 0.42f, ms = 320),
                symKf(torso = 0f, ua = 88f, fa = 168f, th = 10f, sh = -8f, hy = 0.72f, ms = 320),
                symKf(torso = 0f, ua = 48f, fa = 166f, th = 12f, sh = -10f, hy = 0.96f, ms = 360),
                symKf(torso = 0f, ua = 44f, fa = 166f, th = 12f, sh = -10f, hy = 1.00f, ms = 240),
                symKf(torso = 0f, ua = 96f, fa = 168f, th = 10f, sh = -8f, hy = 0.62f, ms = 420),
                symKf(torso = 0f, ua = 142f, fa = 173f, th = 7f, sh = -5f, hy = 0.24f, ms = 440)
            )
        ),

        // 2. PUSH-UPS (Side view facing right, floor prone, hands & toes pinned)
        "push_ups" to PoseSequence(
            scene = PoseScene.FLOOR_PRONE,
            jointHints = "keep spine neutral",
            activeJoints = setOf(PoseJoint.SHOULDER_R, PoseJoint.ELBOW_R, PoseJoint.HIP),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.HIP, "rigid plank", -6f, -24f),
                FrameJointHint(2, PoseJoint.ELBOW_R, "elbows 45° back", -10f, -20f),
                FrameJointHint(4, PoseJoint.SHOULDER_R, "chest near floor", 24f, -18f),
                FrameJointHint(6, PoseJoint.HIP, "brace glutes", -6f, -24f)
            ),
            frames = listOf(
                sideKf(torso = 68f, ua = 0f, fa = 0f, th = -68f, sh = -68f, hy = 0.00f, ms = 550),
                sideKf(torso = 72f, ua = -18f, fa = 10f, th = -72f, sh = -72f, hy = 0.22f, ms = 320),
                sideKf(torso = 76f, ua = -38f, fa = 18f, th = -76f, sh = -76f, hy = 0.50f, ms = 320),
                sideKf(torso = 81f, ua = -60f, fa = 12f, th = -81f, sh = -81f, hy = 0.78f, ms = 300),
                sideKf(torso = 85f, ua = -78f, fa = 4f, th = -85f, sh = -85f, hy = 0.98f, ms = 240),
                sideKf(torso = 80f, ua = -56f, fa = 14f, th = -80f, sh = -80f, hy = 0.72f, ms = 320),
                sideKf(torso = 74f, ua = -28f, fa = 15f, th = -74f, sh = -74f, hy = 0.36f, ms = 340),
                sideKf(torso = 68f, ua = 0f, fa = 0f, th = -68f, sh = -68f, hy = 0.00f, ms = 380)
            )
        ),

        // 3. SQUAT (Side view facing right, feet anchored on floor)
        "squat" to PoseSequence(
            scene = PoseScene.STANDING_SIDE,
            jointHints = "knees over toes",
            activeJoints = setOf(PoseJoint.HIP, PoseJoint.KNEE_R, PoseJoint.ANKLE_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.HEAD, "brace core", 20f, -20f),
                FrameJointHint(2, PoseJoint.HIP, "hips back", -28f, -12f),
                FrameJointHint(4, PoseJoint.KNEE_R, "below parallel", 24f, -10f),
                FrameJointHint(6, PoseJoint.HIP, "drive up", -24f, -16f)
            ),
            frames = listOf(
                sideKf(torso = 4f, ua = 10f, fa = 18f, th = 2f, sh = -2f, ms = 500),
                sideKf(torso = 14f, ua = 38f, fa = 52f, th = 26f, sh = -12f, ms = 300),
                sideKf(torso = 24f, ua = 64f, fa = 74f, th = 54f, sh = -20f, ms = 320),
                sideKf(torso = 32f, ua = 84f, fa = 90f, th = 82f, sh = -27f, ms = 340),
                sideKf(torso = 35f, ua = 90f, fa = 92f, th = 100f, sh = -31f, ms = 240),
                sideKf(torso = 32f, ua = 82f, fa = 88f, th = 80f, sh = -26f, ms = 320),
                sideKf(torso = 22f, ua = 58f, fa = 70f, th = 48f, sh = -18f, ms = 340),
                sideKf(torso = 10f, ua = 26f, fa = 36f, th = 18f, sh = -8f, ms = 320),
                sideKf(torso = 4f, ua = 10f, fa = 18f, th = 2f, sh = -2f, ms = 420)
            )
        ),

        // 4. LATERAL RAISE (Front view, dumbbells)
        "lateral_raise" to PoseSequence(
            scene = PoseScene.STANDING_FRONT,
            showDumbbells = true,
            jointHints = "lead with elbows",
            activeJoints = setOf(PoseJoint.SHOULDER_L, PoseJoint.SHOULDER_R, PoseJoint.ELBOW_L, PoseJoint.ELBOW_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.SHOULDER_R, "shoulders down", 24f, -14f),
                FrameJointHint(2, PoseJoint.ELBOW_R, "lead with elbows", 18f, -18f),
                FrameJointHint(4, PoseJoint.WRIST_R, "shoulder height", 0f, -22f),
                FrameJointHint(6, PoseJoint.ELBOW_L, "control descent", -16f, -18f)
            ),
            frames = listOf(
                symKf(torso = 0f, ua = 12f, fa = 8f, th = 6f, sh = 3f, ms = 500),
                symKf(torso = 0f, ua = 28f, fa = 22f, th = 6f, sh = 3f, ms = 260),
                symKf(torso = 0f, ua = 52f, fa = 45f, th = 6f, sh = 3f, ms = 300),
                symKf(torso = 0f, ua = 76f, fa = 68f, th = 6f, sh = 3f, ms = 280),
                symKf(torso = 0f, ua = 92f, fa = 86f, th = 6f, sh = 3f, ms = 240),
                symKf(torso = 0f, ua = 90f, fa = 84f, th = 6f, sh = 3f, ms = 200),
                symKf(torso = 0f, ua = 64f, fa = 56f, th = 6f, sh = 3f, ms = 340),
                symKf(torso = 0f, ua = 34f, fa = 28f, th = 6f, sh = 3f, ms = 360)
            )
        ),

        // 5. OVERHEAD PRESS (Front view, barbell)
        "overhead_press" to PoseSequence(
            scene = PoseScene.STANDING_FRONT,
            showBarbell = true,
            jointHints = "stack joints overhead",
            activeJoints = setOf(PoseJoint.SHOULDER_L, PoseJoint.SHOULDER_R, PoseJoint.ELBOW_L, PoseJoint.ELBOW_R, PoseJoint.WRIST_L, PoseJoint.WRIST_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.ELBOW_R, "elbows stacked", 22f, 4f),
                FrameJointHint(2, PoseJoint.SHOULDER_R, "ribs down", 24f, 0f),
                FrameJointHint(4, PoseJoint.WRIST_R, "full lockout", 16f, -18f),
                FrameJointHint(6, PoseJoint.ELBOW_L, "control bar", -22f, 0f)
            ),
            frames = listOf(
                symKf(torso = 0f, ua = 42f, fa = 172f, th = 6f, sh = 3f, hy = 0f, ms = 550),
                symKf(torso = 0f, ua = 74f, fa = 174f, th = 6f, sh = 3f, hy = 0f, ms = 260),
                symKf(torso = 0f, ua = 112f, fa = 176f, th = 6f, sh = 3f, hy = 0f, ms = 280),
                symKf(torso = 0f, ua = 148f, fa = 178f, th = 6f, sh = 3f, hy = 1f, ms = 260),
                symKf(torso = 0f, ua = 170f, fa = 178f, th = 6f, sh = 3f, hy = 2f, ms = 260),
                symKf(torso = 0f, ua = 142f, fa = 177f, th = 6f, sh = 3f, hy = 1f, ms = 280),
                symKf(torso = 0f, ua = 96f, fa = 175f, th = 6f, sh = 3f, hy = 0f, ms = 320),
                symKf(torso = 0f, ua = 48f, fa = 172f, th = 6f, sh = 3f, hy = 0f, ms = 340)
            )
        ),

        // 6. SEATED ROW (Side view facing right, cable handle)
        "seated_row" to PoseSequence(
            scene = PoseScene.SEATED_ROW,
            jointHints = "chest proud",
            activeJoints = setOf(PoseJoint.SHOULDER_R, PoseJoint.ELBOW_R, PoseJoint.WRIST_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.SHOULDER_R, "full stretch", 0f, -20f),
                FrameJointHint(2, PoseJoint.ELBOW_R, "drive elbow back", -12f, -20f),
                FrameJointHint(4, PoseJoint.SHOULDER_R, "squeeze blades", 0f, -22f),
                FrameJointHint(6, PoseJoint.WRIST_R, "slow release", 6f, -20f)
            ),
            frames = listOf(
                sideKf(torso = 14f, ua = 88f, fa = 90f, th = 84f, sh = 66f, ms = 550),
                sideKf(torso = 8f, ua = 72f, fa = 89f, th = 84f, sh = 66f, ms = 260),
                sideKf(torso = 3f, ua = 38f, fa = 90f, th = 84f, sh = 66f, ms = 280),
                sideKf(torso = -2f, ua = 4f, fa = 90f, th = 84f, sh = 66f, ms = 280),
                sideKf(torso = -5f, ua = -26f, fa = 88f, th = 84f, sh = 66f, ms = 260),
                sideKf(torso = -1f, ua = 14f, fa = 90f, th = 84f, sh = 66f, ms = 300),
                sideKf(torso = 6f, ua = 54f, fa = 90f, th = 84f, sh = 66f, ms = 320),
                sideKf(torso = 14f, ua = 88f, fa = 90f, th = 84f, sh = 66f, ms = 360)
            )
        ),

        // 7. LAT PULLDOWN (Front view, seated, overhead lat bar + cable)
        "lat_pulldown" to PoseSequence(
            scene = PoseScene.SEATED_PULLDOWN,
            jointHints = "pull to chest",
            activeJoints = setOf(PoseJoint.SHOULDER_L, PoseJoint.SHOULDER_R, PoseJoint.ELBOW_L, PoseJoint.ELBOW_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.SHOULDER_R, "full lat stretch", 26f, -12f),
                FrameJointHint(2, PoseJoint.ELBOW_R, "elbows drive down", 22f, 2f),
                FrameJointHint(4, PoseJoint.SHOULDER_L, "bar to chest", -26f, -10f),
                FrameJointHint(6, PoseJoint.ELBOW_L, "slow return", -24f, 0f)
            ),
            frames = listOf(
                symKf(torso = 0f, ua = 158f, fa = 166f, th = 34f, sh = 0f, ms = 550),
                symKf(torso = 0f, ua = 134f, fa = 166f, th = 34f, sh = 0f, ms = 260),
                symKf(torso = 0f, ua = 96f, fa = 164f, th = 34f, sh = 0f, ms = 280),
                symKf(torso = 0f, ua = 56f, fa = 160f, th = 34f, sh = 0f, ms = 280),
                symKf(torso = 0f, ua = 30f, fa = 154f, th = 34f, sh = 0f, ms = 260),
                symKf(torso = 0f, ua = 34f, fa = 156f, th = 34f, sh = 0f, ms = 200),
                symKf(torso = 0f, ua = 88f, fa = 163f, th = 34f, sh = 0f, ms = 360),
                symKf(torso = 0f, ua = 132f, fa = 166f, th = 34f, sh = 0f, ms = 380)
            )
        ),

        // 8. BENCH PRESS (Side view facing right, supine on bench, barbell)
        "bench_press" to PoseSequence(
            scene = PoseScene.BENCH_SUPINE,
            showBarbell = true,
            jointHints = "shoulders pinned down",
            activeJoints = setOf(PoseJoint.SHOULDER_R, PoseJoint.ELBOW_R, PoseJoint.WRIST_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.ELBOW_R, "bar to chest", 0f, 18f),
                FrameJointHint(2, PoseJoint.WRIST_R, "press straight up", 22f, -14f),
                FrameJointHint(4, PoseJoint.WRIST_R, "full extension", 20f, -14f),
                FrameJointHint(6, PoseJoint.ELBOW_R, "control lower", 4f, 18f)
            ),
            frames = listOf(
                sideKf(torso = -90f, ua = 58f, fa = -164f, th = 82f, sh = 4f, ms = 550),
                sideKf(torso = -90f, ua = 82f, fa = -166f, th = 82f, sh = 4f, ms = 260),
                sideKf(torso = -90f, ua = 114f, fa = -170f, th = 82f, sh = 4f, ms = 280),
                sideKf(torso = -90f, ua = 148f, fa = -175f, th = 82f, sh = 4f, ms = 260),
                sideKf(torso = -90f, ua = 176f, fa = -180f, th = 82f, sh = 4f, ms = 260),
                sideKf(torso = -90f, ua = 146f, fa = -174f, th = 82f, sh = 4f, ms = 280),
                sideKf(torso = -90f, ua = 104f, fa = -168f, th = 82f, sh = 4f, ms = 340),
                sideKf(torso = -90f, ua = 64f, fa = -164f, th = 82f, sh = 4f, ms = 360)
            )
        ),

        // 9. PLANK (Side view facing right, forearm hold with subtle breathing brace)
        "plank" to PoseSequence(
            scene = PoseScene.FLOOR_PRONE,
            jointHints = "brace hips",
            activeJoints = setOf(PoseJoint.HIP, PoseJoint.SHOULDER_R, PoseJoint.ELBOW_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.HIP, "brace hips", 0f, -24f),
                FrameJointHint(2, PoseJoint.SHOULDER_R, "stack elbows", 22f, -18f),
                FrameJointHint(4, PoseJoint.HIP, "breathe steady", 0f, -24f),
                FrameJointHint(6, PoseJoint.HIP, "glutes tight", 0f, -24f)
            ),
            frames = listOf(
                sideKf(torso = 76.5f, ua = 0f, fa = 90f, th = -76.5f, sh = -76.5f, ms = 700),
                sideKf(torso = 75.8f, ua = 0f, fa = 90f, th = -75.8f, sh = -75.8f, ms = 480),
                sideKf(torso = 75.0f, ua = 0f, fa = 90f, th = -75.0f, sh = -75.0f, ms = 480),
                sideKf(torso = 74.5f, ua = 0f, fa = 90f, th = -74.5f, sh = -74.5f, ms = 520),
                sideKf(torso = 75.0f, ua = 0f, fa = 90f, th = -75.0f, sh = -75.0f, ms = 480),
                sideKf(torso = 75.8f, ua = 0f, fa = 90f, th = -75.8f, sh = -75.8f, ms = 480),
                sideKf(torso = 76.2f, ua = 0f, fa = 90f, th = -76.2f, sh = -76.2f, ms = 500),
                sideKf(torso = 76.5f, ua = 0f, fa = 90f, th = -76.5f, sh = -76.5f, ms = 500)
            )
        ),

        // 10. DEAD BUG (Side view facing right, supine, contralateral alternating limbs)
        "dead_bug" to PoseSequence(
            scene = PoseScene.FLOOR_SUPINE,
            jointHints = "lower back flat",
            activeJoints = setOf(PoseJoint.HIP, PoseJoint.SHOULDER_L, PoseJoint.SHOULDER_R, PoseJoint.KNEE_L, PoseJoint.KNEE_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.HIP, "back flat", 0f, -22f),
                FrameJointHint(2, PoseJoint.WRIST_L, "left arm + right leg", -10f, -18f),
                FrameJointHint(4, PoseJoint.HIP, "exhale brace", 0f, -22f),
                FrameJointHint(6, PoseJoint.KNEE_L, "right arm + left leg", 10f, -18f)
            ),
            frames = listOf(
                // 0: 90/90 tabletop start (-180° = straight up, avoids wrap through 0° when extending to -110°)
                kf(-90f, -180f, -180f, -180f, -180f, 180f, 180f, 90f, 90f, ms = 500),
                // 1: L arm + R leg start extending
                kf(-90f, -145f, -180f, -140f, -180f, 180f, 146f, 90f, 94f, ms = 360),
                // 2: L arm + R leg fully extended
                kf(-90f, -110f, -180f, -104f, -180f, 180f, 108f, 90f, 98f, ms = 420),
                // 3: returning L arm + R leg
                kf(-90f, -148f, -180f, -144f, -180f, 180f, 146f, 90f, 94f, ms = 360),
                // 4: tabletop neutral pause
                kf(-90f, -180f, -180f, -180f, -180f, 180f, 180f, 90f, 90f, ms = 420),
                // 5: R arm + L leg start extending
                kf(-90f, -180f, -145f, -180f, -140f, 146f, 180f, 94f, 90f, ms = 360),
                // 6: R arm + L leg fully extended
                kf(-90f, -180f, -110f, -180f, -104f, 108f, 180f, 98f, 90f, ms = 420),
                // 7: returning R arm + L leg
                kf(-90f, -180f, -148f, -180f, -144f, 146f, 180f, 94f, 90f, ms = 360)
            )
        ),

        // 11. ROMANIAN DEADLIFT (Side view facing right, feet pinned, barbell travels along shins)
        "romanian_deadlift" to PoseSequence(
            scene = PoseScene.STANDING_SIDE,
            showBarbell = true,
            jointHints = "hinge hips back",
            activeJoints = setOf(PoseJoint.HIP, PoseJoint.SHOULDER_R, PoseJoint.KNEE_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.SHOULDER_R, "lats packed", 18f, -18f),
                FrameJointHint(2, PoseJoint.HIP, "hips back", -28f, -14f),
                FrameJointHint(4, PoseJoint.KNEE_R, "soft knees", 26f, -6f),
                FrameJointHint(6, PoseJoint.HIP, "drive hips", -24f, -16f)
            ),
            frames = listOf(
                sideKf(torso = 4f, ua = 6f, fa = 2f, th = 2f, sh = -2f, ms = 550),
                sideKf(torso = 20f, ua = 3f, fa = 0f, th = 12f, sh = -5f, ms = 300),
                sideKf(torso = 40f, ua = 1f, fa = 0f, th = 24f, sh = -7f, ms = 320),
                sideKf(torso = 60f, ua = -1f, fa = 0f, th = 35f, sh = -9f, ms = 320),
                sideKf(torso = 76f, ua = -2f, fa = 0f, th = 42f, sh = -10f, ms = 260),
                sideKf(torso = 54f, ua = 0f, fa = 0f, th = 30f, sh = -8f, ms = 320),
                sideKf(torso = 28f, ua = 2f, fa = 1f, th = 16f, sh = -5f, ms = 320),
                sideKf(torso = 4f, ua = 6f, fa = 2f, th = 2f, sh = -2f, ms = 420)
            )
        ),

        // 12. CALF RAISE (Side view facing right, toes planted, heels lift high)
        "calf_raise" to PoseSequence(
            scene = PoseScene.CALF_RAISE_SIDE,
            jointHints = "pause at top",
            activeJoints = setOf(PoseJoint.ANKLE_R, PoseJoint.KNEE_R),
            frameHints = listOf(
                FrameJointHint(0, PoseJoint.ANKLE_R, "deep stretch", -28f, -12f),
                FrameJointHint(2, PoseJoint.ANKLE_R, "drive big toe", 26f, -16f),
                FrameJointHint(4, PoseJoint.ANKLE_R, "heels high", 26f, -18f),
                FrameJointHint(6, PoseJoint.ANKLE_R, "slow lower", -26f, -14f)
            ),
            frames = listOf(
                sideKf(torso = 2f, ua = 6f, fa = 12f, th = 2f, sh = -2f, hy = 0.00f, ms = 500),
                sideKf(torso = 2f, ua = 7f, fa = 13f, th = 2f, sh = -2f, hy = 0.30f, ms = 200),
                sideKf(torso = 2f, ua = 8f, fa = 14f, th = 2f, sh = -2f, hy = 0.72f, ms = 220),
                sideKf(torso = 2f, ua = 9f, fa = 15f, th = 2f, sh = -2f, hy = 1.00f, ms = 280),
                sideKf(torso = 2f, ua = 9f, fa = 15f, th = 2f, sh = -2f, hy = 1.00f, ms = 240),
                sideKf(torso = 2f, ua = 8f, fa = 14f, th = 2f, sh = -2f, hy = 0.64f, ms = 320),
                sideKf(torso = 2f, ua = 7f, fa = 13f, th = 2f, sh = -2f, hy = 0.28f, ms = 320),
                sideKf(torso = 2f, ua = 6f, fa = 12f, th = 2f, sh = -2f, hy = 0.00f, ms = 420)
            )
        )
    )

    fun resolve(exerciseId: String): PoseSequence {
        sequences[exerciseId]?.let { return it }
        val exercise = FullExerciseCatalog.findById(exerciseId)
        val fallbackId = when (exercise?.visualGuide) {
            VisualGuideType.PULL_VERTICAL -> if (exercise.id.contains("pulldown")) "lat_pulldown" else "pull_ups"
            VisualGuideType.PUSH_HORIZONTAL -> if (exercise.id.contains("bench") || exercise.id.contains("press")) "bench_press" else "push_ups"
            VisualGuideType.RAISE_LATERAL -> "lateral_raise"
            VisualGuideType.PRESS_OVERHEAD -> "overhead_press"
            VisualGuideType.ROW_HORIZONTAL -> "seated_row"
            VisualGuideType.PLANK_HOLD -> "plank"
            VisualGuideType.CORE_ALTERNATING -> "dead_bug"
            VisualGuideType.SQUAT -> "squat"
            VisualGuideType.HINGE -> "romanian_deadlift"
            VisualGuideType.CALF_RAISE -> "calf_raise"
            null -> "squat"
        }
        return sequences.getValue(fallbackId)
    }
}

private class PoseCache {
    var head = Offset.Zero
    var neck = Offset.Zero
    var shoulderC = Offset.Zero
    var shoulderL = Offset.Zero
    var shoulderR = Offset.Zero
    var elbowL = Offset.Zero
    var elbowR = Offset.Zero
    var wristL = Offset.Zero
    var wristR = Offset.Zero
    var hipC = Offset.Zero
    var hipL = Offset.Zero
    var hipR = Offset.Zero
    var kneeL = Offset.Zero
    var kneeR = Offset.Zero
    var ankleL = Offset.Zero
    var ankleR = Offset.Zero
    var toeL = Offset.Zero
    var toeR = Offset.Zero
    var barY = 0f
    var floorY = 0f
    var benchY = 0f
    var pulleyPt = Offset.Zero

    fun copyFrom(other: PoseCache) {
        head = other.head
        neck = other.neck
        shoulderC = other.shoulderC
        shoulderL = other.shoulderL
        shoulderR = other.shoulderR
        elbowL = other.elbowL
        elbowR = other.elbowR
        wristL = other.wristL
        wristR = other.wristR
        hipC = other.hipC
        hipL = other.hipL
        hipR = other.hipR
        kneeL = other.kneeL
        kneeR = other.kneeR
        ankleL = other.ankleL
        ankleR = other.ankleR
        toeL = other.toeL
        toeR = other.toeR
        barY = other.barY
        floorY = other.floorY
        benchY = other.benchY
        pulleyPt = other.pulleyPt
    }

    fun jointOffset(joint: PoseJoint): Offset = when (joint) {
        PoseJoint.SHOULDER_L -> shoulderL
        PoseJoint.SHOULDER_R -> shoulderR
        PoseJoint.ELBOW_L -> elbowL
        PoseJoint.ELBOW_R -> elbowR
        PoseJoint.WRIST_L -> wristL
        PoseJoint.WRIST_R -> wristR
        PoseJoint.HIP -> hipC
        PoseJoint.KNEE_L -> kneeL
        PoseJoint.KNEE_R -> kneeR
        PoseJoint.ANKLE_L -> ankleL
        PoseJoint.ANKLE_R -> ankleR
        PoseJoint.HEAD -> head
    }
}

private class InterpolatedFrame {
    var torsoAngleDeg = 0f
    var uaL = 0f
    var uaR = 0f
    var faL = 0f
    var faR = 0f
    var thL = 0f
    var thR = 0f
    var shL = 0f
    var shR = 0f
    var headOffsetX = 0f
    var headOffsetY = 0f
}

private const val DEG_TO_RAD = (PI / 180.0).toFloat()

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun easeInOutCubic(t: Float): Float =
    if (t < 0.5f) 4f * t * t * t else 1f - ((-2f * t + 2f) * (-2f * t + 2f) * (-2f * t + 2f)) / 2f

private fun dirDown(deg: Float): Offset {
    val r = deg * DEG_TO_RAD
    return Offset(sin(r), cos(r))
}

private fun dirUp(deg: Float): Offset {
    val r = deg * DEG_TO_RAD
    return Offset(sin(r), -cos(r))
}

private fun solveElbow(
    shoulder: Offset,
    hand: Offset,
    upperLen: Float,
    foreLen: Float,
    bendDirX: Float
): Offset {
    val dx = hand.x - shoulder.x
    val dy = hand.y - shoulder.y
    val dist = hypot(dx, dy).coerceIn(1f, upperLen + foreLen - 0.5f)
    val baseAngle = atan2(dy, dx)
    val cosAngle = ((upperLen * upperLen + dist * dist - foreLen * foreLen) / (2f * upperLen * dist))
        .coerceIn(-1f, 1f)
    val offsetAngle = acos(cosAngle)
    val e1 = Offset(
        shoulder.x + cos(baseAngle + offsetAngle) * upperLen,
        shoulder.y + sin(baseAngle + offsetAngle) * upperLen
    )
    val e2 = Offset(
        shoulder.x + cos(baseAngle - offsetAngle) * upperLen,
        shoulder.y + sin(baseAngle - offsetAngle) * upperLen
    )
    return if (bendDirX < 0f) {
        if (e1.x <= e2.x) e1 else e2
    } else {
        if (e1.x >= e2.x) e1 else e2
    }
}

private fun computePose(
    seq: PoseSequence,
    f: InterpolatedFrame,
    w: Float,
    h: Float,
    out: PoseCache
) {
    val cx = w * 0.5f
    val s = minOf(w, h) / 260f
    val torsoLen = 64f * s
    val upperArmLen = 36f * s
    val foreArmLen = 34f * s
    val thighLen = 46f * s
    val shinLen = 44f * s
    val shoulderHalf = 22f * s
    val hipHalf = 11f * s
    val headDist = 24f * s
    val floorY = h * 0.85f
    val barY = h * 0.16f

    out.floorY = floorY
    out.barY = barY
    out.benchY = floorY - 40f * s
    out.pulleyPt = Offset(w * 0.86f, floorY - 68f * s)

    when (seq.scene) {
        PoseScene.HANGING_BAR -> {
            val liftProgress = f.headOffsetY.coerceIn(0f, 1f)
            val handHalf = 46f * s
            val handL = Offset(cx - handHalf, barY)
            val handR = Offset(cx + handHalf, barY)
            val topShoulderY = barY + 26f * s
            val botShoulderY = barY + 69f * s
            val shY = lerp(botShoulderY, topShoulderY, liftProgress)
            val hipY = shY + torsoLen

            out.shoulderC = Offset(cx, shY)
            out.shoulderL = Offset(cx - shoulderHalf, shY)
            out.shoulderR = Offset(cx + shoulderHalf, shY)
            out.neck = Offset(cx, shY - 6f * s)
            out.head = Offset(cx, shY - headDist)
            out.wristL = handL
            out.wristR = handR
            out.elbowL = solveElbow(out.shoulderL, handL, upperArmLen, foreArmLen, bendDirX = -1f)
            out.elbowR = solveElbow(out.shoulderR, handR, upperArmLen, foreArmLen, bendDirX = 1f)
            out.hipC = Offset(cx, hipY)
            out.hipL = Offset(cx - hipHalf, hipY)
            out.hipR = Offset(cx + hipHalf, hipY)

            val thL = dirDown(f.thL)
            val thR = dirDown(f.thR)
            out.kneeL = Offset(out.hipL.x + thL.x * thighLen * 0.9f, out.hipL.y + thL.y * thighLen * 0.9f)
            out.kneeR = Offset(out.hipR.x + thR.x * thighLen * 0.9f, out.hipR.y + thR.y * thighLen * 0.9f)
            val shL = dirDown(f.shL)
            val shR = dirDown(f.shR)
            out.ankleL = Offset(out.kneeL.x + shL.x * shinLen * 0.85f, out.kneeL.y + shL.y * shinLen * 0.85f)
            out.ankleR = Offset(out.kneeR.x + shR.x * shinLen * 0.85f, out.kneeR.y + shR.y * shinLen * 0.85f)
            out.toeL = Offset(out.ankleL.x - 4f * s, out.ankleL.y + 8f * s)
            out.toeR = Offset(out.ankleR.x + 4f * s, out.ankleR.y + 8f * s)
        }

        PoseScene.STANDING_FRONT, PoseScene.SEATED_PULLDOWN -> {
            val isSeated = seq.scene == PoseScene.SEATED_PULLDOWN
            val stanceHalf = if (isSeated) 14f * s else 18f * s
            val ankleY = floorY - 5f * s
            val hipY = if (isSeated) floorY - 50f * s else ankleY - shinLen - thighLen * 0.96f
            val shY = hipY - torsoLen

            out.hipC = Offset(cx, hipY)
            out.hipL = Offset(cx - hipHalf, hipY)
            out.hipR = Offset(cx + hipHalf, hipY)
            out.shoulderC = Offset(cx, shY)
            out.shoulderL = Offset(cx - shoulderHalf, shY)
            out.shoulderR = Offset(cx + shoulderHalf, shY)
            out.neck = Offset(cx, shY - 6f * s)
            out.head = Offset(cx + f.headOffsetX * s, shY - headDist + f.headOffsetY * s)

            if (isSeated) {
                out.kneeL = Offset(cx - stanceHalf - 6f * s, hipY + 18f * s)
                out.kneeR = Offset(cx + stanceHalf + 6f * s, hipY + 18f * s)
                out.ankleL = Offset(out.kneeL.x, ankleY)
                out.ankleR = Offset(out.kneeR.x, ankleY)
                out.benchY = hipY + 6f * s
                out.pulleyPt = Offset(cx, h * 0.08f)
            } else {
                val thL = dirDown(f.thL)
                val thR = dirDown(f.thR)
                out.kneeL = Offset(out.hipL.x + thL.x * thighLen, out.hipL.y + thL.y * thighLen)
                out.kneeR = Offset(out.hipR.x + thR.x * thighLen, out.hipR.y + thR.y * thighLen)
                val shL = dirDown(f.shL)
                val shR = dirDown(f.shR)
                out.ankleL = Offset(out.kneeL.x + shL.x * shinLen, ankleY)
                out.ankleR = Offset(out.kneeR.x + shR.x * shinLen, ankleY)
            }
            out.toeL = Offset(out.ankleL.x - 10f * s, ankleY + 2f * s)
            out.toeR = Offset(out.ankleR.x + 10f * s, ankleY + 2f * s)

            val uaL = dirDown(f.uaL)
            val uaR = dirDown(f.uaR)
            out.elbowL = Offset(out.shoulderL.x + uaL.x * upperArmLen, out.shoulderL.y + uaL.y * upperArmLen)
            out.elbowR = Offset(out.shoulderR.x + uaR.x * upperArmLen, out.shoulderR.y + uaR.y * upperArmLen)
            val faL = dirDown(f.faL)
            val faR = dirDown(f.faR)
            out.wristL = Offset(out.elbowL.x + faL.x * foreArmLen, out.elbowL.y + faL.y * foreArmLen)
            out.wristR = Offset(out.elbowR.x + faR.x * foreArmLen, out.elbowR.y + faR.y * foreArmLen)
        }

        PoseScene.STANDING_SIDE, PoseScene.CALF_RAISE_SIDE -> {
            val isCalfRaise = seq.scene == PoseScene.CALF_RAISE_SIDE
            val heelLift = if (isCalfRaise) f.headOffsetY.coerceIn(0f, 1f) * 20f * s else 0f
            val baseX = cx + if (isCalfRaise) -4f * s else 0f
            val footFloor = if (isCalfRaise) floorY - 12f * s else floorY
            val ankleX = baseX
            val ankleY = footFloor - 5f * s - heelLift
            val toePt = Offset(ankleX + 18f * s, footFloor - 3f * s)

            out.ankleR = Offset(ankleX, ankleY)
            out.ankleL = out.ankleR
            out.toeR = toePt
            out.toeL = toePt

            val shDir = dirDown(f.shR)
            val knee = Offset(ankleX - shDir.x * shinLen, ankleY - shDir.y * shinLen)
            val thDir = dirDown(f.thR)
            val hip = Offset(knee.x - thDir.x * thighLen, knee.y - thDir.y * thighLen)
            val torsoDir = dirUp(f.torsoAngleDeg)
            val shoulder = Offset(hip.x + torsoDir.x * torsoLen, hip.y + torsoDir.y * torsoLen)
            val head = Offset(shoulder.x + torsoDir.x * headDist, shoulder.y + torsoDir.y * headDist)

            out.kneeR = knee
            out.kneeL = knee
            out.hipC = hip
            out.hipR = hip
            out.hipL = hip
            out.shoulderC = shoulder
            out.shoulderR = shoulder
            out.shoulderL = shoulder
            out.neck = Offset(shoulder.x + torsoDir.x * 7f * s, shoulder.y + torsoDir.y * 7f * s)
            out.head = head

            val uaDir = dirDown(f.uaR)
            val elbow = Offset(shoulder.x + uaDir.x * upperArmLen, shoulder.y + uaDir.y * upperArmLen)
            val faDir = dirDown(f.faR)
            val wrist = Offset(elbow.x + faDir.x * foreArmLen, elbow.y + faDir.y * foreArmLen)
            out.elbowR = elbow
            out.elbowL = elbow
            out.wristR = wrist
            out.wristL = wrist
        }

        PoseScene.FLOOR_PRONE -> {
            // Plank / Push-up facing RIGHT with toes pinned on floor
            val isPlankHold = seq.frameHints.any { it.label.contains("brace") || it.label.contains("stack") } &&
                f.faR > 45f
            val toe = Offset(cx - 78f * s, floorY - 3f * s)
            val ankle = Offset(toe.x + 2f * s, floorY - 11f * s)
            val shDir = dirDown(f.shR)
            val knee = Offset(ankle.x - shDir.x * shinLen, ankle.y - shDir.y * shinLen)
            val thDir = dirDown(f.thR)
            val hip = Offset(knee.x - thDir.x * thighLen, knee.y - thDir.y * thighLen)
            val torsoDir = dirUp(f.torsoAngleDeg)
            val shoulder = Offset(hip.x + torsoDir.x * torsoLen, hip.y + torsoDir.y * torsoLen)
            val head = Offset(shoulder.x + torsoDir.x * (headDist - 2f * s), shoulder.y + torsoDir.y * (headDist - 2f * s))

            out.toeR = toe
            out.toeL = toe
            out.ankleR = ankle
            out.ankleL = ankle
            out.kneeR = knee
            out.kneeL = knee
            out.hipC = hip
            out.hipR = hip
            out.hipL = hip
            out.shoulderC = shoulder
            out.shoulderR = shoulder
            out.shoulderL = shoulder
            out.neck = Offset(shoulder.x + torsoDir.x * 7f * s, shoulder.y + torsoDir.y * 7f * s)
            out.head = head

            if (isPlankHold) {
                val elbow = Offset(shoulder.x, floorY - 5f * s)
                val wrist = Offset(elbow.x + 30f * s, floorY - 5f * s)
                out.elbowR = elbow
                out.elbowL = elbow
                out.wristR = wrist
                out.wristL = wrist
            } else {
                val hand = Offset(shoulder.x + 4f * s, floorY - 4f * s)
                out.wristR = hand
                out.wristL = hand
                val elbow = solveElbow(shoulder, hand, upperArmLen, foreArmLen, bendDirX = -1f)
                out.elbowR = elbow
                out.elbowL = elbow
            }
        }

        PoseScene.FLOOR_SUPINE -> {
            // Dead bug lying on back, head LEFT, hips RIGHT
            val bodyY = floorY - 12f * s
            val hip = Offset(cx + 12f * s, bodyY)
            val shoulder = Offset(hip.x - torsoLen, bodyY)
            val head = Offset(shoulder.x - (headDist - 3f * s), bodyY - 5f * s)

            out.hipC = hip
            out.hipL = hip
            out.hipR = hip
            out.shoulderC = shoulder
            out.shoulderL = shoulder
            out.shoulderR = shoulder
            out.neck = Offset(shoulder.x - 6f * s, bodyY - 1f * s)
            out.head = head

            val uaL = dirDown(f.uaL)
            val uaR = dirDown(f.uaR)
            out.elbowL = Offset(shoulder.x + uaL.x * upperArmLen, shoulder.y + uaL.y * upperArmLen)
            out.elbowR = Offset(shoulder.x + uaR.x * upperArmLen, shoulder.y + uaR.y * upperArmLen)
            val faL = dirDown(f.faL)
            val faR = dirDown(f.faR)
            out.wristL = Offset(out.elbowL.x + faL.x * foreArmLen, out.elbowL.y + faL.y * foreArmLen)
            out.wristR = Offset(out.elbowR.x + faR.x * foreArmLen, out.elbowR.y + faR.y * foreArmLen)

            val thL = dirDown(f.thL)
            val thR = dirDown(f.thR)
            out.kneeL = Offset(hip.x + thL.x * thighLen, hip.y + thL.y * thighLen)
            out.kneeR = Offset(hip.x + thR.x * thighLen, hip.y + thR.y * thighLen)
            val shL = dirDown(f.shL)
            val shR = dirDown(f.shR)
            out.ankleL = Offset(out.kneeL.x + shL.x * shinLen, out.kneeL.y + shL.y * shinLen)
            out.ankleR = Offset(out.kneeR.x + shR.x * shinLen, out.kneeR.y + shR.y * shinLen)
            out.toeL = Offset(out.ankleL.x + 8f * s, out.ankleL.y - 6f * s)
            out.toeR = Offset(out.ankleR.x + 8f * s, out.ankleR.y - 6f * s)
        }

        PoseScene.BENCH_SUPINE -> {
            // Bench press lying on flat bench, head LEFT, feet planted RIGHT
            val benchY = floorY - 46f * s
            out.benchY = benchY
            val hip = Offset(cx + 12f * s, benchY - 9f * s)
            val shoulder = Offset(hip.x - torsoLen, benchY - 9f * s)
            val head = Offset(shoulder.x - (headDist - 2f * s), benchY - 12f * s)

            out.hipC = hip
            out.hipL = hip
            out.hipR = hip
            out.shoulderC = shoulder
            out.shoulderL = shoulder
            out.shoulderR = shoulder
            out.neck = Offset(shoulder.x - 6f * s, benchY - 10f * s)
            out.head = head

            val knee = Offset(hip.x + 34f * s, benchY - 4f * s)
            val ankle = Offset(knee.x + 8f * s, floorY - 4f * s)
            out.kneeR = knee
            out.kneeL = knee
            out.ankleR = ankle
            out.ankleL = ankle
            out.toeR = Offset(ankle.x + 14f * s, floorY - 3f * s)
            out.toeL = out.toeR

            val ua = dirDown(f.uaR)
            val elbow = Offset(shoulder.x + ua.x * upperArmLen, shoulder.y + ua.y * upperArmLen)
            val fa = dirDown(f.faR)
            val wrist = Offset(elbow.x + fa.x * foreArmLen, elbow.y + fa.y * foreArmLen)
            out.elbowR = elbow
            out.elbowL = elbow
            out.wristR = wrist
            out.wristL = wrist
        }

        PoseScene.SEATED_ROW -> {
            val benchY = floorY - 32f * s
            out.benchY = benchY
            val hip = Offset(cx - 30f * s, benchY - 8f * s)
            val torsoDir = dirUp(f.torsoAngleDeg)
            val shoulder = Offset(hip.x + torsoDir.x * torsoLen, hip.y + torsoDir.y * torsoLen)
            val head = Offset(shoulder.x + torsoDir.x * headDist, shoulder.y + torsoDir.y * headDist)
            val knee = Offset(hip.x + 42f * s, benchY - 10f * s)
            val ankle = Offset(knee.x + 34f * s, benchY + 6f * s)
            val toe = Offset(ankle.x + 8f * s, ankle.y - 12f * s)

            out.hipC = hip
            out.hipL = hip
            out.hipR = hip
            out.shoulderC = shoulder
            out.shoulderL = shoulder
            out.shoulderR = shoulder
            out.neck = Offset(shoulder.x + torsoDir.x * 7f * s, shoulder.y + torsoDir.y * 7f * s)
            out.head = head
            out.kneeR = knee
            out.kneeL = knee
            out.ankleR = ankle
            out.ankleL = ankle
            out.toeR = toe
            out.toeL = toe

            val ua = dirDown(f.uaR)
            val elbow = Offset(shoulder.x + ua.x * upperArmLen, shoulder.y + ua.y * upperArmLen)
            val fa = dirDown(f.faR)
            val wrist = Offset(elbow.x + fa.x * foreArmLen, elbow.y + fa.y * foreArmLen)
            out.elbowR = elbow
            out.elbowL = elbow
            out.wristR = wrist
            out.wristL = wrist
            out.pulleyPt = Offset(w * 0.88f, shoulder.y + 18f * s)
        }
    }
}

private fun interpolatePose(
    frames: List<PoseKeyframe>,
    cycleMs: Float,
    totalDurationMs: Float,
    out: InterpolatedFrame
): Int {
    if (frames.isEmpty()) return 0
    if (frames.size == 1) {
        val f = frames[0]
        out.torsoAngleDeg = f.torsoAngleDeg
        out.uaL = f.upperArmDeg.getOrElse(0) { 0f }
        out.uaR = f.upperArmDeg.getOrElse(1) { out.uaL }
        out.faL = f.forearmDeg.getOrElse(0) { 0f }
        out.faR = f.forearmDeg.getOrElse(1) { out.faL }
        out.thL = f.thighDeg.getOrElse(0) { 0f }
        out.thR = f.thighDeg.getOrElse(1) { out.thL }
        out.shL = f.shinDeg.getOrElse(0) { 0f }
        out.shR = f.shinDeg.getOrElse(1) { out.shL }
        out.headOffsetX = f.headOffsetX
        out.headOffsetY = f.headOffsetY
        return 0
    }
    val clamped = cycleMs.coerceIn(0f, totalDurationMs)
    var acc = 0f
    var fromIdx = 0
    var localT = 0f
    for (i in frames.indices) {
        val dur = frames[i].durationMs.toFloat().coerceAtLeast(16f)
        if (clamped <= acc + dur || i == frames.lastIndex) {
            fromIdx = i
            localT = ((clamped - acc) / dur).coerceIn(0f, 1f)
            break
        }
        acc += dur
    }
    val toIdx = (fromIdx + 1) % frames.size
    val a = frames[fromIdx]
    val b = frames[toIdx]
    val e = easeInOutCubic(localT)

    out.torsoAngleDeg = lerp(a.torsoAngleDeg, b.torsoAngleDeg, e)
    out.uaL = lerp(a.upperArmDeg.getOrElse(0) { 0f }, b.upperArmDeg.getOrElse(0) { 0f }, e)
    out.uaR = lerp(a.upperArmDeg.getOrElse(1) { 0f }, b.upperArmDeg.getOrElse(1) { 0f }, e)
    out.faL = lerp(a.forearmDeg.getOrElse(0) { 0f }, b.forearmDeg.getOrElse(0) { 0f }, e)
    out.faR = lerp(a.forearmDeg.getOrElse(1) { 0f }, b.forearmDeg.getOrElse(1) { 0f }, e)
    out.thL = lerp(a.thighDeg.getOrElse(0) { 0f }, b.thighDeg.getOrElse(0) { 0f }, e)
    out.thR = lerp(a.thighDeg.getOrElse(1) { 0f }, b.thighDeg.getOrElse(1) { 0f }, e)
    out.shL = lerp(a.shinDeg.getOrElse(0) { 0f }, b.shinDeg.getOrElse(0) { 0f }, e)
    out.shR = lerp(a.shinDeg.getOrElse(1) { 0f }, b.shinDeg.getOrElse(1) { 0f }, e)
    out.headOffsetX = lerp(a.headOffsetX, b.headOffsetX, e)
    out.headOffsetY = lerp(a.headOffsetY, b.headOffsetY, e)
    return fromIdx
}

@Composable
fun ExercisePoseCanvas(
    exerciseId: String,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    tempoMultiplier: Float = 1.0f,
    loop: Boolean = true
) {
    val sequence = remember(exerciseId) { ExercisePoseCatalog.resolve(exerciseId) }
    val totalDurationMs = remember(sequence) {
        sequence.frames.sumOf { it.durationMs.coerceAtLeast(16) }.toFloat().coerceAtLeast(100f)
    }

    // Lifecycle awareness so animation pauses on screen lock / app background
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleActive by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleActive = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> false
                else -> isLifecycleActive
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var elapsedMs by remember(exerciseId) { mutableFloatStateOf(0f) }
    var currentFrameIdx by remember(exerciseId) { mutableIntStateOf(0) }

    // Pre-allocated animation buffers — zero allocations inside draw loop
    val interpFrame = remember { InterpolatedFrame() }
    val ghostFrame = remember { InterpolatedFrame() }
    val pose = remember { PoseCache() }
    val ghostPose = remember { PoseCache() }
    val scratchPath = remember { Path() }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(9f, 9f), 0f) }
    val textMeasurer = rememberTextMeasurer()

    LaunchedEffect(exerciseId, isPlaying, isLifecycleActive, tempoMultiplier, loop) {
        if (!isPlaying || !isLifecycleActive) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dtMs = ((nanos - lastNanos) / 1_000_000f).coerceIn(0f, 64f) * tempoMultiplier
                lastNanos = nanos
                val next = elapsedMs + dtMs
                elapsedMs = if (loop) {
                    next % totalDurationMs
                } else {
                    next.coerceAtMost(totalDurationMs)
                }
            }
            if (!loop && elapsedMs >= totalDurationMs) break
        }
    }

    val mint = MaterialTheme.colorScheme.primary
    val bodyPrimary = if (FormFitThemeDefaults.colors.isDark) Color(0xFFE0ECF2) else Color(0xFF23303D)
    val bodySecondary = if (FormFitThemeDefaults.colors.isDark) Color(0xFF8AA1B0) else Color(0xFF6B7C8D)
    val gridColor = FormFitThemeDefaults.colors.borderSubtle
    val surfaceColor = MaterialTheme.colorScheme.surface
    val hintStyle = remember(mint) {
        TextStyle(
            color = mint,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h) / 260f

        // Compute current frame & ghost frame (~180ms behind for crisp motion trail)
        val activeIdx = interpolatePose(sequence.frames, elapsedMs, totalDurationMs, interpFrame)
        val ghostMs = if (loop) {
            (elapsedMs - 200f + totalDurationMs) % totalDurationMs
        } else {
            (elapsedMs - 200f).coerceAtLeast(0f)
        }
        interpolatePose(sequence.frames, ghostMs, totalDurationMs, ghostFrame)

        computePose(sequence, ghostFrame, w, h, ghostPose)
        computePose(sequence, interpFrame, w, h, pose)

        // Subtle studio grid
        val step = w / 8f
        for (i in 1..7) {
            drawLine(
                color = gridColor.copy(alpha = 0.25f),
                start = Offset(i * step, 0f),
                end = Offset(i * step, h),
                strokeWidth = 1f
            )
        }

        // Ground / floor line for grounded scenes
        if (sequence.scene != PoseScene.HANGING_BAR) {
            drawLine(
                color = mint.copy(alpha = 0.36f),
                start = Offset(w * 0.10f, pose.floorY),
                end = Offset(w * 0.90f, pose.floorY),
                strokeWidth = 2.5f * s,
                cap = StrokeCap.Round
            )
        }

        // Ambient radial mint glow behind center of motion
        val glowCenter = Offset((pose.shoulderC.x + pose.hipC.x) * 0.5f, (pose.shoulderC.y + pose.hipC.y) * 0.5f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(mint.copy(alpha = 0.16f), Color.Transparent),
                center = glowCenter,
                radius = minOf(w, h) * 0.44f
            ),
            radius = minOf(w, h) * 0.44f,
            center = glowCenter
        )

        // Draw apparatus / props
        drawSceneProps(sequence, pose, w, h, s, bodySecondary, mint, scratchPath)

        // Draw dashed motion-trail ghost pose
        drawGhostSkeleton(sequence.scene, ghostPose, s, mint.copy(alpha = 0.26f), dashEffect, scratchPath)

        // Draw main skeleton
        drawMainSkeleton(sequence, pose, s, bodyPrimary, bodySecondary, mint, scratchPath)

        // Draw equipment attached to hands (barbell / dumbbells)
        if (sequence.showBarbell) {
            drawBarbell(sequence.scene, pose, s, bodySecondary, mint)
        } else if (sequence.showDumbbells) {
            drawDumbbells(pose, s, bodySecondary, mint)
        }

        // Draw short joint-hint label fading smoothly with frame progression
        drawActiveJointHint(sequence, pose, elapsedMs, activeIdx, s, textMeasurer, hintStyle, surfaceColor, mint)
        currentFrameIdx = activeIdx
    }
}

private fun DrawScope.drawSceneProps(
    sequence: PoseSequence,
    pose: PoseCache,
    w: Float,
    h: Float,
    s: Float,
    metal: Color,
    mint: Color,
    path: Path
) {
    val cx = w * 0.5f
    when (sequence.scene) {
        PoseScene.HANGING_BAR -> {
            // Pull-up bar + subtle vertical guide posts
            drawLine(metal.copy(alpha = 0.45f), Offset(w * 0.18f, 0f), Offset(w * 0.18f, pose.barY), 4f * s)
            drawLine(metal.copy(alpha = 0.45f), Offset(w * 0.82f, 0f), Offset(w * 0.82f, pose.barY), 4f * s)
            drawLine(metal.copy(alpha = 0.88f), Offset(w * 0.15f, pose.barY), Offset(w * 0.85f, pose.barY), 8f * s, StrokeCap.Round)
        }
        PoseScene.BENCH_SUPINE -> {
            // Flat bench pad & legs
            val benchLeft = cx - 80f * s
            val benchW = 112f * s
            drawRoundRect(
                color = metal.copy(alpha = 0.45f),
                topLeft = Offset(benchLeft, pose.benchY),
                size = Size(benchW, 10f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s)
            )
            drawLine(metal.copy(alpha = 0.55f), Offset(benchLeft + 18f * s, pose.benchY + 10f * s), Offset(benchLeft + 18f * s, pose.floorY), 6f * s, StrokeCap.Round)
            drawLine(metal.copy(alpha = 0.55f), Offset(benchLeft + benchW - 18f * s, pose.benchY + 10f * s), Offset(benchLeft + benchW - 18f * s, pose.floorY), 6f * s, StrokeCap.Round)
        }
        PoseScene.SEATED_ROW -> {
            // Bench + cable tower + taut cable line to handle
            drawRoundRect(
                color = metal.copy(alpha = 0.42f),
                topLeft = Offset(pose.hipC.x - 24f * s, pose.benchY),
                size = Size(68f * s, 10f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s)
            )
            drawLine(metal.copy(alpha = 0.5f), Offset(pose.hipC.x - 10f * s, pose.benchY + 10f * s), Offset(pose.hipC.x - 10f * s, pose.floorY), 5f * s)
            drawLine(metal.copy(alpha = 0.5f), Offset(pose.hipC.x + 30f * s, pose.benchY + 10f * s), Offset(pose.hipC.x + 30f * s, pose.floorY), 5f * s)
            // Cable stack
            val tx = pose.pulleyPt.x
            drawLine(metal.copy(alpha = 0.5f), Offset(tx, h * 0.16f), Offset(tx, pose.floorY), 7f * s, StrokeCap.Round)
            drawCircle(metal, 6f * s, pose.pulleyPt)
            drawLine(mint.copy(alpha = 0.65f), pose.pulleyPt, pose.wristR, 2.2f * s)
            // Footplate
            drawLine(metal.copy(alpha = 0.7f), Offset(pose.toeR.x + 4f * s, pose.ankleR.y + 8f * s), Offset(pose.toeR.x + 4f * s, pose.toeR.y - 8f * s), 5f * s, StrokeCap.Round)
        }
        PoseScene.SEATED_PULLDOWN -> {
            // Overhead pulley + curved lat bar + cable
            val topX = cx
            drawLine(metal.copy(alpha = 0.45f), Offset(topX, 0f), Offset(topX, h * 0.08f), 6f * s)
            drawCircle(metal, 5f * s, pose.pulleyPt)
            val barMidY = (pose.wristL.y + pose.wristR.y) * 0.5f
            drawLine(mint.copy(alpha = 0.65f), pose.pulleyPt, Offset(topX, barMidY), 2.4f * s)
            path.reset()
            path.moveTo(pose.wristL.x - 10f * s, pose.wristL.y + 4f * s)
            path.lineTo(pose.wristL.x, pose.wristL.y)
            path.lineTo(pose.wristR.x, pose.wristR.y)
            path.lineTo(pose.wristR.x + 10f * s, pose.wristR.y + 4f * s)
            drawPath(path, metal, style = Stroke(width = 6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            // Seat pad
            drawRoundRect(
                color = metal.copy(alpha = 0.42f),
                topLeft = Offset(cx - 28f * s, pose.benchY),
                size = Size(56f * s, 9f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s)
            )
            drawLine(metal.copy(alpha = 0.5f), Offset(cx, pose.benchY + 9f * s), Offset(cx, pose.floorY), 6f * s)
        }
        PoseScene.CALF_RAISE_SIDE -> {
            // Elevated calf block platform
            drawRoundRect(
                color = metal.copy(alpha = 0.45f),
                topLeft = Offset(pose.ankleR.x + 2f * s, pose.floorY - 12f * s),
                size = Size(32f * s, 12f * s),
                cornerRadius = CornerRadius(3f * s, 3f * s)
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawGhostSkeleton(
    scene: PoseScene,
    g: PoseCache,
    s: Float,
    color: Color,
    dash: PathEffect,
    path: Path
) {
    val isFront = scene == PoseScene.STANDING_FRONT || scene == PoseScene.HANGING_BAR || scene == PoseScene.SEATED_PULLDOWN
    val stroke = Stroke(width = 3.2f * s, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash)
    path.reset()
    path.moveTo(g.shoulderC.x, g.shoulderC.y)
    path.lineTo(g.hipC.x, g.hipC.y)
    if (isFront) {
        path.moveTo(g.shoulderL.x, g.shoulderL.y)
        path.lineTo(g.elbowL.x, g.elbowL.y)
        path.lineTo(g.wristL.x, g.wristL.y)
        path.moveTo(g.shoulderR.x, g.shoulderR.y)
        path.lineTo(g.elbowR.x, g.elbowR.y)
        path.lineTo(g.wristR.x, g.wristR.y)
        path.moveTo(g.hipL.x, g.hipL.y)
        path.lineTo(g.kneeL.x, g.kneeL.y)
        path.lineTo(g.ankleL.x, g.ankleL.y)
        path.moveTo(g.hipR.x, g.hipR.y)
        path.lineTo(g.kneeR.x, g.kneeR.y)
        path.lineTo(g.ankleR.x, g.ankleR.y)
    } else {
        path.moveTo(g.shoulderR.x, g.shoulderR.y)
        path.lineTo(g.elbowR.x, g.elbowR.y)
        path.lineTo(g.wristR.x, g.wristR.y)
        path.moveTo(g.hipR.x, g.hipR.y)
        path.lineTo(g.kneeR.x, g.kneeR.y)
        path.lineTo(g.ankleR.x, g.ankleR.y)
    }
    drawPath(path, color, style = stroke)
    drawCircle(color, radius = 11f * s, center = g.head, style = stroke)
}

private fun DrawScope.drawMainSkeleton(
    sequence: PoseSequence,
    p: PoseCache,
    s: Float,
    bodyColor: Color,
    backLimbColor: Color,
    mint: Color,
    path: Path
) {
    val isFront = sequence.scene == PoseScene.STANDING_FRONT ||
        sequence.scene == PoseScene.HANGING_BAR ||
        sequence.scene == PoseScene.SEATED_PULLDOWN
    val isSupineAlt = sequence.scene == PoseScene.FLOOR_SUPINE
    val limbW = 8.5f * s
    val torsoW = 13.5f * s

    fun limb(a: Offset, b: Offset, c: Color, w: Float = limbW) {
        drawLine(c, a, b, strokeWidth = w, cap = StrokeCap.Round)
    }

    fun jointGlow(pt: Offset, joint: PoseJoint) {
        val active = joint in sequence.activeJoints
        if (active) {
            drawCircle(
                color = mint.copy(alpha = 0.28f),
                radius = 12f * s,
                center = pt
            )
            drawCircle(color = mint, radius = 5.4f * s, center = pt)
        } else {
            drawCircle(color = bodyColor, radius = 4.2f * s, center = pt)
        }
    }

    // Back / left limbs drawn first for clean depth layering
    if (isFront) {
        // Clavicle & pelvis bars
        limb(p.shoulderL, p.shoulderR, bodyColor, 10f * s)
        limb(p.hipL, p.hipR, bodyColor, 10f * s)
        // Torso
        limb(p.shoulderC, p.hipC, bodyColor, torsoW)
        // Left & Right Legs
        limb(p.hipL, p.kneeL, bodyColor)
        limb(p.kneeL, p.ankleL, bodyColor)
        limb(p.ankleL, p.toeL, backLimbColor, 6f * s)
        limb(p.hipR, p.kneeR, bodyColor)
        limb(p.kneeR, p.ankleR, bodyColor)
        limb(p.ankleR, p.toeR, backLimbColor, 6f * s)
        // Left & Right Arms
        limb(p.shoulderL, p.elbowL, mint.copy(alpha = 0.9f))
        limb(p.elbowL, p.wristL, bodyColor)
        limb(p.shoulderR, p.elbowR, mint.copy(alpha = 0.9f))
        limb(p.elbowR, p.wristR, bodyColor)

        jointGlow(p.shoulderL, PoseJoint.SHOULDER_L)
        jointGlow(p.shoulderR, PoseJoint.SHOULDER_R)
        jointGlow(p.elbowL, PoseJoint.ELBOW_L)
        jointGlow(p.elbowR, PoseJoint.ELBOW_R)
        jointGlow(p.wristL, PoseJoint.WRIST_L)
        jointGlow(p.wristR, PoseJoint.WRIST_R)
        jointGlow(p.hipC, PoseJoint.HIP)
        jointGlow(p.kneeL, PoseJoint.KNEE_L)
        jointGlow(p.kneeR, PoseJoint.KNEE_R)
    } else if (isSupineAlt) {
        // Dead bug: background L limbs slightly dimmed, foreground R limbs bright
        limb(p.shoulderL, p.elbowL, backLimbColor.copy(alpha = 0.65f))
        limb(p.elbowL, p.wristL, backLimbColor.copy(alpha = 0.65f))
        limb(p.hipL, p.kneeL, backLimbColor.copy(alpha = 0.65f))
        limb(p.kneeL, p.ankleL, backLimbColor.copy(alpha = 0.65f))
        limb(p.ankleL, p.toeL, backLimbColor.copy(alpha = 0.55f), 5.5f * s)

        limb(p.shoulderC, p.hipC, bodyColor, torsoW)

        limb(p.shoulderR, p.elbowR, mint.copy(alpha = 0.92f))
        limb(p.elbowR, p.wristR, bodyColor)
        limb(p.hipR, p.kneeR, mint.copy(alpha = 0.92f))
        limb(p.kneeR, p.ankleR, bodyColor)
        limb(p.ankleR, p.toeR, bodyColor, 6f * s)

        jointGlow(p.shoulderR, PoseJoint.SHOULDER_R)
        jointGlow(p.wristL, PoseJoint.WRIST_L)
        jointGlow(p.wristR, PoseJoint.WRIST_R)
        jointGlow(p.hipC, PoseJoint.HIP)
        jointGlow(p.kneeR, PoseJoint.KNEE_R)
        jointGlow(p.kneeL, PoseJoint.KNEE_L)
    } else {
        // Side view: back-leg & back-arm subtle shadow silhouette
        limb(p.shoulderC, p.hipC, bodyColor, torsoW)
        limb(p.hipR, p.kneeR, bodyColor)
        limb(p.kneeR, p.ankleR, bodyColor)
        limb(p.ankleR, p.toeR, bodyColor, 6.5f * s)

        limb(p.shoulderR, p.elbowR, mint.copy(alpha = 0.92f))
        limb(p.elbowR, p.wristR, bodyColor)

        jointGlow(p.hipC, PoseJoint.HIP)
        jointGlow(p.kneeR, PoseJoint.KNEE_R)
        jointGlow(p.ankleR, PoseJoint.ANKLE_R)
        jointGlow(p.shoulderR, PoseJoint.SHOULDER_R)
        jointGlow(p.elbowR, PoseJoint.ELBOW_R)
        jointGlow(p.wristR, PoseJoint.WRIST_R)
    }

    // Hands
    drawCircle(mint, radius = 4.6f * s, center = p.wristR)
    if (isFront || isSupineAlt) {
        drawCircle(if (isSupineAlt) backLimbColor else mint, radius = 4.6f * s, center = p.wristL)
    }

    // Neck & Head
    limb(p.shoulderC, p.neck, bodyColor, 7f * s)
    drawCircle(color = bodyColor, radius = 14.5f * s, center = p.head)
    drawCircle(color = mint.copy(alpha = 0.3f), radius = 14.5f * s, center = p.head, style = Stroke(1.6f * s))
    // Keep unused path reference zero-cost
    path.reset()
}

private fun DrawScope.drawBarbell(
    scene: PoseScene,
    p: PoseCache,
    s: Float,
    metal: Color,
    mint: Color
) {
    val isFront = scene == PoseScene.STANDING_FRONT
    if (isFront) {
        val barY = (p.wristL.y + p.wristR.y) * 0.5f
        val leftX = p.wristL.x - 24f * s
        val rightX = p.wristR.x + 24f * s
        drawLine(metal, Offset(leftX, barY), Offset(rightX, barY), 5f * s, StrokeCap.Round)
        drawRoundRect(mint.copy(alpha = 0.85f), Offset(leftX - 8f * s, barY - 14f * s), Size(8f * s, 28f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(mint.copy(alpha = 0.85f), Offset(rightX, barY - 14f * s), Size(8f * s, 28f * s), CornerRadius(3f * s, 3f * s))
    } else {
        // Side-view barbell plate cross section centered on wrist
        drawCircle(metal.copy(alpha = 0.85f), radius = 13f * s, center = p.wristR)
        drawCircle(mint, radius = 13f * s, center = p.wristR, style = Stroke(2.4f * s))
        drawCircle(bodyPlateCore, radius = 3.5f * s, center = p.wristR)
    }
}

private val bodyPlateCore = Color(0xFF0A0E13)

private fun DrawScope.drawDumbbells(
    p: PoseCache,
    s: Float,
    metal: Color,
    mint: Color
) {
    fun bell(pt: Offset) {
        drawRoundRect(metal, Offset(pt.x - 7f * s, pt.y - 4f * s), Size(14f * s, 8f * s), CornerRadius(3f * s, 3f * s))
        drawCircle(mint, radius = 4f * s, center = pt)
    }
    bell(p.wristL)
    bell(p.wristR)
}

private fun DrawScope.drawActiveJointHint(
    sequence: PoseSequence,
    p: PoseCache,
    elapsedMs: Float,
    activeIdx: Int,
    s: Float,
    textMeasurer: TextMeasurer,
    style: TextStyle,
    surfaceColor: Color,
    mint: Color
) {
    val hint = sequence.frameHints.firstOrNull { it.frameIndex == activeIdx }
        ?: sequence.frameHints.minByOrNull { kotlin.math.abs(it.frameIndex - activeIdx) }
        ?: return

    // Compute smooth fade-in / fade-out within the active frame window
    var acc = 0f
    var frameStart = 0f
    var frameDur = 1f
    for (i in sequence.frames.indices) {
        val d = sequence.frames[i].durationMs.toFloat().coerceAtLeast(16f)
        if (i == activeIdx) {
            frameStart = acc
            frameDur = d
            break
        }
        acc += d
    }
    val localT = ((elapsedMs - frameStart) / frameDur).coerceIn(0f, 1f)
    val hintAlpha = when {
        hint.frameIndex != activeIdx -> 0.55f
        localT < 0.2f -> localT / 0.2f
        localT > 0.8f -> (1f - localT) / 0.2f
        else -> 1f
    }.coerceIn(0f, 1f)

    if (hintAlpha <= 0.05f) return

    val anchor = p.jointOffset(hint.joint)
    val measured = textMeasurer.measure(hint.label, style)
    val padH = 8f * s
    val padV = 3f * s
    val pillW = measured.size.width + padH * 2f
    val pillH = measured.size.height + padV * 2f

    var left = anchor.x + hint.offsetX * s - pillW * 0.5f
    var top = anchor.y + hint.offsetY * s - pillH * 0.5f
    left = left.coerceIn(8f * s, (size.width - pillW - 8f * s).coerceAtLeast(8f * s))
    top = top.coerceIn(8f * s, (size.height - pillH - 8f * s).coerceAtLeast(8f * s))

    drawRoundRect(
        color = surfaceColor.copy(alpha = 0.86f * hintAlpha),
        topLeft = Offset(left, top),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
    )
    drawRoundRect(
        color = mint.copy(alpha = 0.45f * hintAlpha),
        topLeft = Offset(left, top),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f),
        style = Stroke(1f)
    )
    drawText(
        textLayoutResult = measured,
        color = MintPrimary.copy(alpha = hintAlpha),
        topLeft = Offset(left + padH, top + padV)
    )
}
