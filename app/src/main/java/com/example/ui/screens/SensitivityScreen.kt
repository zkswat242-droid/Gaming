package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.data.model.AppDestination
import com.example.data.model.Playstyle
import com.example.data.model.SensitivityCategory
import com.example.ui.MainUiState
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensitivitySliderCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalSelectableChip

@Composable
fun SensitivityScreen(
    uiState: MainUiState,
    onUpdateProfile: ((UserProfileEntity) -> UserProfileEntity) -> Unit,
    onApplyRecommended: () -> Unit,
    onSavePreset: (String, String) -> Unit,
    onCopyConfig: () -> Unit,
    onNavigateDevice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeCategory by remember { mutableStateOf(SensitivityCategory.CAMERA) }
    var showSaveDialog by remember { mutableStateOf(false) }

    val rec = uiState.recommended
    val profile = uiState.profile
    val device = uiState.selectedDevice

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Sensitivity Optimizer",
                subtitle = "Tailored for ${device.brand} ${device.modelName} (${device.tier.fpsLabel})",
                trailing = {
                    StatusPill(
                        label = "${device.refreshRateHz}Hz",
                        color = MaterialTheme.colorScheme.secondary,
                        icon = Icons.Rounded.PhoneAndroid
                    )
                }
            )
        }

        // Device & Quick Actions Banner
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DEVICE-BASED RECOMMENDATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${device.recommendedGraphics} • ${device.recommendedFrameRate}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gyro ${uiState.currentGyroMode.displayName} • ${uiState.currentPlaystyle.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    NeonOutlinedButton(
                        text = "Device",
                        icon = Icons.Rounded.PhoneAndroid,
                        onClick = onNavigateDevice,
                        modifier = Modifier.testTag("sens_change_device_button")
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonPrimaryButton(
                        text = "Apply Best",
                        icon = Icons.Rounded.AutoFixHigh,
                        onClick = onApplyRecommended,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("apply_recommended_sens_button")
                    )
                    NeonOutlinedButton(
                        text = "Save",
                        icon = Icons.Rounded.BookmarkAdd,
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.testTag("open_save_preset_button")
                    )
                    NeonOutlinedButton(
                        text = "Copy",
                        icon = Icons.Rounded.ContentCopy,
                        onClick = onCopyConfig,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("copy_sens_config_button")
                    )
                }
            }
        }

        // Playstyle Selector Row
        item {
            Column {
                Text(
                    text = "CONTROL LAYOUT / PLAYSTYLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(Playstyle.entries) { style ->
                        TacticalSelectableChip(
                            label = style.shortLabel,
                            selected = uiState.currentPlaystyle == style,
                            onClick = { onUpdateProfile { it.copy(playstyle = style.name) } },
                            modifier = Modifier.testTag("playstyle_${style.name.lowercase()}")
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = uiState.currentPlaystyle.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Category Tabs (Camera / ADS / Free Look)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SensitivityCategory.entries.forEach { category ->
                    TacticalSelectableChip(
                        label = category.label.uppercase(),
                        selected = activeCategory == category,
                        onClick = { activeCategory = category },
                        accentColor = if (category == SensitivityCategory.ADS) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sens_tab_${category.name.lowercase()}")
                    )
                }
            }
        }

        // Animated Category Content
        item {
            AnimatedContent(
                targetState = activeCategory,
                label = "sens_category_switch"
            ) { category ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (category) {
                        SensitivityCategory.CAMERA -> {
                            SensitivitySliderCard(
                                label = "TPP No Scope",
                                subtitle = "Hip-fire camera sweep speed",
                                value = profile.camTppNoScope,
                                recommendedValue = rec.camera.tppNoScope,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_tpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(camTppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "FPP No Scope",
                                subtitle = "First-person look rotation",
                                value = profile.camFppNoScope,
                                recommendedValue = rec.camera.fppNoScope,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_fpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(camFppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "Red Dot / Holo / Aim Assist",
                                subtitle = "Close-range optic tracking",
                                value = profile.camRedDot,
                                recommendedValue = rec.camera.redDot,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_rd",
                                onValueChange = { v -> onUpdateProfile { it.copy(camRedDot = v) } }
                            )
                            SensitivitySliderCard(
                                label = "2x Scope",
                                subtitle = "Short-mid target acquisition",
                                value = profile.cam2x,
                                recommendedValue = rec.camera.scope2x,
                                maxValue = 200,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_2x",
                                onValueChange = { v -> onUpdateProfile { it.copy(cam2x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "3x Scope",
                                subtitle = "Versatile spray tracking optic",
                                value = profile.cam3x,
                                recommendedValue = rec.camera.scope3x,
                                maxValue = 150,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_3x",
                                onValueChange = { v -> onUpdateProfile { it.copy(cam3x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "4x / VSS Scope",
                                subtitle = "Mid-range AR & DMR panning",
                                value = profile.cam4x,
                                recommendedValue = rec.camera.scope4x,
                                maxValue = 120,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_4x",
                                onValueChange = { v -> onUpdateProfile { it.copy(cam4x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "6x Scope",
                                subtitle = "Long-range scouting & zoom",
                                value = profile.cam6x,
                                recommendedValue = rec.camera.scope6x,
                                maxValue = 100,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_6x",
                                onValueChange = { v -> onUpdateProfile { it.copy(cam6x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "8x Scope",
                                subtitle = "Bolt-action sniper precision",
                                value = profile.cam8x,
                                recommendedValue = rec.camera.scope8x,
                                maxValue = 80,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "cam_8x",
                                onValueChange = { v -> onUpdateProfile { it.copy(cam8x = v) } }
                            )
                        }

                        SensitivityCategory.ADS -> {
                            SensitivitySliderCard(
                                label = "TPP No Scope (ADS)",
                                subtitle = "Firing hip-fire vertical pull",
                                value = profile.adsTppNoScope,
                                recommendedValue = rec.ads.tppNoScope,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_tpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsTppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "FPP No Scope (ADS)",
                                subtitle = "First-person firing control",
                                value = profile.adsFppNoScope,
                                recommendedValue = rec.ads.fppNoScope,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_fpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsFppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "Red Dot / Holo (ADS)",
                                subtitle = "Spray pull-down under fire",
                                value = profile.adsRedDot,
                                recommendedValue = rec.ads.redDot,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_rd",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsRedDot = v) } }
                            )
                            SensitivitySliderCard(
                                label = "2x Scope (ADS)",
                                subtitle = "Balanced mid-close sprays",
                                value = profile.ads2x,
                                recommendedValue = rec.ads.scope2x,
                                maxValue = 200,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_2x",
                                onValueChange = { v -> onUpdateProfile { it.copy(ads2x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "3x Scope (ADS)",
                                subtitle = "Primary AR beam stability",
                                value = profile.ads3x,
                                recommendedValue = rec.ads.scope3x,
                                maxValue = 150,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_3x",
                                onValueChange = { v -> onUpdateProfile { it.copy(ads3x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "4x / VSS (ADS)",
                                subtitle = "Controlled burst pull-down",
                                value = profile.ads4x,
                                recommendedValue = rec.ads.scope4x,
                                maxValue = 120,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_4x",
                                onValueChange = { v -> onUpdateProfile { it.copy(ads4x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "6x Scope (ADS)",
                                subtitle = "Smooth tap-fire follow-up",
                                value = profile.ads6x,
                                recommendedValue = rec.ads.scope6x,
                                maxValue = 100,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_6x",
                                onValueChange = { v -> onUpdateProfile { it.copy(ads6x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "8x Scope (ADS)",
                                subtitle = "Sniper quick-shot reset",
                                value = profile.ads8x,
                                recommendedValue = rec.ads.scope8x,
                                maxValue = 80,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "ads_8x",
                                onValueChange = { v -> onUpdateProfile { it.copy(ads8x = v) } }
                            )
                        }

                        SensitivityCategory.FREE_LOOK -> {
                            SensitivitySliderCard(
                                label = "Camera (Character / Vehicle)",
                                subtitle = "Eye icon look around while sprinting or driving",
                                value = profile.freeLookTpp,
                                recommendedValue = rec.freeLook.tppCamera,
                                maxValue = 250,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "fl_tpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(freeLookTpp = v) } }
                            )
                            SensitivitySliderCard(
                                label = "Parachuting Camera",
                                subtitle = "Spot landing squads before touchdown",
                                value = profile.freeLookParachute,
                                recommendedValue = rec.freeLook.parachuting,
                                maxValue = 250,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "fl_para",
                                onValueChange = { v -> onUpdateProfile { it.copy(freeLookParachute = v) } }
                            )
                            SensitivitySliderCard(
                                label = "FPP Free Look",
                                subtitle = "Head turn sensitivity in first-person mode",
                                value = profile.freeLookFpp,
                                recommendedValue = rec.freeLook.fppCamera,
                                maxValue = 250,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "fl_fpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(freeLookFpp = v) } }
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showSaveDialog) {
        SavePresetDialog(
            initialName = "${device.modelName} Custom",
            onDismiss = { showSaveDialog = false },
            onSave = { name, notes ->
                onSavePreset(name, notes)
                showSaveDialog = false
            }
        )
    }
}
