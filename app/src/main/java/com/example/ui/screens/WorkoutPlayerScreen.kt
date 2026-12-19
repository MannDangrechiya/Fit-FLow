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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SkipNext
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveWorkoutState
import com.example.model.Exercise
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.FormatUtils
import com.example.ui.components.MuscleChip
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSecondary

@Composable
fun WorkoutPlayerScreen(
    state: ActiveWorkoutState,
    isSpeaking: Boolean,
    voiceEnabled: Boolean,
    onCompleteSet: () -> Unit,
    onAddRest: () -> Unit,
    onSkipRest: () -> Unit,
    onToggleCoach: (Exercise) -> Unit,
    onExit: () -> Unit,
    onFinishToProgress: () -> Unit
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    var showExitConfirm by remember { mutableStateOf(false) }

    // Keep screen awake during active workout
    DisposableEffect(view) {
        val oldKeepScreenOn = view.keepScreenOn
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = oldKeepScreenOn
        }
    }

    BackHandler(enabled = !state.isFinished) {
        showExitConfirm = true
    }

    val exercise = state.currentExercise
    val animatedProgress by animateFloatAsState(
        targetValue = state.overallProgress,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "workout_overall_progress"
    )

    val infinite = rememberInfiniteTransition(label = "halo_pulse")
    val haloScale by infinite.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        MaterialTheme.colorScheme.background
                    )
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
            // Top bar + overall linear progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (state.isFinished) onExit() else showExitConfirm = true
                    },
                    modifier = Modifier.testTag("workout_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit workout",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.routineName,
                            style = MaterialTheme.typography.labelMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                        Text(
                            text = FormatUtils.formatDuration(state.elapsedSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = FormFitThemeDefaults.colors.borderSubtle,
                        strokeCap = StrokeCap.Round
                    )
                }
                if (exercise != null && voiceEnabled) {
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = { onToggleCoach(exercise) },
                        modifier = Modifier.testTag("workout_voice_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                            contentDescription = "Voice coaching cue",
                            tint = if (isSpeaking) MaterialTheme.colorScheme.primary
                            else FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (exercise != null) {
                Text(
                    text = if (state.isResting) "Rest & Recover" else exercise.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                MuscleChip(
                    label = if (state.isResting) {
                        val isLastSet = state.currentSet >= exercise.sets
                        val nextLabel = if (isLastSet) {
                            state.exercises.getOrNull(state.currentExerciseIndex + 1)?.name ?: "Finish"
                        } else {
                            "Set ${state.currentSet + 1} · ${exercise.name}"
                        }
                        "Next: $nextLabel"
                    } else exercise.muscleGroup,
                    highlighted = !state.isResting
                )

                val bio = remember(exercise.id) { com.example.data.FullExerciseCatalog.biomechanicsFor(exercise) }
                if (!state.isResting) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bio.activations.take(2).forEach { act ->
                            MuscleChip(label = "${act.muscle.label} ${act.peakPercent}%", highlighted = false)
                        }
                    }
                }

                // Center 240.dp circular halo (Reps OR Rest countdown)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isResting) {
                        RestHalo(
                            remainingSeconds = state.restRemainingSeconds,
                            totalSeconds = state.restTotalSeconds.coerceAtLeast(1)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .graphicsLayer {
                                    scaleX = haloScale
                                    scaleY = haloScale
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                            Color.Transparent
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(204.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        brush = Brush.sweepGradient(
                                            listOf(MintPrimary, MintSecondary, MintPrimary)
                                        ),
                                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "TARGET REPS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FormFitThemeDefaults.colors.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = exercise.reps,
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = if (exercise.reps.length > 6) 30.sp else 40.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Set ${state.currentSet} of ${exercise.sets}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // Action controls
                if (state.isResting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onAddRest,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("rest_add_15_button"),
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("15 sec")
                        }
                        Button(
                            onClick = onSkipRest,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("skip_rest_button"),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Skip Rest", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCompleteSet()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("complete_set_button"),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val isFinal = state.currentSet >= exercise.sets &&
                            state.currentExerciseIndex >= state.exercises.lastIndex
                        Text(
                            text = if (isFinal) "Finish Workout" else "Complete Set",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Bottom 3 stats row
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PlayerStat(label = "Set", value = "${state.currentSet}/${exercise.sets}")
                        PlayerStat(label = "Reps", value = exercise.reps)
                        PlayerStat(
                            label = "Exercise",
                            value = "${state.currentExerciseIndex + 1}/${state.exercises.size}"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Confetti burst on finish
        ConfettiBurstOverlay(trigger = state.isFinished)

        if (state.isFinished) {
            AlertDialog(
                onDismissRequest = onExit,
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                icon = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                },
                title = {
                    Text(
                        text = "Workout complete 🎉",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = "${state.routineName}: ${state.completedSetsTotal} sets in ${FormatUtils.formatDuration(state.elapsedSeconds)}.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onFinishToProgress,
                        shape = RoundedCornerShape(30.dp),
                        modifier = Modifier.testTag("workout_done_progress_button")
                    ) {
                        Text("View Progress")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("workout_done_home_button")
                    ) {
                        Text("Done")
                    }
                }
            )
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = { showExitConfirm = false },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                title = { Text("End workout?") },
                text = {
                    Text(
                        "Progress from this session won't be logged if you leave now.",
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitConfirm = false
                            onExit()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(30.dp)
                    ) {
                        Text("End")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text("Keep Going")
                    }
                }
            )
        }
    }
}

@Composable
private fun RestHalo(remainingSeconds: Int, totalSeconds: Int) {
    val fraction = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        label = "rest_arc"
    )
    val mint = MaterialTheme.colorScheme.primary
    val track = FormFitThemeDefaults.colors.borderSubtle

    Box(
        modifier = Modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 10.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = mint,
                startAngle = -90f,
                sweepAngle = 360f * animatedFraction,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "REST",
                style = MaterialTheme.typography.labelMedium,
                color = FormFitThemeDefaults.colors.textSecondary
            )
            AnimatedContent(
                targetState = remainingSeconds,
                transitionSpec = {
                    (slideInVertically { height -> height / 2 } + fadeIn())
                        .togetherWith(slideOutVertically { height -> -height / 2 } + fadeOut())
                },
                label = "rest_digit_flip"
            ) { sec ->
                Text(
                    text = "$sec",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 84.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "seconds left",
                style = MaterialTheme.typography.labelSmall,
                color = FormFitThemeDefaults.colors.textSecondary
            )
        }
    }
}

@Composable
private fun PlayerStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FormFitThemeDefaults.colors.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
