package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Difficulty
import com.example.model.Exercise
import com.example.model.ExerciseCategory
import com.example.model.VisualGuideType
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyInfo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ProgressRing(
    completed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp
) {
    val safeTarget = target.coerceAtLeast(1)
    val rawProgress = (completed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progress_ring"
    )
    val primary = MaterialTheme.colorScheme.primary
    val track = FormFitThemeDefaults.colors.borderSubtle

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to MintSecondary,
                        0.5f to primary,
                        1f to MintSecondary
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completed/$safeTarget",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "done",
                style = MaterialTheme.typography.labelSmall,
                color = FormFitThemeDefaults.colors.textSecondary
            )
        }
    }
}

@Composable
fun StreakBadgeCard(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AmberStreak.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak flame",
                    tint = AmberStreak,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (streakDays == 1) "1-day streak" else "$streakDays-day streak",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (streakDays > 0) "Keep the momentum alive" else "Finish a session to start",
                    style = MaterialTheme.typography.labelMedium,
                    color = FormFitThemeDefaults.colors.textSecondary
                )
            }
        }
    }
}

@Composable
fun MuscleChip(
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val bg = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        FormFitThemeDefaults.colors.surfaceElevated
    }
    val fg = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        FormFitThemeDefaults.colors.textSecondary
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else FormFitThemeDefaults.colors.borderSubtle
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun ExerciseCard(
    exercise: Exercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onToggleBookmark: (() -> Unit)? = null
) {
    val icon: ImageVector = when (exercise.category) {
        ExerciseCategory.UPPER -> Icons.Rounded.FitnessCenter
        ExerciseCategory.CORE -> Icons.Rounded.SelfImprovement
        ExerciseCategory.LOWER -> Icons.AutoMirrored.Rounded.DirectionsRun
        ExerciseCategory.ALL -> Icons.Rounded.AccessibilityNew
    }

    val diffColor = when (exercise.difficulty) {
        Difficulty.BEGINNER -> MintPrimary
        Difficulty.INTERMEDIATE -> AmberStreak
        Difficulty.ADVANCED -> ErrorCoral
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = exercise.category.label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exercise.muscleGroup,
                    style = MaterialTheme.typography.labelMedium,
                    color = FormFitThemeDefaults.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${exercise.sets} sets × ${exercise.reps}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(FormFitThemeDefaults.colors.textTertiary)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(diffColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = exercise.difficulty.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }
            }

            if (onToggleBookmark != null) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_toggle_${exercise.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save exercise",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else FormFitThemeDefaults.colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open exercise",
                tint = FormFitThemeDefaults.colors.textSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun KinematicFormVisualizer(
    guideType: VisualGuideType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "kinematic_guide")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    // Smooth cosine 0 -> 1 -> 0 cycle
    val t = ((1f - cos(phase * 2f * PI.toFloat())) / 2f).coerceIn(0f, 1f)
    val tempoLabel = when {
        phase < 0.42f -> "Concentric"
        phase < 0.56f -> "Hold & Squeeze"
        else -> "Controlled Return"
    }

    val mint = MaterialTheme.colorScheme.primary
    val bodyColor = if (FormFitThemeDefaults.colors.isDark) Color(0xFFD6E2EA) else Color(0xFF283440)
    val gridColor = FormFitThemeDefaults.colors.borderSubtle

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle floor/grid lines
            val step = w / 8f
            for (i in 1..7) {
                drawLine(
                    color = gridColor.copy(alpha = 0.35f),
                    start = Offset(i * step, 0f),
                    end = Offset(i * step, h),
                    strokeWidth = 1f
                )
            }
            val floorY = h * 0.84f
            drawLine(
                color = mint.copy(alpha = 0.35f),
                start = Offset(w * 0.14f, floorY),
                end = Offset(w * 0.86f, floorY),
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )

            // Ambient radial mint glow behind active joints
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(mint.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = h * 0.42f
                ),
                radius = h * 0.42f,
                center = Offset(cx, cy)
            )

            val limb = Stroke(width = 11f, cap = StrokeCap.Round)
            val thinDash = Stroke(
                width = 3f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )

            fun joint(x: Float, y: Float, active: Boolean = false) {
                drawCircle(
                    color = if (active) mint else bodyColor,
                    radius = if (active) 9f else 6f,
                    center = Offset(x, y)
                )
            }

            when (guideType) {
                VisualGuideType.PULL_VERTICAL -> {
                    val barY = h * 0.18f
                    drawLine(bodyColor.copy(alpha = 0.6f), Offset(w * 0.25f, barY), Offset(w * 0.75f, barY), 10f, StrokeCap.Round)
                    val bodyOffset = (1f - t) * h * 0.19f
                    val headY = h * 0.31f + bodyOffset
                    val shY = headY + 24f
                    val hipY = shY + h * 0.22f
                    // Trajectory arrows
                    drawLine(mint.copy(alpha = 0.45f), Offset(cx - 88f, h * 0.30f), Offset(cx - 88f, h * 0.56f), 3f)
                    // Torso
                    drawLine(bodyColor, Offset(cx, shY), Offset(cx, hipY), strokeWidth = 14f, cap = StrokeCap.Round)
                    // Arms to bar
                    val handL = Offset(cx - 56f, barY)
                    val handR = Offset(cx + 56f, barY)
                    val elbowL = Offset(cx - 64f - (1f - t) * -10f, (shY + barY) / 2f + t * 24f)
                    val elbowR = Offset(cx + 64f + (1f - t) * -10f, (shY + barY) / 2f + t * 24f)
                    drawLine(mint, Offset(cx - 26f, shY), elbowL, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, elbowL, handL, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx + 26f, shY), elbowR, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, elbowR, handR, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx - 28f, shY), Offset(cx + 28f, shY), strokeWidth = 12f, cap = StrokeCap.Round)
                    // Legs slightly bent
                    drawLine(bodyColor, Offset(cx - 12f, hipY), Offset(cx - 16f, hipY + 46f), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx + 12f, hipY), Offset(cx + 16f, hipY + 46f), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 18f, Offset(cx, headY))
                    joint(cx - 26f, shY, true)
                    joint(cx + 26f, shY, true)
                }

                VisualGuideType.RAISE_LATERAL -> {
                    val shY = h * 0.36f
                    val hipY = h * 0.60f
                    val angle = (15f + t * 72f) * (PI.toFloat() / 180f)
                    val armLen = h * 0.25f
                    drawCircle(mint.copy(alpha = 0.22f), radius = armLen, center = Offset(cx, shY), style = thinDash)
                    drawLine(bodyColor, Offset(cx, shY), Offset(cx, hipY), strokeWidth = 16f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx - 28f, shY), Offset(cx + 28f, shY), strokeWidth = 12f, cap = StrokeCap.Round)
                    val lx = cx - 28f - sin(angle) * armLen
                    val ly = shY + cos(angle) * armLen
                    val rx = cx + 28f + sin(angle) * armLen
                    val ry = shY + cos(angle) * armLen
                    drawLine(mint, Offset(cx - 28f, shY), Offset(lx, ly), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx + 28f, shY), Offset(rx, ry), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(mint, 11f, Offset(lx, ly))
                    drawCircle(mint, 11f, Offset(rx, ry))
                    drawLine(bodyColor, Offset(cx - 14f, hipY), Offset(cx - 20f, floorY - 4f), strokeWidth = 11f, cap = StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx + 14f, hipY), Offset(cx + 20f, floorY - 4f), strokeWidth = 11f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 19f, Offset(cx, shY - 30f))
                    joint(cx - 28f, shY, true)
                    joint(cx + 28f, shY, true)
                }

                VisualGuideType.PRESS_OVERHEAD -> {
                    val shY = h * 0.44f
                    val hipY = h * 0.65f
                    val handY = h * 0.42f - t * h * 0.25f
                    drawLine(mint.copy(alpha = 0.35f), Offset(cx - 72f, handY), Offset(cx + 72f, handY), 8f, StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx, shY), Offset(cx, hipY), strokeWidth = 16f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx - 28f, shY), Offset(cx + 28f, shY), strokeWidth = 12f, cap = StrokeCap.Round)
                    val elbowL = Offset(cx - 48f + t * 14f, (shY + handY) / 2f + (1f - t) * 18f)
                    val elbowR = Offset(cx + 48f - t * 14f, (shY + handY) / 2f + (1f - t) * 18f)
                    drawLine(mint, Offset(cx - 28f, shY), elbowL, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, elbowL, Offset(cx - 42f, handY), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, Offset(cx + 28f, shY), elbowR, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, elbowR, Offset(cx + 42f, handY), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx - 14f, hipY), Offset(cx - 20f, floorY - 4f), strokeWidth = 11f, cap = StrokeCap.Round)
                    drawLine(bodyColor, Offset(cx + 14f, hipY), Offset(cx + 20f, floorY - 4f), strokeWidth = 11f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 18f, Offset(cx, shY - 30f))
                    joint(cx - 28f, shY, true)
                    joint(cx + 28f, shY, true)
                }

                VisualGuideType.SQUAT -> {
                    val drop = t * h * 0.16f
                    val hip = Offset(cx + t * 24f, h * 0.56f + drop)
                    val knee = Offset(cx - t * 22f, h * 0.70f + drop * 0.25f)
                    val ankle = Offset(cx, floorY - 4f)
                    val sh = Offset(cx - t * 18f, h * 0.34f + drop * 1.1f)
                    drawLine(mint.copy(alpha = 0.3f), Offset(cx - 60f, h * 0.70f), Offset(cx + 60f, h * 0.70f), 2f)
                    drawLine(bodyColor, sh, hip, strokeWidth = 14f, cap = StrokeCap.Round)
                    drawLine(mint, hip, knee, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(bodyColor, knee, ankle, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(bodyColor, sh, Offset(sh.x - 54f * (0.4f + t * 0.6f), sh.y + 12f), strokeWidth = 9f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 18f, Offset(sh.x - 2f, sh.y - 26f))
                    joint(hip.x, hip.y, true)
                    joint(knee.x, knee.y, true)
                }

                VisualGuideType.HINGE -> {
                    val hip = Offset(cx + t * 28f, h * 0.55f)
                    val sh = Offset(cx - t * 62f, h * 0.33f + t * h * 0.18f)
                    val knee = Offset(cx + 4f, h * 0.70f)
                    val ankle = Offset(cx, floorY - 4f)
                    val hand = Offset(sh.x + t * 10f, sh.y + h * 0.23f)
                    drawLine(mint, sh, hip, strokeWidth = 14f, cap = StrokeCap.Round)
                    drawLine(mint, hip, knee, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(bodyColor, knee, ankle, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(bodyColor, sh, hand, strokeWidth = 9f, cap = StrokeCap.Round)
                    drawCircle(mint, 12f, hand)
                    drawCircle(bodyColor, 18f, Offset(sh.x - 10f, sh.y - 24f))
                    joint(hip.x, hip.y, true)
                }

                VisualGuideType.PUSH_HORIZONTAL -> {
                    val drop = t * 34f
                    val ankle = Offset(cx + 88f, floorY - 4f)
                    val hip = Offset(cx + 12f, floorY - 58f + drop * 0.55f)
                    val sh = Offset(cx - 64f, floorY - 76f + drop)
                    val hand = Offset(cx - 64f, floorY - 4f)
                    val elbow = Offset(cx - 50f + t * 18f, (sh.y + hand.y) / 2f)
                    drawLine(bodyColor, ankle, hip, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(mint, hip, sh, strokeWidth = 14f, cap = StrokeCap.Round)
                    drawLine(mint, sh, elbow, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, elbow, hand, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 16f, Offset(sh.x - 24f, sh.y - 8f))
                    joint(sh.x, sh.y, true)
                }

                VisualGuideType.ROW_HORIZONTAL -> {
                    val torsoLean = 1f - t * 0.12f
                    val hip = Offset(cx + 22f, floorY - 38f)
                    val sh = Offset(cx + 22f - (1f - torsoLean) * 20f, floorY - 122f)
                    val handX = cx - 64f + t * 72f
                    val handY = floorY - 82f
                    drawLine(bodyColor, Offset(cx - 90f, handY), Offset(handX, handY), strokeWidth = 4f)
                    drawLine(bodyColor, hip, Offset(cx - 68f, floorY - 22f), strokeWidth = 11f, cap = StrokeCap.Round)
                    drawLine(mint, hip, sh, strokeWidth = 15f, cap = StrokeCap.Round)
                    drawLine(mint, sh, Offset(handX, handY), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 17f, Offset(sh.x + 2f, sh.y - 26f))
                    joint(sh.x, sh.y, true)
                    joint(handX, handY, true)
                }

                VisualGuideType.PLANK_HOLD -> {
                    val pulse = 1f + t * 0.04f
                    val ankle = Offset(cx + 94f, floorY - 6f)
                    val hip = Offset(cx + 6f, floorY - 46f * pulse)
                    val sh = Offset(cx - 72f, floorY - 50f)
                    val elbow = Offset(cx - 72f, floorY - 6f)
                    val hand = Offset(cx - 102f, floorY - 6f)
                    drawLine(bodyColor, ankle, hip, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(mint, hip, sh, strokeWidth = 16f, cap = StrokeCap.Round)
                    drawLine(bodyColor, sh, elbow, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, elbow, hand, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 16f, Offset(sh.x - 26f, sh.y - 6f))
                    drawCircle(mint.copy(alpha = 0.25f + t * 0.25f), 26f, Offset((hip.x + sh.x) / 2f, (hip.y + sh.y) / 2f))
                }

                VisualGuideType.CORE_ALTERNATING -> {
                    val floor = floorY - 8f
                    val hip = Offset(cx, floor)
                    val sh = Offset(cx - 64f, floor - 2f)
                    drawLine(mint, sh, hip, strokeWidth = 14f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 16f, Offset(sh.x - 22f, floor - 10f))
                    val knee = Offset(cx + 10f + t * 44f, floor - 42f + t * 28f)
                    val foot = Offset(cx + 42f + t * 52f, floor - 42f + t * 34f)
                    val hand = Offset(cx - 66f - t * 44f, floor - 62f + t * 46f)
                    drawLine(mint, hip, knee, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(bodyColor, knee, foot, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(mint, sh, hand, strokeWidth = 9f, cap = StrokeCap.Round)
                    joint(knee.x, knee.y, true)
                    joint(hand.x, hand.y, true)
                }

                VisualGuideType.CALF_RAISE -> {
                    val lift = t * 26f
                    val ankle = Offset(cx, floorY - 12f - lift)
                    val toe = Offset(cx + 22f, floorY - 4f)
                    val hip = Offset(cx, h * 0.48f - lift)
                    val sh = Offset(cx, h * 0.26f - lift)
                    drawLine(bodyColor, sh, hip, strokeWidth = 14f, cap = StrokeCap.Round)
                    drawLine(mint, hip, ankle, strokeWidth = 13f, cap = StrokeCap.Round)
                    drawLine(bodyColor, ankle, toe, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawCircle(bodyColor, 18f, Offset(sh.x, sh.y - 26f))
                    joint(ankle.x, ankle.y, true)
                    drawCircle(mint.copy(alpha = 0.25f + t * 0.3f), 18f, Offset(cx - 4f, (hip.y + ankle.y) / 2f + 22f))
                }
            }
        }

        // Tempo chip overlay
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tempoLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun VTaperSilhouette(
    shoulderCm: Float,
    hipCm: Float,
    modifier: Modifier = Modifier
) {
    val ratio = if (hipCm > 0f) shoulderCm / hipCm else 1f
    val mint = MaterialTheme.colorScheme.primary
    val isGoalMet = ratio >= 1.4f
    val accent = if (isGoalMet) mint else AmberStreak

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        val topY = h * 0.16f
        val waistY = h * 0.68f
        val hipY = h * 0.88f

        val hipHalf = (w * 0.20f) * (hipCm / 86f).coerceIn(0.75f, 1.3f)
        val shoulderHalf = (hipHalf * ratio).coerceIn(w * 0.18f, w * 0.45f)
        val idealShoulderHalf = (hipHalf * 1.4f).coerceIn(w * 0.20f, w * 0.46f)

        // Ideal 1.4x guide triangle dashed
        val idealPath = Path().apply {
            moveTo(cx - idealShoulderHalf, topY)
            lineTo(cx + idealShoulderHalf, topY)
            lineTo(cx + hipHalf, waistY)
            lineTo(cx - hipHalf, waistY)
            close()
        }
        drawPath(
            path = idealPath,
            color = mint.copy(alpha = 0.28f),
            style = Stroke(
                width = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        )

        // Actual V-taper body shape
        val actualPath = Path().apply {
            moveTo(cx - shoulderHalf, topY)
            lineTo(cx + shoulderHalf, topY)
            lineTo(cx + hipHalf * 0.92f, waistY)
            lineTo(cx + hipHalf, hipY)
            lineTo(cx - hipHalf, hipY)
            lineTo(cx - hipHalf * 0.92f, waistY)
            close()
        }
        drawPath(
            path = actualPath,
            brush = Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.08f))
            )
        )
        drawPath(
            path = actualPath,
            color = accent,
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Shoulder width line
        drawCircle(accent, 6f, Offset(cx - shoulderHalf, topY))
        drawCircle(accent, 6f, Offset(cx + shoulderHalf, topY))
        // Hip width dots
        drawCircle(mint.copy(alpha = 0.7f), 5f, Offset(cx - hipHalf, hipY))
        drawCircle(mint.copy(alpha = 0.7f), 5f, Offset(cx + hipHalf, hipY))
    }
}

private data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val rotationSpeed: Float,
    val color: Color
)

@Composable
fun ConfettiBurstOverlay(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger) return

    val particles = remember {
        val palette = listOf(MintPrimary, MintSecondary, Color.White, AmberStreak, SkyInfo)
        List(70) {
            ConfettiParticle(
                startX = Random.nextFloat() * 0.4f + 0.3f,
                startY = 0.15f + Random.nextFloat() * 0.1f,
                vx = (Random.nextFloat() - 0.5f) * 1.1f,
                vy = -Random.nextFloat() * 0.55f - 0.1f,
                size = 8f + Random.nextFloat() * 10f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 720f,
                color = palette[Random.nextInt(palette.size)]
            )
        }
    }

    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2000, easing = LinearEasing))
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val alpha = (1f - (t - 0.65f).coerceAtLeast(0f) / 0.35f).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = (p.startX + p.vx * t) * size.width
            val y = (p.startY + p.vy * t + 1.05f * t * t) * size.height
            rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(x - p.size / 2f, y - p.size / 3f),
                    size = Size(p.size, p.size * 0.62f)
                )
            }
        }
    }
}
