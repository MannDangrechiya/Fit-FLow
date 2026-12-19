package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.FullExerciseCatalog
import com.example.media.MediaAssetRegistry
import com.example.model.Exercise
import com.example.model.JointId
import com.example.model.PersonalRecord
import com.example.ui.components.AttachMediaSlotCard
import com.example.ui.components.ExercisePoseCanvas
import com.example.ui.components.FormatUtils
import com.example.ui.components.InteractiveAnatomyStudio
import com.example.ui.components.LoopingFormVideoPlayer
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.OnMint
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    isSpeaking: Boolean,
    voiceEnabled: Boolean,
    sensitiveJoints: Set<JointId>,
    isBookmarked: Boolean,
    personalRecord: PersonalRecord?,
    useKg: Boolean,
    customVideoUri: String?,
    onBack: () -> Unit,
    onToggleCoach: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSavePr: (Float, Int) -> Unit,
    onAttachVideoUri: (String?) -> Unit,
    onSwapExercise: (String) -> Unit,
    onStartExercise: () -> Unit
) {
    val context = LocalContext.current
    // 0 = Live Pose (Primary), 1 = Anatomy Heat Map, 2 = Video / Attach MP4
    var viewerMode by remember { mutableIntStateOf(0) }
    var visibleTipsCount by remember { mutableIntStateOf(0) }
    var showPrDialog by remember { mutableStateOf(false) }
    val tempoMultiplierState = remember { mutableFloatStateOf(1.0f) }
    var isLooping by remember { mutableStateOf(true) }
    var isPosePlaying by remember { mutableStateOf(true) }

    val biomechanics = remember(exercise.id) { FullExerciseCatalog.biomechanicsFor(exercise) }
    val saferSwaps = remember(exercise.id) {
        FullExerciseCatalog.saferSwapsFor(exercise.id).mapNotNull { FullExerciseCatalog.findById(it) }
    }
    val mediaMeta = remember(exercise.id, customVideoUri) {
        val map = if (customVideoUri.isNullOrBlank()) emptyMap() else mapOf(exercise.id to customVideoUri)
        MediaAssetRegistry.resolve(exercise.id, map)
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onAttachVideoUri(uri.toString())
        }
    }

    LaunchedEffect(exercise.id) {
        visibleTipsCount = 0
        for (i in 1..exercise.formTips.size) {
            delay(100L)
            visibleTipsCount = i
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = exercise.muscleGroup,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("detail_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark exercise",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 3-Mode Selector
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("Live Pose", "Anatomy", "Video")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = viewerMode == idx,
                                onClick = { viewerMode = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.primary,
                                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                                    inactiveContentColor = FormFitThemeDefaults.colors.textSecondary
                                ),
                                modifier = Modifier.testTag("detail_mode_$idx")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }

                // Active Viewer
                item {
                    when (viewerMode) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(276.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    ExercisePoseCanvas(
                                        exerciseId = exercise.id,
                                        isPlaying = isPosePlaying,
                                        tempoMultiplier = tempoMultiplierState.floatValue,
                                        loop = isLooping,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.80f),
                                        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ViewInAr,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Live Pose · Attach MP4",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { isPosePlaying = !isPosePlaying },
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(6.dp)
                                            .testTag("pose_play_pause_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPosePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPosePlaying) "Pause animation" else "Play animation",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            // Tempo & Loop controls
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val tempoOptions = listOf(
                                    "Slow" to 0.6f,
                                    "Normal" to 1.0f,
                                    "Fast" to 1.6f
                                )
                                tempoOptions.forEach { (label, mult) ->
                                    val selected = tempoMultiplierState.floatValue == mult
                                    FilterChip(
                                        selected = selected,
                                        onClick = { tempoMultiplierState.floatValue = mult },
                                        label = { Text("$label (${mult}×)", maxLines = 1) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("tempo_chip_${label.lowercase()}")
                                    )
                                }
                                FilterChip(
                                    selected = isLooping,
                                    onClick = { isLooping = !isLooping },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Repeat,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text("Loop", maxLines = 1) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("pose_loop_toggle")
                                )
                            }

                            // Muscle focus chip row
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Muscle focus:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                exercise.targetMuscles.take(3).forEach { muscle ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = muscle.replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                        1 -> InteractiveAnatomyStudio(
                            biomechanics = biomechanics,
                            sensitiveJoints = sensitiveJoints
                        )
                        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (!mediaMeta.customVideoUri.isNullOrBlank()) {
                                LoopingFormVideoPlayer(
                                    videoUriString = mediaMeta.customVideoUri,
                                    onPickAnother = {
                                        videoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    onClearVideo = { onAttachVideoUri(null) }
                                )
                            } else {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(250.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        ExercisePoseCanvas(
                                            exerciseId = exercise.id,
                                            isPlaying = isPosePlaying,
                                            tempoMultiplier = tempoMultiplierState.floatValue,
                                            loop = isLooping,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ViewInAr,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Live Pose · Attach MP4",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Peak focus: ${biomechanics.activations.take(2).joinToString(" & ") { "${it.muscle.label} (${it.peakPercent}%)" }}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(14.dp)
                                        )
                                    }
                                }
                                AttachMediaSlotCard(
                                    expectedVideoPath = mediaMeta.expectedVideoAsset,
                                    expectedModelPath = mediaMeta.expectedModelAsset,
                                    onAttachVideo = {
                                        videoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Set/Rep/Rest Pills
                item {
                    val equipment = remember(exercise.id) { FullExerciseCatalog.equipmentFor(exercise.id) }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailStatPill(label = "Sets", value = "${exercise.sets}")
                        DetailStatPill(label = "Reps", value = exercise.reps)
                        DetailStatPill(label = "Rest", value = "${exercise.restSeconds}s")
                        DetailStatPill(label = "Level", value = exercise.difficulty.label)
                        DetailStatPill(label = "Gear", value = equipment.label)
                    }
                }

                // Personal Record & Progressive Overload Card
                item {
                    PersonalRecordCard(
                        personalRecord = personalRecord,
                        useKg = useKg,
                        onLogPrClick = { showPrDialog = true }
                    )
                }

                // Safer Alternatives
                if (saferSwaps.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Safer Alternatives",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    saferSwaps.forEach { swap ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = FormFitThemeDefaults.colors.surfaceElevated,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSwapExercise(swap.id) }
                                                .testTag("swap_chip_${swap.id}")
                                        ) {
                                            Text(
                                                text = swap.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Voice coaching button
                item {
                    Button(
                        onClick = onToggleCoach,
                        enabled = voiceEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("play_voice_coaching_button"),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSpeaking) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                !voiceEnabled -> "Voice coaching disabled in Settings"
                                isSpeaking -> "Stop voice coaching"
                                else -> "Play voice coaching"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Form tips
                item {
                    Text(
                        text = "Form tips",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                itemsIndexed(exercise.formTips) { index, tip ->
                    val revealed = index < visibleTipsCount
                    val iconScale by animateFloatAsState(
                        targetValue = if (revealed) 1f else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tip_check_scale"
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Form cue",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Common Mistakes
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Common mistakes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                itemsIndexed(exercise.commonMistakes) { _, mistake ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = "Avoid mistake",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = mistake,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            // Sticky bottom button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onStartExercise,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_exercise_button"),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Start exercise",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    if (showPrDialog) {
        LogPrDialog(
            exerciseName = exercise.name,
            currentPr = personalRecord,
            useKg = useKg,
            onDismiss = { showPrDialog = false },
            onSave = { weightKg, reps ->
                onSavePr(weightKg, reps)
                showPrDialog = false
            }
        )
    }
}

@Composable
private fun PersonalRecordCard(
    personalRecord: PersonalRecord?,
    useKg: Boolean,
    onLogPrClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Personal record",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Personal Record",
                    style = MaterialTheme.typography.labelMedium,
                    color = FormFitThemeDefaults.colors.textSecondary
                )
                if (personalRecord != null) {
                    val weightText = FormatUtils.formatWeight(personalRecord.bestWeightKg, useKg)
                    Text(
                        text = "$weightText × ${personalRecord.bestReps} reps",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val nextWeightKg = personalRecord.bestWeightKg + 2.5f
                    val nextText = FormatUtils.formatWeight(nextWeightKg, useKg)
                    Text(
                        text = "Next target: $nextText × ${personalRecord.bestReps} or +1 rep",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "No PR logged yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Track your best set for progressive overload",
                        style = MaterialTheme.typography.labelSmall,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }
            OutlinedButton(
                onClick = onLogPrClick,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("log_pr_button")
            ) {
                Text(
                    text = if (personalRecord == null) "Log PR" else "Update",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun LogPrDialog(
    exerciseName: String,
    currentPr: PersonalRecord?,
    useKg: Boolean,
    onDismiss: () -> Unit,
    onSave: (Float, Int) -> Unit
) {
    val unitLabel = if (useKg) "kg" else "lb"
    var weightText by remember {
        mutableStateOf(
            currentPr?.let {
                String.format(Locale.US, "%.1f", FormatUtils.formatWeightValue(it.bestWeightKg, useKg))
            } ?: ""
        )
    }
    var repsText by remember {
        mutableStateOf(currentPr?.bestReps?.toString() ?: "8")
    }
    val parsedWeight = weightText.toFloatOrNull()
    val parsedReps = repsText.toIntOrNull()
    val isValid = parsedWeight != null && parsedWeight >= 0f && parsedReps != null && parsedReps > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Log PR · $exerciseName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight ($unitLabel)") },
                    placeholder = { Text("0 for bodyweight") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pr_weight_input")
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it },
                    label = { Text("Reps completed") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pr_reps_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kg = FormatUtils.inputToKg(parsedWeight ?: 0f, useKg)
                    onSave(kg, parsedReps ?: 1)
                },
                enabled = isValid,
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = OnMint
                ),
                modifier = Modifier.testTag("save_pr_button")
            ) {
                Text("Save PR", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DetailStatPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = FormFitThemeDefaults.colors.textSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
