package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FullExerciseCatalog
import com.example.model.Equipment
import com.example.model.Exercise
import com.example.model.ExerciseCategory
import com.example.model.TrainingPlan
import com.example.model.WorkoutProgressState
import com.example.ui.components.ExerciseCard
import com.example.ui.components.ProgressRing
import com.example.ui.components.StreakBadgeCard
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.OnMint

@Composable
fun HomeScreen(
    progress: WorkoutProgressState,
    activePlan: TrainingPlan,
    exercises: List<Exercise>,
    selectedCategory: ExerciseCategory,
    selectedEquipment: Equipment,
    searchQuery: String,
    onlyBookmarked: Boolean,
    bookmarkedIds: Set<String>,
    onSelectCategory: (ExerciseCategory) -> Unit,
    onSelectEquipment: (Equipment) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleOnlyBookmarked: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenPlans: () -> Unit,
    onStartWorkout: () -> Unit,
    onExerciseClick: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val firstDay = remember(activePlan) {
        activePlan.days.firstOrNull { !it.isYogaDay } ?: activePlan.days.first()
    }

    val filteredExercises = remember(exercises, selectedCategory, selectedEquipment, searchQuery, onlyBookmarked, bookmarkedIds) {
        exercises.filter { ex ->
            val matchesCat = selectedCategory == ExerciseCategory.ALL || ex.category == selectedCategory
            val matchesEq = selectedEquipment == Equipment.ALL || FullExerciseCatalog.equipmentFor(ex.id) == selectedEquipment
            val matchesBookmark = !onlyBookmarked || ex.id in bookmarkedIds
            val matchesQuery = searchQuery.isBlank() ||
                ex.name.contains(searchQuery, ignoreCase = true) ||
                ex.muscleGroup.contains(searchQuery, ignoreCase = true) ||
                ex.targetMuscles.any { it.contains(searchQuery, ignoreCase = true) }
            matchesCat && matchesEq && matchesBookmark && matchesQuery
        }
    }

    var listVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { listVisible = true }

    val pulseTransition = rememberInfiniteTransition(label = "start_pulse")
    val buttonScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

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
            // Greeting
            item {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                    Text(
                        text = "Hello 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${activePlan.name} · ${activePlan.goal.label}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }

            // Weekly progress ring + Streak card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProgressRing(
                            completed = progress.weeklyCompleted,
                            target = progress.weeklyTarget,
                            size = 84.dp,
                            strokeWidth = 8.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Weekly Goal",
                                style = MaterialTheme.typography.labelMedium,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${progress.weeklyCompleted}/${progress.weeklyTarget} workouts",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val remaining = (progress.weeklyTarget - progress.weeklyCompleted).coerceAtLeast(0)
                            Text(
                                text = if (remaining == 0) "Weekly target crushed!" else "$remaining more to hit this week's target",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (remaining == 0) MaterialTheme.colorScheme.primary
                                else FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                    }
                }
            }

            item {
                StreakBadgeCard(
                    streakDays = progress.streakDays,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Active Plan Hero Gradient Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onStartWorkout)
                        .testTag("todays_workout_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = MintDeep
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_upper_body_1797701769765),
                            contentDescription = firstDay.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to MintDeep.copy(alpha = 0.94f),
                                        0.52f to MintSecondary.copy(alpha = 0.72f),
                                        1f to BgObsidian.copy(alpha = 0.25f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Black.copy(alpha = 0.28f)
                                    ) {
                                        Text(
                                            text = "TODAY'S WORKOUT",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MintPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.Black.copy(alpha = 0.32f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(onClick = onOpenPlans)
                                            .testTag("hero_switch_plan_pill")
                                    ) {
                                        Text(
                                            text = "Plans ›",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = firstDay.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${firstDay.subtitle} · ${firstDay.exerciseIds.size} exercises",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            Button(
                                onClick = onStartWorkout,
                                shape = RoundedCornerShape(30.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MintPrimary,
                                    contentColor = OnMint
                                ),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = buttonScale
                                        scaleY = buttonScale
                                    }
                                    .testTag("start_workout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Start",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Exercises header + search + category & equipment filters
            item {
                Column(modifier = Modifier.padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exercise Library",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${filteredExercises.size} movements",
                            style = MaterialTheme.typography.labelMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search exercises or muscles...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = FormFitThemeDefaults.colors.textSecondary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = FormFitThemeDefaults.colors.textSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = FormFitThemeDefaults.colors.borderSubtle,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exercise_search_input")
                    )

                    // Category + Saved chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = onlyBookmarked,
                                onClick = onToggleOnlyBookmarked,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Saved") },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = FormFitThemeDefaults.colors.textSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = onlyBookmarked,
                                    borderColor = FormFitThemeDefaults.colors.borderSubtle,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.testTag("filter_chip_saved")
                            )
                        }
                        items(ExerciseCategory.entries) { cat ->
                            val selected = cat == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(cat) },
                                label = { Text(cat.label) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = FormFitThemeDefaults.colors.textSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = FormFitThemeDefaults.colors.borderSubtle,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.testTag("filter_chip_${cat.name.lowercase()}")
                            )
                        }
                    }

                    // Equipment filter row
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(Equipment.entries) { eq ->
                            val selected = eq == selectedEquipment
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectEquipment(eq) },
                                label = { Text(eq.label) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = FormFitThemeDefaults.colors.textSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = FormFitThemeDefaults.colors.borderSubtle,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.testTag("equipment_chip_${eq.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (filteredExercises.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No matching exercises",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try clearing your search or changing filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                    }
                }
            } else {
                // Staggered animated exercise cards
                itemsIndexed(
                    items = filteredExercises,
                    key = { _, item -> item.id }
                ) { index, exercise ->
                    AnimatedVisibility(
                        visible = listVisible,
                        enter = fadeIn(
                            animationSpec = tween(
                                durationMillis = 280,
                                delayMillis = (index * 35).coerceAtMost(280)
                            )
                        ) + slideInHorizontally(
                            initialOffsetX = { it / 6 },
                            animationSpec = tween(
                                durationMillis = 280,
                                delayMillis = (index * 35).coerceAtMost(280),
                                easing = FastOutSlowInEasing
                            )
                        )
                    ) {
                        ExerciseCard(
                            exercise = exercise,
                            isBookmarked = exercise.id in bookmarkedIds,
                            onToggleBookmark = { onToggleBookmark(exercise.id) },
                            onClick = { onExerciseClick(exercise.id) }
                        )
                    }
                }
            }
        }
    }
}
