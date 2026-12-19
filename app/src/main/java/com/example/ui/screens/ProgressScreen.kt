package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.DayActivity
import com.example.model.MuscleId
import com.example.model.UserSettings
import com.example.model.WeightPoint
import com.example.model.WorkoutProgressState
import com.example.ui.components.FormatUtils
import com.example.ui.components.MiniRecoveryHeatMap
import com.example.ui.components.MuscleChip
import com.example.ui.components.VTaperSilhouette
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.FormFitThemeDefaults
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    progress: WorkoutProgressState,
    weightHistory: List<WeightPoint>,
    weeklyMuscleLoad: Map<MuscleId, Float>,
    settings: UserSettings,
    onLogWeight: (Float) -> Unit,
    onUpdateWeight: (Long, Float) -> Unit,
    onUpdateShoulder: (Float) -> Unit,
    onUpdateHip: (Float) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var showWeightDialog by remember { mutableStateOf(false) }
    var editingPoint by remember { mutableStateOf<WeightPoint?>(null) }
    var weightInput by remember { mutableStateOf("") }

    var animateCharts by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateCharts = true }

    val latestWeight = weightHistory.lastOrNull()
    val unitLabel = if (settings.useKg) "kg" else "lb"

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Track your V-taper transformation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }

            // Weekly workout bar chart
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Weekly Workouts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${progress.weeklyCompleted} of ${progress.weeklyTarget} completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                            MuscleChip(label = "${progress.totalWorkouts} total", highlighted = true)
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        WeeklyBarChart(
                            days = progress.weeklyBars,
                            animate = animateCharts,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                        )
                    }
                }
            }

            // Weekly Muscle Recovery Heat Map
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Muscle Heat Map",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Last 7 days training activation",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                            MuscleChip(
                                label = "${weeklyMuscleLoad.size} active",
                                highlighted = weeklyMuscleLoad.isNotEmpty()
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        MiniRecoveryHeatMap(muscleLoads = weeklyMuscleLoad)
                    }
                }
            }

            // Weight Line Chart (last 8 weeks, editable)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Body Weight",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (latestWeight != null) {
                                        "Current: ${FormatUtils.formatWeight(latestWeight.weightKg, settings.useKg)}"
                                    } else {
                                        "No weigh-ins yet"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            FilledTonalButton(
                                onClick = {
                                    editingPoint = null
                                    val defaultVal = latestWeight?.let {
                                        FormatUtils.formatWeightValue(it.weightKg, settings.useKg)
                                    } ?: if (settings.useKg) 69.0f else 152.1f
                                    weightInput = String.format(Locale.US, "%.1f", defaultVal)
                                    showWeightDialog = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("log_weight_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Log")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (weightHistory.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tap Log to record your first weigh-in",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                        } else {
                            WeightLineChart(
                                points = weightHistory.takeLast(8),
                                useKg = settings.useKg,
                                animate = animateCharts,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(146.dp)
                            )
                            if (latestWeight != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            editingPoint = latestWeight
                                            val v = FormatUtils.formatWeightValue(latestWeight.weightKg, settings.useKg)
                                            weightInput = String.format(Locale.US, "%.1f", v)
                                            showWeightDialog = true
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit latest weight",
                                        tint = FormFitThemeDefaults.colors.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Edit latest (${latestWeight.label})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FormFitThemeDefaults.colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // V-Taper Body-Shape Ratio Tracker
            item {
                val ratio = settings.shoulderHipRatio
                val goalMet = ratio >= 1.4f
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "V-Taper Ratio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            MuscleChip(
                                label = if (goalMet) "Goal 1.4+ met" else "Goal: 1.40+",
                                highlighted = goalMet
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VTaperSilhouette(
                                shoulderCm = settings.shoulderWidthCm,
                                hipCm = settings.hipWidthCm,
                                modifier = Modifier
                                    .size(120.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = String.format(Locale.US, "%.2f", ratio),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = if (goalMet) MaterialTheme.colorScheme.primary else AmberStreak
                                )
                                Text(
                                    text = "Shoulder : Hip ratio",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val delta = 1.40f - ratio
                                Text(
                                    text = if (goalMet) "Classic athletic V-taper achieved!"
                                    else String.format(Locale.US, "+%.2f to reach 1.40 ideal", delta),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (goalMet) MaterialTheme.colorScheme.primary
                                    else FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Shoulder slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Shoulder width", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "${settings.shoulderWidthCm.roundToInt()} cm",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = settings.shoulderWidthCm,
                            onValueChange = onUpdateShoulder,
                            valueRange = 95f..140f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("shoulder_slider")
                        )

                        // Hip slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Hip width", style = MaterialTheme.typography.labelMedium)
                            Text(
                                "${settings.hipWidthCm.roundToInt()} cm",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = settings.hipWidthCm,
                            onValueChange = onUpdateHip,
                            valueRange = 70f..110f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("hip_slider")
                        )
                    }
                }
            }

            // 28-Day Streak Calendar
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Last 28 Days",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = AmberStreak,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${progress.streakDays}d streak",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberStreak
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val rows = progress.calendarDays.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    week.forEach { day ->
                                        val active = day.workoutCount > 0
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                                        day.isToday -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> FormFitThemeDefaults.colors.surfaceElevated
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = day.dayLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (active || day.isToday) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = when {
                                                    active -> MaterialTheme.colorScheme.onPrimary
                                                    day.isToday -> MaterialTheme.colorScheme.primary
                                                    else -> FormFitThemeDefaults.colors.textSecondary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(if (editingPoint != null) "Edit Weight (${editingPoint?.label})" else "Log Weight")
            },
            text = {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Weight") },
                    suffix = { Text(unitLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_dialog_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = weightInput.toFloatOrNull()
                        if (raw != null && raw > 0f) {
                            val kg = FormatUtils.inputToKg(raw, settings.useKg).coerceIn(30f, 250f)
                            val target = editingPoint
                            if (target != null) {
                                onUpdateWeight(target.id, kg)
                            } else {
                                onLogWeight(kg)
                            }
                        }
                        showWeightDialog = false
                    },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("weight_dialog_save_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun WeeklyBarChart(
    days: List<DayActivity>,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return
    val maxVal = (days.maxOfOrNull { it.workoutCount } ?: 1).coerceAtLeast(1)
    val animFactor by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "bar_grow"
    )
    val mint = MaterialTheme.colorScheme.primary
    val track = FormFitThemeDefaults.colors.surfaceElevated

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val count = days.size
            val slotW = size.width / count
            val barW = slotW * 0.48f
            val h = size.height

            days.forEachIndexed { idx, day ->
                val x = idx * slotW + (slotW - barW) / 2f
                // Background rail
                drawRoundRect(
                    color = track,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
                if (day.workoutCount > 0) {
                    val barH = (h * (day.workoutCount.toFloat() / maxVal.toFloat()) * animFactor)
                        .coerceAtLeast(barW * 0.6f)
                    drawRoundRect(
                        color = if (day.isToday) mint else mint.copy(alpha = 0.72f),
                        topLeft = Offset(x, h - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.dayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (day.isToday) MaterialTheme.colorScheme.primary
                        else FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightLineChart(
    points: List<WeightPoint>,
    useKg: Boolean,
    animate: Boolean,
    modifier: Modifier = Modifier
) {
    val values = points.map { FormatUtils.formatWeightValue(it.weightKg, useKg) }
    val minVal = (values.minOrNull() ?: 60f) - 0.8f
    val maxVal = (values.maxOrNull() ?: 75f) + 0.8f
    val span = (maxVal - minVal).coerceAtLeast(0.5f)
    val mint = MaterialTheme.colorScheme.primary
    val grid = FormFitThemeDefaults.colors.borderSubtle
    val anim by animateFloatAsState(
        targetValue = if (animate) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "line_chart_anim"
    )

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val padX = 14f
            val padY = 12f
            val usableW = w - padX * 2
            val usableH = h - padY * 2

            // Horizontal guide lines
            for (i in 0..2) {
                val y = padY + usableH * (i / 2f)
                drawLine(grid, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }

            if (values.size == 1) {
                val cx = w / 2f
                val cy = padY + usableH / 2f
                drawCircle(mint, 8f, Offset(cx, cy))
                return@Canvas
            }

            val coords = values.mapIndexed { idx, v ->
                val x = padX + usableW * (idx.toFloat() / (values.lastIndex.coerceAtLeast(1)))
                val normalized = (v - minVal) / span
                val y = padY + usableH * (1f - normalized * anim)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, h)
                lineTo(coords.first().x, h)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(mint.copy(alpha = 0.28f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = mint,
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
            coords.forEachIndexed { idx, pt ->
                drawCircle(
                    color = if (idx == coords.lastIndex) mint else mint.copy(alpha = 0.85f),
                    radius = if (idx == coords.lastIndex) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelSmall,
                color = FormFitThemeDefaults.colors.textSecondary
            )
            Text(
                text = points.last().label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
