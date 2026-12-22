package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogData
import com.example.data.model.DeviceSpec
import com.example.data.model.DeviceTier
import com.example.ui.MainUiState
import com.example.ui.components.FairPlayBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalSelectableChip
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DeviceSettingsScreen(
    uiState: MainUiState,
    onSelectDevice: (String) -> Unit,
    onRefreshHardware: () -> Unit,
    onToggleChecklistItem: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTierFilter by remember { mutableStateOf<DeviceTier?>(null) }

    val filteredDevices = remember(searchQuery, selectedTierFilter) {
        CatalogData.devices.filter { spec ->
            val matchesQuery = searchQuery.isBlank() ||
                "${spec.brand} ${spec.modelName}".contains(searchQuery.trim(), ignoreCase = true)
            val matchesTier = selectedTierFilter == null || spec.tier == selectedTierFilter
            matchesQuery && matchesTier
        }
    }

    val activeDevice = uiState.selectedDevice
    val hw = uiState.hardware
    val totalChecks = CatalogData.optimizationChecklist.size
    val checkedCount = uiState.checklistCheckedCount

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Device & FPS Center",
                subtitle = "Live display refresh info & safe performance tuning",
                accentColor = MaterialTheme.colorScheme.secondary,
                trailing = {
                    IconButton(
                        onClick = onRefreshHardware,
                        modifier = Modifier.testTag("refresh_hardware_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh hardware info",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        }

        // Real On-Device Hardware Readout
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.secondary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "THIS DEVICE (LIVE SCAN)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${hw.manufacturer} ${hw.model}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    StatusPill(
                        label = "${hw.activeRefreshRateHz} Hz",
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HardwareSpecBox(
                        label = "MODES",
                        value = hw.supportedRefreshRates.joinToString("/") { "${it}Hz" },
                        modifier = Modifier.weight(1f)
                    )
                    HardwareSpecBox(
                        label = "GYRO SENSOR",
                        value = if (hw.hasGyroscopeSensor) "AVAILABLE" else "MISSING",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (hw.androidVersion.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = hw.androidVersion,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Profile FPS & Graphics Card
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE DEVICE PROFILE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${activeDevice.brand} ${activeDevice.modelName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    StatusPill(
                        label = activeDevice.tier.fpsLabel,
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Rounded.Speed
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HardwareSpecBox("GRAPHICS", activeDevice.recommendedGraphics, Modifier.weight(1f))
                    HardwareSpecBox("FRAME RATE", activeDevice.recommendedFrameRate, Modifier.weight(1f))
                    HardwareSpecBox("TOUCH", "${activeDevice.touchSamplingHz}Hz", Modifier.weight(1f))
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = activeDevice.thermalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(8.dp))
                activeDevice.tips.forEach { tip ->
                    Text(
                        text = "• $tip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        // Optimization Checklist
        item {
            SectionHeader(
                title = "FPS Optimization Checklist",
                subtitle = "$checkedCount of $totalChecks steps completed",
                accentColor = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { if (totalChecks == 0) 0f else checkedCount.toFloat() / totalChecks },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }

        items(CatalogData.optimizationChecklist, key = { it.id }) { item ->
            val checked = uiState.checklistStates[item.id] == true
            val impactColor = when (item.impactLabel) {
                "HIGH" -> MaterialTheme.colorScheme.primary
                "MED" -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            TacticalCard(
                accentColor = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                onClick = { onToggleChecklistItem(item.id, !checked) },
                modifier = Modifier.testTag("checklist_${item.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (checked) "Completed" else "Not completed",
                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    StatusPill(label = item.impactLabel, color = impactColor)
                }
            }
        }

        // Device Model Selector Catalog
        item {
            SectionHeader(
                title = "Select Device Model",
                subtitle = "Updates recommended sensitivity & frame rate targets",
                accentColor = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search phone model (e.g., S24, ROG, POCO)") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("device_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    TacticalSelectableChip(
                        label = "All Tiers",
                        selected = selectedTierFilter == null,
                        onClick = { selectedTierFilter = null },
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }
                items(DeviceTier.entries) { tier ->
                    TacticalSelectableChip(
                        label = tier.fpsLabel,
                        selected = selectedTierFilter == tier,
                        onClick = {
                            selectedTierFilter = if (selectedTierFilter == tier) null else tier
                        },
                        accentColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        items(filteredDevices, key = { it.id }) { spec ->
            DeviceOptionCard(
                spec = spec,
                selected = spec.id == activeDevice.id,
                onClick = { onSelectDevice(spec.id) }
            )
        }

        if (filteredDevices.isEmpty()) {
            item {
                TacticalCard {
                    Text(
                        text = "No matching device models found. Clear your search filter to see all 12 calibrated profiles.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { FairPlayBanner() }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun HardwareSpecBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun DeviceOptionCard(
    spec: DeviceSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    TacticalCard(
        accentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        containerColor = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        onClick = onClick,
        modifier = Modifier.testTag("device_option_${spec.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "${spec.brand} ${spec.modelName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${spec.refreshRateHz}Hz • ${spec.recommendedGraphics} • ${spec.maxFpsTarget}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                StatusPill(
                    label = "ACTIVE",
                    color = MaterialTheme.colorScheme.primary,
                    icon = Icons.Rounded.CheckCircle
                )
            } else {
                StatusPill(label = spec.tier.fpsLabel, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
