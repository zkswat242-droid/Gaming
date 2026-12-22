package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SensitivityPresetEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CatalogData
import com.example.data.model.Playstyle
import com.example.ui.MainUiState
import com.example.ui.components.FairPlayBanner
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalSelectableChip

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onUpdateProfile: ((UserProfileEntity) -> UserProfileEntity) -> Unit,
    onSavePreset: (String, String) -> Unit,
    onApplyPreset: (SensitivityPresetEntity) -> Unit,
    onDeletePreset: (SensitivityPresetEntity) -> Unit,
    onCopyConfig: () -> Unit,
    onResetSettings: (resetCustomPresets: Boolean, resetTraining: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var tagDraft by remember(uiState.profile.playerTag) { mutableStateOf(uiState.profile.playerTag) }
    var notesDraft by remember(uiState.profile.notes) { mutableStateOf(uiState.profile.notes) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var presetPendingDelete by remember { mutableStateOf<SensitivityPresetEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Player Identity Header Card
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_operator),
                        contentDescription = stringResource(R.string.cd_profile_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.profile.playerTag,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${uiState.profile.serverRegion} • ${uiState.profile.preferredMode} • ${uiState.currentPlaystyle.shortLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = "${uiState.totalCompletedDrills} DRILLS",
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatusPill(
                                label = "${uiState.presets.size} PRESETS",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        // Editable User Preferences
        item {
            SectionHeader(
                title = "Player Preferences",
                subtitle = "All preferences are stored locally on your device",
                accentColor = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.secondary) {
                OutlinedTextField(
                    value = tagDraft,
                    onValueChange = { if (it.length <= 24) tagDraft = it },
                    label = { Text("In-Game Player Tag") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_tag_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "PREFERRED MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("TPP", "FPP").forEach { mode ->
                        TacticalSelectableChip(
                            label = mode,
                            selected = uiState.profile.preferredMode == mode,
                            onClick = { onUpdateProfile { it.copy(preferredMode = mode) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_${mode.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "SERVER REGION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CatalogData.serverRegions) { region ->
                        TacticalSelectableChip(
                            label = region,
                            selected = uiState.profile.serverRegion == region,
                            onClick = { onUpdateProfile { it.copy(serverRegion = region) } },
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "CONTROL LAYOUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Playstyle.entries) { style ->
                        TacticalSelectableChip(
                            label = style.shortLabel,
                            selected = uiState.currentPlaystyle == style,
                            onClick = { onUpdateProfile { it.copy(playstyle = style.name) } },
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = notesDraft,
                    onValueChange = { if (it.length <= 160) notesDraft = it },
                    label = { Text("Personal Training Notes") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        focusedLabelColor = MaterialTheme.colorScheme.secondary
                    )
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonPrimaryButton(
                        text = "Save Profile",
                        icon = Icons.Rounded.Save,
                        onClick = {
                            onUpdateProfile {
                                it.copy(
                                    playerTag = tagDraft.trim().ifEmpty { "TacticalPlayer" },
                                    notes = notesDraft.trim()
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_profile_button")
                    )
                    NeonOutlinedButton(
                        text = "Copy Config",
                        icon = Icons.Rounded.ContentCopy,
                        onClick = onCopyConfig,
                        modifier = Modifier.testTag("profile_copy_config_button")
                    )
                }
            }
        }

        // Saved Custom & Built-In Presets
        item {
            SectionHeader(
                title = "Saved Presets",
                subtitle = "Snapshot and switch sensitivity setups anytime",
                accentColor = MaterialTheme.colorScheme.primary,
                trailing = {
                    NeonPrimaryButton(
                        text = "New",
                        icon = Icons.Rounded.BookmarkAdd,
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.testTag("profile_new_preset_button")
                    )
                }
            )
        }

        items(uiState.presets, key = { it.id }) { preset ->
            val isActive = uiState.profile.activePresetName == preset.name
            TacticalCard(
                accentColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.testTag("preset_card_${preset.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                label = if (preset.isBuiltIn) "STARTER" else "CUSTOM",
                                color = if (preset.isBuiltIn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                            if (isActive) {
                                StatusPill(
                                    label = "ACTIVE",
                                    color = MaterialTheme.colorScheme.primary,
                                    icon = Icons.Rounded.Check
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = preset.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "RD ${preset.adsRedDot}% • 3x ${preset.ads3x}% • 4x ${preset.ads4x}% • Gyro RD ${preset.gyroRedDot}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!preset.isBuiltIn) {
                            IconButton(
                                onClick = { presetPendingDelete = preset },
                                modifier = Modifier.testTag("delete_preset_${preset.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete preset ${preset.name}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        IconButton(
                            onClick = { onApplyPreset(preset) },
                            modifier = Modifier.testTag("apply_preset_${preset.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Apply preset ${preset.name}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Reset Settings Zone
        item {
            SectionHeader(
                title = "Reset & Storage",
                subtitle = "Restore factory default calibration safely",
                accentColor = MaterialTheme.colorScheme.error
            )
        }

        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.error) {
                Text(
                    text = "Need a fresh start? Reset your Camera, ADS, Gyroscope, and Device checklist back to balanced defaults.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                NeonOutlinedButton(
                    text = "Reset All Settings",
                    icon = Icons.Rounded.RestartAlt,
                    onClick = { showResetDialog = true },
                    accentColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_reset_dialog_button")
                )
            }
        }

        item { FairPlayBanner() }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showSaveDialog) {
        SavePresetDialog(
            initialName = "${uiState.profile.playerTag} Setup",
            onDismiss = { showSaveDialog = false },
            onSave = { name, notes ->
                onSavePreset(name, notes)
                showSaveDialog = false
            }
        )
    }

    if (presetPendingDelete != null) {
        val target = presetPendingDelete!!
        AlertDialog(
            onDismissRequest = { presetPendingDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete Preset?") },
            text = { Text("Remove \"${target.name}\" from your saved local presets?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePreset(target)
                        presetPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { presetPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        ResetSettingsDialog(
            onDismiss = { showResetDialog = false },
            onConfirmReset = { clearPresets, clearTraining ->
                onResetSettings(clearPresets, clearTraining)
                showResetDialog = false
            }
        )
    }
}

@Composable
private fun ResetSettingsDialog(
    onDismiss: () -> Unit,
    onConfirmReset: (Boolean, Boolean) -> Unit
) {
    var clearCustomPresets by remember { mutableStateOf(false) }
    var clearTraining by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = "Reset Settings?",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "This restores Camera, ADS, Gyroscope, Free Look, and Checklist settings to recommended defaults.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = clearCustomPresets,
                        onCheckedChange = { clearCustomPresets = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.error)
                    )
                    Text("Also delete custom saved presets", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = clearTraining,
                        onCheckedChange = { clearTraining = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.error)
                    )
                    Text("Also clear drill training history", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReset(clearCustomPresets, clearTraining) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_reset_button")
            ) {
                Text("Reset Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
