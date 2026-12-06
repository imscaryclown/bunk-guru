package com.bunkguru.app.feature.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.AiConfidenceBadge
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.ImportConflictModeCard
import com.bunkguru.app.core.ui.components.ImportReviewBottomBar
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily

@Composable
fun TimetableReviewScreen(
    onBack: () -> Unit,
    onImportComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TimetableReviewViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is UiEvent.ShowMessage) {
                snackbarHostState.showSnackbar(
                    message = event.message,
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.completed.collect {
            onImportComplete()
        }
    }

    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val slots = uiState.parsedSlots
    val groupedByDay = remember(slots) {
        slots.groupBy { it.dayOfWeek.coerceIn(0, 6) }
            .toSortedMap()
            .mapValues { (_, daySlots) -> daySlots.sortedBy { it.startTime } }
    }
    val avgConfidence = if (slots.isEmpty()) {
        0.0
    } else {
        slots.sumOf { it.confidence } / slots.size.toDouble()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "Review Imported Schedule",
                showBackButton = true,
                onBackClick = onBack,
                showLogo = false,
            )

            if (uiState.isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.primary)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                    ) {
                        AiConfidenceBadge(avgConfidence = avgConfidence)

                        Spacer(modifier = Modifier.height(24.dp))

                        if (uiState.existingSlots.isNotEmpty()) {
                            ImportConflictModeCard(
                                title = "Existing Schedule Detected",
                                headerIcon = Icons.Outlined.Info,
                                accentColor = colors.primary,
                                mergeSubtitle = "Add new classes, keep existing ones",
                                replaceTitle = "Start Fresh",
                                replaceSubtitle = "Delete old schedule, keep attendance history",
                                selected = uiState.conflictMode,
                                onSelect = viewModel::setConflictMode,
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        if (slots.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No classes found in input",
                                    fontFamily = InterFontFamily,
                                    color = colors.textMuted,
                                )
                            }
                        } else {
                            groupedByDay.forEach { (day, daySlots) ->
                                DaySection(
                                    dayName = ScheduleUiState.DAY_NAMES[day],
                                    slots = daySlots,
                                    isDark = isDark,
                                )
                            }
                        }
                    }

                    ImportReviewBottomBar(
                        importEnabled = slots.isNotEmpty(),
                        isDark = isDark,
                        onCancel = onBack,
                        onImportAll = viewModel::importAll,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
}

@Composable
private fun DaySection(
    dayName: String,
    slots: List<ParsedSlot>,
    isDark: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
    ) {
        Text(
            text = dayName,
            fontFamily = InterFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = BunkTheme.colors.textMain,
        )
        Spacer(modifier = Modifier.height(12.dp))
        slots.forEach { slot ->
            ReviewedSlotCard(slot = slot, isDark = isDark)
        }
    }
}

@Composable
private fun ReviewedSlotCard(
    slot: ParsedSlot,
    isDark: Boolean,
) {
    val hasWarning = slot.confidence < 0.7 ||
        slot.room.equals("unknown", ignoreCase = true) ||
        slot.room.isEmpty()

    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (hasWarning) {
        BunkPalette.OutlineVariantLight
    } else {
        Color(0xFF4F46E5)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(2.dp, borderColor, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${TimeFormatter.formatTime(slot.startTime)} - ${slot.subjectName}",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Room: ${slot.room} • ${slot.slotType}",
                fontFamily = InterFontFamily,
                color = if (hasWarning) BunkPalette.RedBg else BunkPalette.OutlineLight,
                fontSize = 12.sp,
            )
        }
        Icon(
            imageVector = if (hasWarning) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = if (hasWarning) BunkPalette.RedBg else Color(0xFF16A34A),
        )
    }
}
