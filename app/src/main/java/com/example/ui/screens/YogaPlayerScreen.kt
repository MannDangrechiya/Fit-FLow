package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveYogaState
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FormatUtils
import com.example.ui.components.MuscleChip
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.OnMint
import com.example.ui.theme.YogaAqua

@Composable
fun YogaPlayerScreen(
    state: ActiveYogaState,
    isSpeaking: Boolean,
    voiceEnabled: Boolean,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    onToggleCoach: (String) -> Unit,
    onExit: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        val old = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = old }
    }
    BackHandler { onExit() }

    val pose = state.currentPose
    val breath = pose?.biomechanics?.breath
    val cycleMs = ((breath?.cycleSeconds ?: 8) * 1000).coerceIn(4000, 14000)

    val breathTransition = rememberInfiniteTransition(label = "yoga_breath_halo")
    val breathProgress by breathTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_cycle"
    )

    val inhaleRatio = (breath?.inhaleSec?.toFloat() ?: 4f) / (breath?.cycleSeconds?.toFloat() ?: 8f)
    val holdRatio = (breath?.holdSec?.toFloat() ?: 1f) / (breath?.cycleSeconds?.toFloat() ?: 8f)
    val breathLabel = when {
        state.isPaused -> "Paused"
        breathProgress < inhaleRatio -> "Inhale slowly"
        breathProgress < inhaleRatio + holdRatio -> "Hold softly"
        else -> "Exhale & melt"
    }
    val ringScale = when {
        state.isPaused -> 0.94f
        breathProgress < inhaleRatio -> 0.80f + (breathProgress / inhaleRatio.coerceAtLeast(0.05f)) * 0.28f
        breathProgress < inhaleRatio + holdRatio -> 1.08f
        else -> 1.08f - ((breathProgress - inhaleRatio - holdRatio) / (1f - inhaleRatio - holdRatio).coerceAtLeast(0.05f)) * 0.28f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = state.overallProgress,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "yoga_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071314), MaterialTheme.colorScheme.background, Color(0xFF061618))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit, modifier = Modifier.testTag("yoga_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close yoga flow", tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(state.flowName, style = MaterialTheme.typography.labelMedium, color = FormFitThemeDefaults.colors.textSecondary)
                        Text(
                            "${state.currentPoseIndex + 1}/${state.poses.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = YogaAqua
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = YogaAqua,
                        trackColor = FormFitThemeDefaults.colors.borderSubtle,
                        strokeCap = StrokeCap.Round
                    )
                }
                if (pose != null && voiceEnabled) {
                    IconButton(onClick = { onToggleCoach(pose.coachScript) }) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                            contentDescription = "Yoga voice guidance",
                            tint = if (isSpeaking) YogaAqua else FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (pose != null) {
                Text(
                    text = pose.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pose.sanskritName + if (pose.isBilateral) {
                        if (state.currentSide == 0) " · Right side" else " · Left side"
                    } else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = YogaAqua
                )

                // Breath Pacing Expanding Halo
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .graphicsLayer {
                                scaleX = ringScale
                                scaleY = ringScale
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(YogaAqua.copy(alpha = 0.28f), YogaAqua.copy(alpha = 0.06f), Color.Transparent)
                                )
                            )
                    )
                    Canvas(modifier = Modifier.size(220.dp)) {
                        drawCircle(
                            color = YogaAqua.copy(alpha = 0.24f),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        val sweep = (state.remainingSeconds.toFloat() / state.totalPoseSeconds.coerceAtLeast(1)) * 360f
                        drawArc(
                            color = YogaAqua,
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedContent(
                            targetState = breathLabel,
                            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
                            label = "breath_label"
                        ) { label ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Air, contentDescription = null, tint = YogaAqua, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(label, style = MaterialTheme.typography.labelLarge, color = YogaAqua)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${state.remainingSeconds}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text("seconds", style = MaterialTheme.typography.labelSmall, color = FormFitThemeDefaults.colors.textSecondary)
                    }
                }

                // Active muscles & top posture cue
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pose.biomechanics.activations.take(3).forEach { act ->
                                MuscleChip(label = "${act.muscle.label} ${act.peakPercent}%", highlighted = true)
                            }
                        }
                        Text(
                            text = pose.alignmentTips.firstOrNull().orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pause / Next controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onTogglePause,
                        modifier = Modifier.weight(1f).height(54.dp).testTag("yoga_pause_button"),
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(1.dp, YogaAqua.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = null,
                            tint = YogaAqua
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.isPaused) "Resume" else "Pause", color = YogaAqua)
                    }
                    Button(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f).height(54.dp).testTag("yoga_next_button"),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = YogaAqua, contentColor = OnMint)
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Next Pose", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        ConfettiBurstOverlay(trigger = state.isFinished)

        if (state.isFinished) {
            AlertDialog(
                onDismissRequest = onExit,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                icon = {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(YogaAqua.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Spa, contentDescription = null, tint = YogaAqua, modifier = Modifier.size(30.dp))
                    }
                },
                title = { Text("Flow complete", style = MaterialTheme.typography.headlineSmall) },
                text = {
                    Text(
                        "Namaste. You completed ${state.flowName} (${state.poses.size} poses) in ${FormatUtils.formatDuration(state.elapsedSeconds)}.",
                        textAlign = TextAlign.Center,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = YogaAqua, contentColor = OnMint),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
