package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CustomRoutine
import com.example.model.Exercise
import com.example.model.PlanDay
import com.example.model.TrainingPlan
import com.example.ui.components.MuscleChip
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.OnMint
import com.example.ui.theme.YogaAqua

@Composable
fun PlansScreen(
    plans: List<TrainingPlan>,
    activePlanId: String,
    customRoutines: List<CustomRoutine>,
    allExercises: List<Exercise>,
    onSelectPlan: (String) -> Unit,
    onStartPlanDay: (PlanDay) -> Unit,
    onStartYogaFlow: (String) -> Unit,
    onSaveCustomRoutine: (String, List<String>) -> Unit,
    onStartCustomRoutine: (CustomRoutine) -> Unit,
    onDeleteCustomRoutine: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var showBuilder by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Training Plans",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Pick your program or build custom routines",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = { showBuilder = true },
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("open_routine_builder_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Custom", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Active Plan Schedule Expansion
            val activePlan = plans.find { it.id == activePlanId } ?: plans.first()
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MuscleChip(label = "ACTIVE · ${activePlan.goal.label}", highlighted = true)
                            Text(
                                text = "${activePlan.daysPerWeek}d/wk · ${activePlan.durationWeeks} wks",
                                style = MaterialTheme.typography.labelSmall,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                        Text(activePlan.name, style = MaterialTheme.typography.titleLarge)
                        Text(activePlan.description, style = MaterialTheme.typography.bodyMedium, color = FormFitThemeDefaults.colors.textSecondary)

                        Spacer(modifier = Modifier.height(4.dp))

                        activePlan.days.forEach { day ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (day.isYogaDay && day.yogaFlowId != null) {
                                            onStartYogaFlow(day.yogaFlowId)
                                        } else {
                                            onStartPlanDay(day)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = FormFitThemeDefaults.colors.surfaceElevated,
                                border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (day.isYogaDay) YogaAqua.copy(alpha = 0.16f)
                                                else MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (day.isYogaDay) {
                                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = YogaAqua, modifier = Modifier.size(18.dp))
                                        } else {
                                            Text(
                                                text = "D${day.dayNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(day.title, style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            text = if (day.isYogaDay) "${day.subtitle} · Yoga Flow" else "${day.subtitle} · ${day.exerciseIds.size} exercises",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FormFitThemeDefaults.colors.textSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Start day",
                                        tint = if (day.isYogaDay) YogaAqua else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Custom Routines
            if (customRoutines.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Custom Routines",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(customRoutines, key = { "custom_${it.id}" }) { routine ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onStartCustomRoutine(routine) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${routine.exerciseIds.size} exercises",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onDeleteCustomRoutine(routine.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete routine", tint = FormFitThemeDefaults.colors.textSecondary)
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start routine", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // All Available Plans
            item {
                Text(
                    text = "All Programs",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(plans, key = { it.id }) { plan ->
                val isSelected = plan.id == activePlanId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectPlan(plan.id) }
                        .testTag("plan_card_${plan.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else FormFitThemeDefaults.colors.borderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(plan.name, style = MaterialTheme.typography.titleMedium)
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Active plan",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                MuscleChip(label = plan.equipmentNote)
                            }
                        }
                        Text(plan.description, style = MaterialTheme.typography.bodyMedium, color = FormFitThemeDefaults.colors.textSecondary)
                        Text(
                            text = "${plan.goal.label} · ${plan.daysPerWeek} days/week · ${plan.durationWeeks} weeks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (showBuilder) {
        CustomRoutineBuilderDialog(
            exercises = allExercises,
            onDismiss = { showBuilder = false },
            onSave = { name, ids ->
                onSaveCustomRoutine(name, ids)
                showBuilder = false
            }
        )
    }
}

@Composable
private fun CustomRoutineBuilderDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }

    val filtered = remember(exercises, search) {
        if (search.isBlank()) exercises
        else exercises.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.muscleGroup.contains(search, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = { Text("New Custom Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name") },
                    placeholder = { Text("e.g. Arms & Shoulders") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search ${exercises.size} exercises") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${selected.size} selected",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        val checked = ex.id in selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selected.remove(ex.id) else selected.add(ex.id)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (checked) selected.remove(ex.id) else selected.add(ex.id)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary,
                                    checkmarkColor = OnMint
                                )
                            )
                            Column {
                                Text(ex.name, style = MaterialTheme.typography.bodyMedium)
                                Text(ex.muscleGroup, style = MaterialTheme.typography.labelSmall, color = FormFitThemeDefaults.colors.textSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.ifBlank { "My Routine" }, selected.toList()) },
                enabled = selected.isNotEmpty(),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = OnMint
                )
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
