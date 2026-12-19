package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActivationTier
import com.example.model.JointId
import com.example.model.JointLoad
import com.example.model.MovementBiomechanics
import com.example.model.MuscleActivation
import com.example.model.MuscleId
import com.example.model.StressLevel
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BodyFill
import com.example.ui.theme.BodyFillLight
import com.example.ui.theme.BodyOutline
import com.example.ui.theme.BodyOutlineLight
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.FormFitThemeDefaults
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyInfo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveAnatomyStudio(
    biomechanics: MovementBiomechanics,
    sensitiveJoints: Set<JointId>,
    modifier: Modifier = Modifier
) {
    // Auto-pick whichever side (Front vs Back) contains the highest primary muscle load
    val defaultBack = remember(biomechanics) {
        val top = biomechanics.activations.maxByOrNull { it.peakPercent }
        top?.muscle?.isBackSide == true
    }
    var showBack by remember(biomechanics) { mutableStateOf(defaultBack) }
    var showJointPins by remember { mutableStateOf(true) }
    var selectedMuscle by remember(biomechanics) {
        mutableStateOf(biomechanics.activations.maxByOrNull { it.peakPercent })
    }
    var selectedJoint by remember(biomechanics) { mutableStateOf<JointLoad?>(null) }

    val pulseTransition = rememberInfiniteTransition(label = "muscle_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heat_alpha"
    )

    val activationMap = remember(biomechanics) {
        biomechanics.activations.associateBy { it.muscle }
    }
    val overlappingWarnings = remember(biomechanics, sensitiveJoints) {
        biomechanics.jointLoads.filter {
            it.joint in sensitiveJoints && it.stress != StressLevel.LOW
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Safety alert banner if user flagged a sensitive joint
        if (overlappingWarnings.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ErrorCoral.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Joint caution",
                        tint = ErrorCoral,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Joint sensitivity alert: ${overlappingWarnings.joinToString { it.joint.label }}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ErrorCoral
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = biomechanics.saferAlternativeHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Main Anatomy Canvas Surface
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top-left Front / Back toggle pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ToggleBadge(
                        text = "Front",
                        active = !showBack,
                        onClick = { showBack = false }
                    )
                    ToggleBadge(
                        text = "Back",
                        active = showBack,
                        onClick = { showBack = true }
                    )
                }

                // Top-right Joint Pins toggle
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showJointPins = !showJointPins },
                    shape = RoundedCornerShape(12.dp),
                    color = if (showJointPins) AmberStreak.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                    border = BorderStroke(
                        1.dp,
                        if (showJointPins) AmberStreak.copy(alpha = 0.55f)
                        else FormFitThemeDefaults.colors.borderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Toggle joint pressure pins",
                            tint = if (showJointPins) AmberStreak else FormFitThemeDefaults.colors.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Pressure",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showJointPins) AmberStreak else FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }

                // Front / Back Body Canvas
                AnimatedContent(
                    targetState = showBack,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "anatomy_side",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp, bottom = 36.dp)
                ) { isBack ->
                    val baseColor = if (FormFitThemeDefaults.colors.isDark) BodyFill else BodyFillLight
                    val outlineColor = if (FormFitThemeDefaults.colors.isDark) BodyOutline else BodyOutlineLight
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawBodyHeatMap(
                            isBack = isBack,
                            baseColor = baseColor,
                            outlineColor = outlineColor,
                            muscleIntensities = activationMap.mapValues { it.value.peakPercent / 100f },
                            tierMap = activationMap.mapValues { it.value.tier },
                            highlightedMuscle = selectedMuscle?.muscle,
                            pulse = pulse,
                            jointLoads = if (showJointPins) biomechanics.jointLoads else emptyList(),
                            sensitiveJoints = sensitiveJoints
                        )
                    }
                }

                // Legend bar at bottom
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = MintPrimary, label = "Primary")
                    LegendDot(color = MintSecondary, label = "Secondary")
                    LegendDot(color = SkyInfo, label = "Stabilizer")
                    if (showJointPins) {
                        LegendDot(color = AmberStreak, label = "Load")
                    }
                }
            }
        }

        // Interactive Muscle Selector Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            biomechanics.activations.forEach { activation ->
                val isSelected = selectedMuscle?.muscle == activation.muscle && selectedJoint == null
                val chipColor = when (activation.tier) {
                    ActivationTier.PRIMARY -> MintPrimary
                    ActivationTier.SECONDARY -> MintSecondary
                    ActivationTier.STABILIZER -> SkyInfo
                }
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedMuscle = activation
                        selectedJoint = null
                        showBack = activation.muscle.isBackSide
                    },
                    label = { Text("${activation.muscle.label} ${activation.peakPercent}%") },
                    shape = RoundedCornerShape(14.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipColor.copy(alpha = 0.22f),
                        selectedLabelColor = chipColor,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = FormFitThemeDefaults.colors.textSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = FormFitThemeDefaults.colors.borderSubtle,
                        selectedBorderColor = chipColor.copy(alpha = 0.6f)
                    )
                )
            }
        }

        // Selected Muscle Readout Card
        selectedMuscle?.let { act ->
            val accent = when (act.tier) {
                ActivationTier.PRIMARY -> MintPrimary
                ActivationTier.SECONDARY -> MintSecondary
                ActivationTier.STABILIZER -> SkyInfo
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = act.muscle.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = act.tier.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Text(
                            text = "${act.peakPercent}% load",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // Tension meter bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(FormFitThemeDefaults.colors.borderSubtle)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (act.peakPercent / 100f).coerceIn(0.05f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = act.role,
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }
        }

        // Posture Angle & Tempo row
        if (biomechanics.postureAngles.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                biomechanics.postureAngles.take(2).forEach { cue ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = cue.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                            Text(
                                text = cue.angleText,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = cue.tip,
                                style = MaterialTheme.typography.labelSmall,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Tempo & Breath pill
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (biomechanics.tempo.eccentricSec == 0 && biomechanics.tempo.concentricSec == 0) {
                            "Hold Tempo · ${biomechanics.tempo.pauseSec}s"
                        } else {
                            "Tempo · ${biomechanics.tempo.label}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = biomechanics.breath.cue,
                        style = MaterialTheme.typography.labelSmall,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }
        }

        // Joint Load Pressure Cards
        if (biomechanics.jointLoads.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Joint pressure & safety",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                biomechanics.jointLoads.forEach { jl ->
                    val c = when (jl.stress) {
                        StressLevel.LOW -> MintPrimary
                        StressLevel.MODERATE -> AmberStreak
                        StressLevel.HIGH -> ErrorCoral
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = c.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, c.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(c)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = jl.joint.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = jl.stress.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = c
                                    )
                                }
                                Text(
                                    text = jl.note,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniRecoveryHeatMap(
    muscleLoads: Map<MuscleId, Float>,
    modifier: Modifier = Modifier
) {
    val baseColor = if (FormFitThemeDefaults.colors.isDark) BodyFill else BodyFillLight
    val outlineColor = if (FormFitThemeDefaults.colors.isDark) BodyOutline else BodyOutlineLight
    val tierMap = muscleLoads.mapValues { (_, score) ->
        when {
            score >= 0.72f -> ActivationTier.PRIMARY
            score >= 0.42f -> ActivationTier.SECONDARY
            else -> ActivationTier.STABILIZER
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Canvas(modifier = Modifier.height(176.dp).fillMaxWidth()) {
                drawBodyHeatMap(
                    isBack = false,
                    baseColor = baseColor,
                    outlineColor = outlineColor,
                    muscleIntensities = muscleLoads,
                    tierMap = tierMap,
                    highlightedMuscle = null,
                    pulse = 0.88f,
                    jointLoads = emptyList(),
                    sensitiveJoints = emptySet()
                )
            }
            Text("Front", style = MaterialTheme.typography.labelSmall, color = FormFitThemeDefaults.colors.textSecondary)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
            Canvas(modifier = Modifier.height(176.dp).fillMaxWidth()) {
                drawBodyHeatMap(
                    isBack = true,
                    baseColor = baseColor,
                    outlineColor = outlineColor,
                    muscleIntensities = muscleLoads,
                    tierMap = tierMap,
                    highlightedMuscle = null,
                    pulse = 0.88f,
                    jointLoads = emptyList(),
                    sensitiveJoints = emptySet()
                )
            }
            Text("Back", style = MaterialTheme.typography.labelSmall, color = FormFitThemeDefaults.colors.textSecondary)
        }
    }
}

@Composable
private fun ToggleBadge(text: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
        border = BorderStroke(
            1.dp,
            if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else FormFitThemeDefaults.colors.borderSubtle
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (active) MaterialTheme.colorScheme.primary
            else FormFitThemeDefaults.colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FormFitThemeDefaults.colors.textSecondary
        )
    }
}

private fun DrawScope.drawBodyHeatMap(
    isBack: Boolean,
    baseColor: Color,
    outlineColor: Color,
    muscleIntensities: Map<MuscleId, Float>,
    tierMap: Map<MuscleId, ActivationTier>,
    highlightedMuscle: MuscleId?,
    pulse: Float,
    jointLoads: List<JointLoad>,
    sensitiveJoints: Set<JointId>
) {
    val h = size.height
    val cx = size.width / 2f
    val s = h / 260f // normalized anatomical scale unit

    fun muscleColor(id: MuscleId): Color {
        val intensity = muscleIntensities[id] ?: return baseColor
        val tier = tierMap[id] ?: ActivationTier.SECONDARY
        val base = when (tier) {
            ActivationTier.PRIMARY -> MintPrimary
            ActivationTier.SECONDARY -> MintSecondary
            ActivationTier.STABILIZER -> SkyInfo
        }
        val boost = if (id == highlightedMuscle) 1f else pulse
        return base.copy(alpha = (0.35f + intensity * 0.65f * boost).coerceIn(0.28f, 0.98f))
    }

    fun isActive(id: MuscleId): Boolean = (muscleIntensities[id] ?: 0f) > 0f

    fun drawMuscleOval(
        id: MuscleId,
        centerX: Float,
        centerY: Float,
        width: Float,
        height: Float
    ) {
        val color = muscleColor(id)
        if (isActive(id)) {
            // Soft neon pressure glow behind active muscle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.45f * pulse), Color.Transparent),
                    center = Offset(centerX, centerY),
                    radius = maxOf(width, height) * 0.95f
                ),
                center = Offset(centerX, centerY),
                radius = maxOf(width, height) * 0.95f
            )
        }
        drawRoundRect(
            color = color,
            topLeft = Offset(centerX - width / 2f, centerY - height / 2f),
            size = Size(width, height),
            cornerRadius = CornerRadius(width * 0.45f, width * 0.45f)
        )
        drawRoundRect(
            color = if (id == highlightedMuscle) Color.White else outlineColor.copy(alpha = 0.5f),
            topLeft = Offset(centerX - width / 2f, centerY - height / 2f),
            size = Size(width, height),
            cornerRadius = CornerRadius(width * 0.45f, width * 0.45f),
            style = Stroke(width = if (id == highlightedMuscle) 2.2f else 1f)
        )
    }

    // Head & Neck
    drawCircle(baseColor, 18f * s, Offset(cx, 22f * s))
    drawCircle(outlineColor, 18f * s, Offset(cx, 22f * s), style = Stroke(1.3f))
    drawRoundRect(
        color = baseColor,
        topLeft = Offset(cx - 8f * s, 39f * s),
        size = Size(16f * s, 14f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )

    // Base torso silhouette
    val torso = Path().apply {
        moveTo(cx - 38f * s, 54f * s)
        lineTo(cx + 38f * s, 54f * s)
        lineTo(cx + 26f * s, 126f * s)
        lineTo(cx - 26f * s, 126f * s)
        close()
    }
    drawPath(torso, baseColor)
    drawPath(torso, outlineColor.copy(alpha = 0.55f), style = Stroke(1.2f))

    if (!isBack) {
        // FRONT VIEW MUSCLES
        // Chest (Pecs)
        drawMuscleOval(MuscleId.CHEST, cx - 16f * s, 68f * s, 28f * s, 20f * s)
        drawMuscleOval(MuscleId.CHEST, cx + 16f * s, 68f * s, 28f * s, 20f * s)

        // Front / Side Delts
        drawMuscleOval(MuscleId.FRONT_DELTS, cx - 37f * s, 62f * s, 18f * s, 20f * s)
        drawMuscleOval(MuscleId.FRONT_DELTS, cx + 37f * s, 62f * s, 18f * s, 20f * s)
        drawMuscleOval(MuscleId.SIDE_DELTS, cx - 44f * s, 65f * s, 10f * s, 20f * s)
        drawMuscleOval(MuscleId.SIDE_DELTS, cx + 44f * s, 65f * s, 10f * s, 20f * s)

        // Biceps & Forearms
        drawMuscleOval(MuscleId.BICEPS, cx - 46f * s, 90f * s, 14f * s, 28f * s)
        drawMuscleOval(MuscleId.BICEPS, cx + 46f * s, 90f * s, 14f * s, 28f * s)
        drawMuscleOval(MuscleId.FOREARMS, cx - 50f * s, 122f * s, 12f * s, 32f * s)
        drawMuscleOval(MuscleId.FOREARMS, cx + 50f * s, 122f * s, 12f * s, 32f * s)

        // Abs (4 crisp abdominal segments)
        drawMuscleOval(MuscleId.ABS, cx - 8f * s, 92f * s, 14f * s, 17f * s)
        drawMuscleOval(MuscleId.ABS, cx + 8f * s, 92f * s, 14f * s, 17f * s)
        drawMuscleOval(MuscleId.ABS, cx - 8f * s, 111f * s, 13f * s, 17f * s)
        drawMuscleOval(MuscleId.ABS, cx + 8f * s, 111f * s, 13f * s, 17f * s)

        // Obliques
        drawMuscleOval(MuscleId.OBLIQUES, cx - 22f * s, 102f * s, 11f * s, 32f * s)
        drawMuscleOval(MuscleId.OBLIQUES, cx + 22f * s, 102f * s, 11f * s, 32f * s)

        // Hip Flexors
        drawMuscleOval(MuscleId.HIP_FLEXORS, cx - 16f * s, 130f * s, 16f * s, 14f * s)
        drawMuscleOval(MuscleId.HIP_FLEXORS, cx + 16f * s, 130f * s, 16f * s, 14f * s)

        // Quads & Adductors
        drawMuscleOval(MuscleId.QUADS, cx - 19f * s, 164f * s, 22f * s, 50f * s)
        drawMuscleOval(MuscleId.QUADS, cx + 19f * s, 164f * s, 22f * s, 50f * s)
        drawMuscleOval(MuscleId.ADDUCTORS, cx - 8f * s, 160f * s, 11f * s, 38f * s)
        drawMuscleOval(MuscleId.ADDUCTORS, cx + 8f * s, 160f * s, 11f * s, 38f * s)

        // Calves (lower legs)
        drawMuscleOval(MuscleId.CALVES, cx - 17f * s, 218f * s, 16f * s, 44f * s)
        drawMuscleOval(MuscleId.CALVES, cx + 17f * s, 218f * s, 16f * s, 44f * s)
    } else {
        // BACK VIEW MUSCLES
        // Upper back / traps / rhomboids
        drawMuscleOval(MuscleId.UPPER_BACK, cx, 66f * s, 34f * s, 28f * s)

        // Rear / Side delts
        drawMuscleOval(MuscleId.REAR_DELTS, cx - 35f * s, 63f * s, 18f * s, 19f * s)
        drawMuscleOval(MuscleId.REAR_DELTS, cx + 35f * s, 63f * s, 18f * s, 19f * s)
        drawMuscleOval(MuscleId.SIDE_DELTS, cx - 44f * s, 66f * s, 10f * s, 20f * s)
        drawMuscleOval(MuscleId.SIDE_DELTS, cx + 44f * s, 66f * s, 10f * s, 20f * s)

        // Wide V-Taper Lats
        drawMuscleOval(MuscleId.LATS, cx - 20f * s, 90f * s, 22f * s, 38f * s)
        drawMuscleOval(MuscleId.LATS, cx + 20f * s, 90f * s, 22f * s, 38f * s)

        // Triceps & Forearms
        drawMuscleOval(MuscleId.TRICEPS, cx - 46f * s, 90f * s, 14f * s, 28f * s)
        drawMuscleOval(MuscleId.TRICEPS, cx + 46f * s, 90f * s, 14f * s, 28f * s)
        drawMuscleOval(MuscleId.FOREARMS, cx - 50f * s, 122f * s, 12f * s, 32f * s)
        drawMuscleOval(MuscleId.FOREARMS, cx + 50f * s, 122f * s, 12f * s, 32f * s)

        // Lower back
        drawMuscleOval(MuscleId.LOWER_BACK, cx, 114f * s, 24f * s, 26f * s)

        // Glutes
        drawMuscleOval(MuscleId.GLUTES, cx - 15f * s, 138f * s, 24f * s, 26f * s)
        drawMuscleOval(MuscleId.GLUTES, cx + 15f * s, 138f * s, 24f * s, 26f * s)

        // Hamstrings
        drawMuscleOval(MuscleId.HAMSTRINGS, cx - 17f * s, 174f * s, 21f * s, 44f * s)
        drawMuscleOval(MuscleId.HAMSTRINGS, cx + 17f * s, 174f * s, 21f * s, 44f * s)

        // Calves
        drawMuscleOval(MuscleId.CALVES, cx - 17f * s, 220f * s, 17f * s, 44f * s)
        drawMuscleOval(MuscleId.CALVES, cx + 17f * s, 220f * s, 17f * s, 44f * s)
    }

    // Joint Pressure Pins overlay
    jointLoads.forEach { jl ->
        val pinColor = when {
            jl.joint in sensitiveJoints && jl.stress != StressLevel.LOW -> ErrorCoral
            jl.stress == StressLevel.HIGH -> ErrorCoral
            jl.stress == StressLevel.MODERATE -> AmberStreak
            else -> MintPrimary
        }
        val coords = when (jl.joint) {
            JointId.NECK -> listOf(Offset(cx, 44f * s))
            JointId.SHOULDERS -> listOf(Offset(cx - 38f * s, 58f * s), Offset(cx + 38f * s, 58f * s))
            JointId.ELBOWS -> listOf(Offset(cx - 48f * s, 106f * s), Offset(cx + 48f * s, 106f * s))
            JointId.WRISTS -> listOf(Offset(cx - 52f * s, 138f * s), Offset(cx + 52f * s, 138f * s))
            JointId.LOWER_BACK -> listOf(Offset(cx, 114f * s))
            JointId.HIPS -> listOf(Offset(cx - 22f * s, 132f * s), Offset(cx + 22f * s, 132f * s))
            JointId.KNEES -> listOf(Offset(cx - 17f * s, 193f * s), Offset(cx + 17f * s, 193f * s))
            JointId.ANKLES -> listOf(Offset(cx - 17f * s, 242f * s), Offset(cx + 17f * s, 242f * s))
        }
        coords.forEach { pt ->
            drawCircle(
                color = pinColor.copy(alpha = 0.28f * pulse),
                radius = 11f * s * pulse,
                center = pt
            )
            drawCircle(
                color = pinColor,
                radius = 4.6f * s,
                center = pt
            )
            drawCircle(
                color = Color.White,
                radius = 4.6f * s,
                center = pt,
                style = Stroke(1.2f)
            )
        }
    }
}
