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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.YogaFlow
import com.example.model.YogaPose
import com.example.ui.components.MuscleChip
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintDeep
import com.example.ui.theme.OnMint
import com.example.ui.theme.YogaAqua

@Composable
fun YogaScreen(
    flows: List<YogaFlow>,
    poses: List<YogaPose>,
    onStartFlow: (String) -> Unit,
    onPoseClick: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val intents = remember(poses) { listOf("All") + poses.map { it.intent }.distinct() }
    var selectedIntent by remember { mutableStateOf("All") }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val filteredPoses = remember(poses, selectedIntent) {
        if (selectedIntent == "All") poses else poses.filter { it.intent == selectedIntent }
    }

    val breathe = rememberInfiniteTransition(label = "yoga_hero_breath")
    val glowAlpha by breathe.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_glow"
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
            item {
                Column {
                    Text(
                        text = "Yoga & Mobility",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Breath-paced flows with muscle & joint pressure maps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }

            // Calm Featured Flow Hero Card
            item {
                val featured = flows.first()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onStartFlow(featured.id) }
                        .testTag("yoga_featured_flow_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = MintDeep
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF0B2F30),
                                        Color(0xFF0F4C46).copy(alpha = 0.85f + glowAlpha * 0.15f),
                                        Color(0xFF0A1D24)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = YogaAqua.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Air,
                                            contentDescription = null,
                                            tint = YogaAqua,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "DAILY BREATH FLOW",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = YogaAqua
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Spa,
                                    contentDescription = null,
                                    tint = YogaAqua.copy(alpha = glowAlpha + 0.35f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = featured.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = featured.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = YogaAqua,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${featured.durationMinutes} min · ${featured.poseIds.size} poses",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                Button(
                                    onClick = { onStartFlow(featured.id) },
                                    shape = RoundedCornerShape(30.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = YogaAqua,
                                        contentColor = OnMint
                                    ),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("start_yoga_flow_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Begin", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Guided Flows horizontal cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Guided Flows",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(flows) { flow ->
                            Surface(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onStartFlow(flow.id) }
                                    .testTag("yoga_flow_${flow.id}"),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MuscleChip(label = flow.intent, highlighted = true)
                                    Text(
                                        text = flow.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${flow.durationMinutes} min · ${flow.poseIds.size} poses · ${flow.difficulty.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FormFitThemeDefaults.colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Pose Library + Intent filter
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pose Library",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${filteredPoses.size} poses",
                            style = MaterialTheme.typography.labelMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(intents) { intent ->
                            val selected = intent == selectedIntent
                            FilterChip(
                                selected = selected,
                                onClick = { selectedIntent = intent },
                                label = { Text(intent) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = YogaAqua.copy(alpha = 0.2f),
                                    selectedLabelColor = YogaAqua,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = FormFitThemeDefaults.colors.textSecondary
                                )
                            )
                        }
                    }
                }
            }

            itemsIndexed(filteredPoses, key = { _, p -> p.id }) { idx, pose ->
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(tween(280, delayMillis = (idx * 45).coerceAtMost(350))) +
                        slideInHorizontally(
                            initialOffsetX = { it / 7 },
                            animationSpec = tween(280, delayMillis = (idx * 45).coerceAtMost(350))
                        )
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onPoseClick(pose.id) }
                            .testTag("yoga_pose_card_${pose.id}"),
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
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(YogaAqua.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SelfImprovement,
                                    contentDescription = pose.name,
                                    tint = YogaAqua,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pose.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = pose.sanskritName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = YogaAqua
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${pose.holdSeconds}s hold${if (pose.isBilateral) " / side" else ""} · ${pose.intent} · ${pose.biomechanics.activations.firstOrNull()?.muscle?.label.orEmpty()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Open pose",
                                tint = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
