package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CatalogData
import com.example.data.model.GripAttachment
import com.example.data.model.MuzzleAttachment
import com.example.data.model.TrainingRoutine
import com.example.data.model.WeaponProfile
import com.example.ui.ActiveDrillTimer
import com.example.ui.MainUiState
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TacticalSelectableChip
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun RecoilTrainingScreen(
    uiState: MainUiState,
    onToggleTimer: (String, Int) -> Unit,
    onResetTimer: () -> Unit,
    onCompleteRoutine: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedWeapon by remember { mutableStateOf(CatalogData.weapons.first()) }
    var selectedMuzzle by remember { mutableStateOf(MuzzleAttachment.COMPENSATOR) }
    var selectedGrip by remember { mutableStateOf(GripAttachment.VERTICAL) }
    var expandedRoutineId by remember { mutableStateOf<String?>(CatalogData.trainingRoutines.first().id) }

    val effectiveGrip = if (selectedWeapon.supportsGrip) selectedGrip else GripAttachment.NONE
    val verticalReductionPct = ((1f - selectedMuzzle.verticalMult * effectiveGrip.verticalMult) * 100f).roundToInt()
    val horizontalReductionPct = ((1f - selectedMuzzle.horizontalMult * effectiveGrip.horizontalMult) * 100f).roundToInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                        RoundedCornerShape(18.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_recoil_banner),
                    contentDescription = stringResource(R.string.cd_recoil_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xEE05070A), Color(0xBB05070A), Color(0x3305070A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(
                        label = "${uiState.totalCompletedDrills} LOGGED • ${uiState.totalMinutesTrained} MIN",
                        color = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Rounded.Timer
                    )
                    Column {
                        Text(
                            text = "RECOIL & AIM LAB",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Visual spray curves, attachment math & guided range timers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Weapon Selector
        item {
            SectionHeader(
                title = "Spray Pattern Lab",
                subtitle = "Compare naked spray (dashed) vs equipped attachments (solid neon)",
                accentColor = MaterialTheme.colorScheme.primary
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CatalogData.weapons) { weapon ->
                    TacticalSelectableChip(
                        label = weapon.name,
                        selected = selectedWeapon.id == weapon.id,
                        onClick = { selectedWeapon = weapon },
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("weapon_${weapon.id}")
                    )
                }
            }
        }

        // Spray Pattern Visualizer Canvas Card
        item {
            TacticalCard(accentColor = MaterialTheme.colorScheme.primary) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${selectedWeapon.name}  •  ${selectedWeapon.caliber}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "DMG ${selectedWeapon.baseDamage} • ${selectedWeapon.fireRateRpm} RPM • ${selectedWeapon.recoilDifficulty} Recoil",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        label = "-$verticalReductionPct% V",
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(12.dp))

                SprayPatternCanvas(
                    weapon = selectedWeapon,
                    verticalMultiplier = selectedMuzzle.verticalMult * effectiveGrip.verticalMult,
                    horizontalMultiplier = selectedMuzzle.horizontalMult * effectiveGrip.horizontalMult,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendDot("Base Pattern", MaterialTheme.colorScheme.error.copy(alpha = 0.75f))
                    LegendDot("With Attachments", MaterialTheme.colorScheme.primary)
                    Text(
                        text = "H: -$horizontalReductionPct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "MUZZLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MuzzleAttachment.entries) { muzzle ->
                        TacticalSelectableChip(
                            label = muzzle.label,
                            selected = selectedMuzzle == muzzle,
                            onClick = { selectedMuzzle = muzzle },
                            accentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                if (selectedWeapon.supportsGrip) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "FOREGRIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GripAttachment.entries) { grip ->
                            TacticalSelectableChip(
                                label = grip.label,
                                selected = selectedGrip == grip,
                                onClick = { selectedGrip = grip },
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "BEST SETUP: ${selectedWeapon.recommendedSetup}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = selectedWeapon.coachingNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Training Routines Header
        item {
            SectionHeader(
                title = "Training Routines",
                subtitle = "Run the countdown timer inside Training Grounds",
                accentColor = MaterialTheme.colorScheme.tertiary
            )
        }

        items(CatalogData.trainingRoutines, key = { it.id }) { routine ->
            val progress = uiState.trainingProgress[routine.id]
            val isExpanded = expandedRoutineId == routine.id
            val isTimerForThis = uiState.activeDrillTimer?.routineId == routine.id

            RoutineCard(
                routine = routine,
                completedCount = progress?.completedCount ?: 0,
                completedToday = progress?.lastCompletedDate == uiState.todayKey,
                isExpanded = isExpanded,
                activeTimer = if (isTimerForThis) uiState.activeDrillTimer else null,
                onToggleExpand = {
                    expandedRoutineId = if (isExpanded) null else routine.id
                },
                onToggleTimer = { onToggleTimer(routine.id, routine.durationMinutes) },
                onResetTimer = onResetTimer,
                onMarkDone = { onCompleteRoutine(routine.id, routine.durationMinutes) }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun SprayPatternCanvas(
    weapon: WeaponProfile,
    verticalMultiplier: Float,
    horizontalMultiplier: Float,
    modifier: Modifier = Modifier
) {
    val baseColor = MaterialTheme.colorScheme.error
    val tunedColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val padX = 28.dp.toPx()
        val padTop = 22.dp.toPx()
        val padBottom = 20.dp.toPx()
        val centerX = w / 2f
        val maxSpanX = (w / 2f) - padX
        val usableH = h - padTop - padBottom

        // Draw tactical grid lines
        for (i in 0..4) {
            val y = padTop + (usableH * i / 4f)
            drawLine(
                color = gridColor,
                start = Offset(12.dp.toPx(), y),
                end = Offset(w - 12.dp.toPx(), y),
                strokeWidth = 1.dp.toPx()
            )
        }
        drawLine(
            color = gridColor,
            start = Offset(centerX, 10.dp.toPx()),
            end = Offset(centerX, h - 10.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
        )

        fun mapPoint(xNorm: Float, yClimb: Float, xMult: Float, yMult: Float): Offset {
            val px = centerX + (xNorm * xMult * maxSpanX * 1.45f)
            val py = (h - padBottom) - (yClimb * yMult * usableH)
            return Offset(px.coerceIn(14f, w - 14f), py.coerceIn(14f, h - 14f))
        }

        // Base unattached path
        val basePath = Path()
        weapon.baseSpray.forEachIndexed { idx, pt ->
            val mapped = mapPoint(pt.xOffset, pt.yClimb, 1f, 1f)
            if (idx == 0) basePath.moveTo(mapped.x, mapped.y) else basePath.lineTo(mapped.x, mapped.y)
        }
        drawPath(
            path = basePath,
            color = baseColor.copy(alpha = 0.65f),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            )
        )

        // Tuned attached path
        val tunedPath = Path()
        weapon.baseSpray.forEachIndexed { idx, pt ->
            val mapped = mapPoint(pt.xOffset, pt.yClimb, horizontalMultiplier, verticalMultiplier)
            if (idx == 0) tunedPath.moveTo(mapped.x, mapped.y) else tunedPath.lineTo(mapped.x, mapped.y)
        }
        drawPath(
            path = tunedPath,
            color = tunedColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Plot bullet impacts
        weapon.baseSpray.forEach { pt ->
            val basePt = mapPoint(pt.xOffset, pt.yClimb, 1f, 1f)
            drawCircle(color = baseColor.copy(alpha = 0.55f), radius = 3.5.dp.toPx(), center = basePt)
            val tunedPt = mapPoint(pt.xOffset, pt.yClimb, horizontalMultiplier, verticalMultiplier)
            drawCircle(color = tunedColor.copy(alpha = 0.3f), radius = 7.dp.toPx(), center = tunedPt)
            drawCircle(color = tunedColor, radius = 3.5.dp.toPx(), center = tunedPt)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RoutineCard(
    routine: TrainingRoutine,
    completedCount: Int,
    completedToday: Boolean,
    isExpanded: Boolean,
    activeTimer: ActiveDrillTimer?,
    onToggleExpand: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onMarkDone: () -> Unit
) {
    val accent = when (routine.difficulty) {
        "Beginner" -> MaterialTheme.colorScheme.primary
        "Intermediate" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    TacticalCard(
        accentColor = if (completedToday) MaterialTheme.colorScheme.primary else accent,
        modifier = Modifier.testTag("routine_card_${routine.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(label = routine.difficulty.uppercase(), color = accent)
                    StatusPill(label = "${routine.durationMinutes} MIN", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (completedToday) {
                        StatusPill(
                            label = "DONE TODAY",
                            color = MaterialTheme.colorScheme.primary,
                            icon = Icons.Rounded.CheckCircle
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${routine.weaponFocus}  •  Completed $completedCount×",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (isExpanded) "Collapse routine" else "Expand routine",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Text(
                    text = routine.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                routine.steps.forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "TARGET: ${routine.targetMetric}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                if (activeTimer != null) {
                    Spacer(Modifier.height(10.dp))
                    val mins = activeTimer.remainingSeconds / 60
                    val secs = activeTimer.remainingSeconds % 60
                    val progress = 1f - (activeTimer.remainingSeconds.toFloat() / activeTimer.totalSeconds.coerceAtLeast(1))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeTimer.isRunning) "DRILL ACTIVE" else "PAUSED",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(onClick = onResetTimer) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Reset drill timer",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = accent,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonPrimaryButton(
                        text = when {
                            activeTimer?.isRunning == true -> "Pause"
                            activeTimer != null -> "Resume"
                            else -> "Start Timer"
                        },
                        icon = if (activeTimer?.isRunning == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        onClick = onToggleTimer,
                        containerColor = accent,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("timer_toggle_${routine.id}")
                    )
                    NeonOutlinedButton(
                        text = "Log Done",
                        icon = Icons.Rounded.CheckCircle,
                        onClick = onMarkDone,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("log_done_${routine.id}")
                    )
                }
            }
        }
    }
}
