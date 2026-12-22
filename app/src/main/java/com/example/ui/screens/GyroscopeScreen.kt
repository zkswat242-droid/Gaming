package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.data.model.CatalogData
import com.example.data.model.GyroMode
import com.example.ui.MainUiState
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensitivitySliderCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalSelectableChip

@Composable
fun GyroscopeScreen(
    uiState: MainUiState,
    onUpdateProfile: ((UserProfileEntity) -> UserProfileEntity) -> Unit,
    onApplyRecommendedGyro: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Gyro, 1=ADS Gyro, 2=Guide
    val profile = uiState.profile
    val rec = uiState.recommended
    val hasSensor = uiState.hardware.hasGyroscopeSensor

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Gyroscope Settings",
                subtitle = "Fine-tune wrist tilt sensitivity per scope",
                accentColor = MaterialTheme.colorScheme.secondary,
                trailing = {
                    StatusPill(
                        label = if (hasSensor) "SENSOR OK" else "NO SENSOR",
                        color = if (hasSensor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        icon = if (hasSensor) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber
                    )
                }
            )
        }

        // Hardware Status + Mode Selector Card
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasSensor) "Hardware Gyroscope Detected" else "Hardware Sensor Not Detected",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (hasSensor) {
                                "Read-only sensor check passed on ${uiState.hardware.model}. Calibration is manual in-game."
                            } else {
                                "Emulators or entry phones may lack a hardware gyro; try Scope On or Classic Touch."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "GYROSCOPE MODE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GyroMode.entries.forEach { mode ->
                        TacticalSelectableChip(
                            label = mode.displayName,
                            selected = uiState.currentGyroMode == mode,
                            onClick = { onUpdateProfile { it.copy(gyroMode = mode.name) } },
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("gyro_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = uiState.currentGyroMode.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))

                NeonPrimaryButton(
                    text = "Apply Recommended Gyro",
                    icon = Icons.Rounded.AutoFixHigh,
                    onClick = onApplyRecommendedGyro,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_recommended_gyro_button")
                )
            }
        }

        // Tabs: Base Gyro / ADS Gyro / Guide
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Base Gyro", "ADS Gyro", "Guide").forEachIndexed { index, title ->
                    TacticalSelectableChip(
                        label = title.uppercase(),
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        accentColor = if (index == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gyro_tab_$index")
                    )
                }
            }
        }

        item {
            AnimatedContent(
                targetState = selectedTab,
                label = "gyro_tab_content"
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (tab) {
                        0 -> {
                            SensitivitySliderCard(
                                label = "TPP No Scope",
                                subtitle = "Full-time hip-fire wrist tracking",
                                value = profile.gyroTppNoScope,
                                recommendedValue = rec.gyro.tppNoScope,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_tpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyroTppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "FPP No Scope",
                                subtitle = "Close-quarters snap rotation",
                                value = profile.gyroFppNoScope,
                                recommendedValue = rec.gyro.fppNoScope,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_fpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyroFppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "Red Dot / Holo / Aim Assist",
                                subtitle = "Micro-tracking strafing enemies",
                                value = profile.gyroRedDot,
                                recommendedValue = rec.gyro.redDot,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_rd",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyroRedDot = v) } }
                            )
                            SensitivitySliderCard(
                                label = "2x Scope",
                                subtitle = "Short-mid range tracking tilt",
                                value = profile.gyro2x,
                                recommendedValue = rec.gyro.scope2x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_2x",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyro2x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "3x Scope",
                                subtitle = "Workhorse AR beam gyroscope",
                                value = profile.gyro3x,
                                recommendedValue = rec.gyro.scope3x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_3x",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyro3x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "4x / VSS Scope",
                                subtitle = "Mid-range target lead & follow",
                                value = profile.gyro4x,
                                recommendedValue = rec.gyro.scope4x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_4x",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyro4x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "6x Scope",
                                subtitle = "Steady DMR & spray-down control",
                                value = profile.gyro6x,
                                recommendedValue = rec.gyro.scope6x,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_6x",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyro6x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "8x Scope",
                                subtitle = "Ultra-fine sniper head adjustment",
                                value = profile.gyro8x,
                                recommendedValue = rec.gyro.scope8x,
                                maxValue = 250,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                testTagPrefix = "gyro_8x",
                                onValueChange = { v -> onUpdateProfile { it.copy(gyro8x = v) } }
                            )
                        }

                        1 -> {
                            TacticalCard(accentColor = MaterialTheme.colorScheme.primary) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "ADS Gyro applies only while firing. Keep 5–15% calmer than Base Gyro for tighter recoil.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            SensitivitySliderCard(
                                label = "TPP No Scope (ADS Gyro)",
                                subtitle = "Hip-fire spray recoil tilt",
                                value = profile.adsGyroTppNoScope,
                                recommendedValue = rec.adsGyro.tppNoScope,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_tpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyroTppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "FPP No Scope (ADS Gyro)",
                                subtitle = "First-person firing tilt",
                                value = profile.adsGyroFppNoScope,
                                recommendedValue = rec.adsGyro.fppNoScope,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_fpp",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyroFppNoScope = v) } }
                            )
                            SensitivitySliderCard(
                                label = "Red Dot / Holo (ADS Gyro)",
                                subtitle = "Close-range beam stability",
                                value = profile.adsGyroRedDot,
                                recommendedValue = rec.adsGyro.redDot,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_rd",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyroRedDot = v) } }
                            )
                            SensitivitySliderCard(
                                label = "2x Scope (ADS Gyro)",
                                subtitle = "Controlled 2x pull-down",
                                value = profile.adsGyro2x,
                                recommendedValue = rec.adsGyro.scope2x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_2x",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyro2x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "3x Scope (ADS Gyro)",
                                subtitle = "Long AR spray stabilization",
                                value = profile.adsGyro3x,
                                recommendedValue = rec.adsGyro.scope3x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_3x",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyro3x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "4x / VSS (ADS Gyro)",
                                subtitle = "Mid-range burst tightening",
                                value = profile.adsGyro4x,
                                recommendedValue = rec.adsGyro.scope4x,
                                maxValue = 400,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_4x",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyro4x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "6x Scope (ADS Gyro)",
                                subtitle = "Low-shake distant tracking",
                                value = profile.adsGyro6x,
                                recommendedValue = rec.adsGyro.scope6x,
                                maxValue = 300,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_6x",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyro6x = v) } }
                            )
                            SensitivitySliderCard(
                                label = "8x Scope (ADS Gyro)",
                                subtitle = "Steady bolt-action follow-through",
                                value = profile.adsGyro8x,
                                recommendedValue = rec.adsGyro.scope8x,
                                maxValue = 250,
                                accentColor = MaterialTheme.colorScheme.primary,
                                testTagPrefix = "ads_gyro_8x",
                                onValueChange = { v -> onUpdateProfile { it.copy(adsGyro8x = v) } }
                            )
                        }

                        else -> {
                            CatalogData.gyroGuides.forEach { card ->
                                TacticalCard(accentColor = MaterialTheme.colorScheme.tertiary) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = card.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(
                                            label = card.tag,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = card.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = card.drillTip,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}
