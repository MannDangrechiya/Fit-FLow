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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.R
import com.example.model.JointId
import com.example.model.UserSettings
import com.example.ui.components.FormatUtils
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.FormFitThemeDefaults
import com.example.viewmodel.CloudSyncStatus
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    accountName: String,
    accountEmail: String,
    syncStatus: CloudSyncStatus,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVoice: (Boolean) -> Unit,
    onSetUseKg: (Boolean) -> Unit,
    onUpdateHeightCm: (Float) -> Unit,
    onToggleSensitiveJoint: (JointId) -> Unit,
    onResetAllData: (deleteCloud: Boolean) -> Unit,
    isSignedIn: Boolean = accountEmail.isNotBlank(),
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    var deleteCloudChecked by remember { mutableStateOf(false) }
    var showHeightDialog by remember { mutableStateOf(false) }
    var heightInput by remember { mutableStateOf("") }
    var feetInput by remember { mutableStateOf("") }
    var inchesInput by remember { mutableStateOf("") }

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
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Preferences, audio cues & profile",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                }
            }

            // Account & Cloud Sync
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Google account",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = accountName.ifBlank { "FormFit Athlete" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = accountEmail.ifBlank { "Signed in with Google" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = "Cloud sync connected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        val statusText = when (syncStatus) {
                            CloudSyncStatus.Idle -> "Ready to sync workouts, plans & PRs"
                            CloudSyncStatus.Syncing -> "Syncing with cloud..."
                            is CloudSyncStatus.Synced -> syncStatus.message
                            is CloudSyncStatus.Error -> syncStatus.message
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (syncStatus is CloudSyncStatus.Error) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onSyncNow,
                                enabled = syncStatus !is CloudSyncStatus.Syncing,
                                shape = RoundedCornerShape(30.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sync_now_button")
                            ) {
                                if (syncStatus is CloudSyncStatus.Syncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Now")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(30.dp),
                                border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle),
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sign out",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }

            // Appearance & Audio group
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column {
                        ToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Dark theme",
                            subtitle = "Obsidian & mint palette",
                            checked = settings.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            testTag = "setting_dark_mode_switch"
                        )
                        HorizontalDivider(color = FormFitThemeDefaults.colors.borderSubtle)
                        ToggleRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            title = "Sound effects",
                            subtitle = "Rest timer countdown beeps & chimes",
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTag = "setting_sound_switch"
                        )
                        HorizontalDivider(color = FormFitThemeDefaults.colors.borderSubtle)
                        ToggleRow(
                            icon = Icons.Rounded.GraphicEq,
                            title = "Voice coaching",
                            subtitle = "Spoken form cues during exercises",
                            checked = settings.voiceEnabled,
                            onCheckedChange = onToggleVoice,
                            testTag = "setting_voice_switch"
                        )
                    }
                }
            }

            // Units & Profile
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Measurement units",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = settings.useKg,
                                onClick = { onSetUseKg(true) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("units_kg_button")
                            ) {
                                Text("kg / cm")
                            }
                            SegmentedButton(
                                selected = !settings.useKg,
                                onClick = { onSetUseKg(false) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    activeContentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("units_lb_button")
                            ) {
                                Text("lb / ft")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = FormFitThemeDefaults.colors.borderSubtle)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    heightInput = settings.heightCm.roundToInt().toString()
                                    val (ft, inch) = FormatUtils.cmToFeetAndInches(settings.heightCm)
                                    feetInput = ft.toString()
                                    inchesInput = inch.toString()
                                    showHeightDialog = true
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Height,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Height",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap to update",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FormFitThemeDefaults.colors.textSecondary
                                )
                            }
                            Text(
                                text = FormatUtils.formatHeight(settings.heightCm, settings.useKg),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Joint Sensitivities (Safety Alerts)
            item {
                val trackableJoints = listOf(
                    JointId.SHOULDERS,
                    JointId.LOWER_BACK,
                    JointId.KNEES,
                    JointId.WRISTS,
                    JointId.ELBOWS,
                    JointId.HIPS
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Joint sensitivities",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Flag sensitive areas to show caution cues & safer swaps",
                            style = MaterialTheme.typography.labelMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            trackableJoints.forEach { joint ->
                                val selected = joint in settings.sensitiveJoints
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleSensitiveJoint(joint) },
                                    label = { Text(joint.label) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ErrorCoral.copy(alpha = 0.2f),
                                        selectedLabelColor = ErrorCoral,
                                        containerColor = FormFitThemeDefaults.colors.surfaceElevated,
                                        labelColor = FormFitThemeDefaults.colors.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Reset data
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            deleteCloudChecked = false
                            showResetConfirm = true
                        }
                        .testTag("reset_all_data_row"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = "Reset all data",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reset all data",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Clear workouts, weight logs, and preferences",
                                style = MaterialTheme.typography.labelMedium,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                    }
                }
            }

            // About
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, FormFitThemeDefaults.colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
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
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(id = R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Personal V-taper body recomposition coach",
                                style = MaterialTheme.typography.labelMedium,
                                color = FormFitThemeDefaults.colors.textSecondary
                            )
                        }
                        Text(
                            text = "v${stringResource(id = R.string.app_version)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = FormFitThemeDefaults.colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Reset all data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "This permanently clears your workouts, weight entries, PRs, and preferences.",
                        color = FormFitThemeDefaults.colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = true,
                            onCheckedChange = null,
                            enabled = false,
                            modifier = Modifier.testTag("reset_local_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Delete local data (required)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (isSignedIn) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { deleteCloudChecked = !deleteCloudChecked },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = deleteCloudChecked,
                                onCheckedChange = { deleteCloudChecked = it },
                                modifier = Modifier.testTag("reset_cloud_checkbox")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Also delete cloud data",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetAllData(isSignedIn && deleteCloudChecked)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showHeightDialog) {
        val computedCm: Float? = if (settings.useKg) {
            heightInput.toFloatOrNull()
        } else {
            val ft = feetInput.toIntOrNull()
            val inch = inchesInput.toIntOrNull()
            if (ft != null && inch != null && inch in 0..11) {
                FormatUtils.feetInchesToCm(ft, inch)
            } else {
                null
            }
        }
        val isHeightValid = computedCm != null && computedCm in 100f..250f
        val errorMessage: String? = when {
            !settings.useKg && inchesInput.toIntOrNull()?.let { it !in 0..11 } == true ->
                "Inches must be between 0 and 11"
            computedCm != null && computedCm !in 100f..250f ->
                "Enter a valid height between 100 and 250 cm"
            else -> null
        }

        AlertDialog(
            onDismissRequest = { showHeightDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Update Height") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (settings.useKg) {
                        OutlinedTextField(
                            value = heightInput,
                            onValueChange = { heightInput = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Height") },
                            suffix = { Text("cm") },
                            singleLine = true,
                            isError = errorMessage != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("height_cm_input")
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = feetInput,
                                onValueChange = { feetInput = it.filter { ch -> ch.isDigit() }.take(1) },
                                label = { Text("Feet") },
                                suffix = { Text("ft") },
                                singleLine = true,
                                isError = errorMessage != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("height_ft_input")
                            )
                            OutlinedTextField(
                                value = inchesInput,
                                onValueChange = { inchesInput = it.filter { ch -> ch.isDigit() }.take(2) },
                                label = { Text("Inches") },
                                suffix = { Text("in") },
                                singleLine = true,
                                isError = errorMessage != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("height_in_input")
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("height_validation_error")
                        )
                    } else if (computedCm != null) {
                        Text(
                            text = "= ${computedCm.roundToInt()} cm",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("height_cm_preview")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (computedCm != null && computedCm in 100f..250f) {
                            onUpdateHeightCm(computedCm)
                            showHeightDialog = false
                        }
                    },
                    enabled = isHeightValid,
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.testTag("save_height_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHeightDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = FormFitThemeDefaults.colors.textSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
