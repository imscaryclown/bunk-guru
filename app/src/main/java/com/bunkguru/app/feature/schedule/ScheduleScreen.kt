package com.bunkguru.app.feature.schedule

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BatchImportSuccessDialog
import com.bunkguru.app.core.ui.components.BatchShareSheet
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.HeaderIconButton
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.data.model.ScheduleSlot

private val SLOT_ACCENT_COLORS = listOf(
    BunkPalette.PrimaryLight,
    BunkPalette.SecondaryLight,
    Color(0xFF006A7C),
)

@Composable
fun ScheduleScreen(
    onOpenTimetableImport: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScheduleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<ScheduleSlot?>(null) }
    var showShareSheet by remember { mutableStateOf(false) }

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

    LaunchedEffect(uiState.successDialogStats) {
        if (uiState.successDialogStats != null) {
            showShareSheet = false
        }
    }

    val colors = BunkTheme.colors
    val view = LocalView.current
    val daySlots = remember(uiState.scheduleSlots, uiState.selectedDay) {
        uiState.selectedDaySlots
    }
    val subjectsById = remember(uiState.subjects) {
        uiState.subjects.associateBy { it.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            PageHeader(
                title = "This Week",
                padding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 8.dp),
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderIconButton(
                            icon = Icons.Outlined.FileDownload,
                            onClick = onOpenTimetableImport,
                            contentDescription = "Import Timetable",
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HeaderIconButton(
                            icon = Icons.Outlined.PeopleOutline,
                            onClick = {
                                viewModel.clearGeneratedCode()
                                showShareSheet = true
                            },
                            contentDescription = "Share Timetable",
                        )
                    }
                },
            )

            WeekDaySelectorStrip(
                weekDays = uiState.weekDays,
                selectedDay = uiState.selectedDay,
                onSelectDay = viewModel::selectDay,
            )

            Spacer(modifier = Modifier.height(4.dp))

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "scheduleLoadTransition",
                skeletonContent = {
                    ScheduleSkeletonBody(modifier = Modifier.fillMaxSize())
                },
            ) {
                if (daySlots.isEmpty()) {
                    EmptyScheduleState(
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            top = 16.dp,
                            end = 20.dp,
                            bottom = 120.dp,
                        ),
                    ) {
                        itemsIndexed(daySlots, key = { _, slot -> slot.id }) { index, slot ->
                            ScheduleSlotCard(
                                slot = slot,
                                subject = subjectsById[slot.subjectId],
                                accentColor = SLOT_ACCENT_COLORS[index % SLOT_ACCENT_COLORS.size],
                                onClick = { editingSlot = slot },
                            )
                        }
                        item(key = "schedule_nav_clearance") {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                if (uiState.subjects.isEmpty()) {
                    viewModel.notifyMissingSubjects()
                } else {
                    showAddSheet = true
                }
            },
            shape = CircleShape,
            containerColor = Color(0xFF4F46E5),
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = 93.dp, end = 19.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Add Time Slot",
                modifier = Modifier.size(28.dp),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 20.dp, end = 20.dp),
        )
    }

    if (showAddSheet) {
        AddSlotSheet(
            subjects = uiState.subjects,
            initialDay = uiState.selectedDay,
            onDismiss = { showAddSheet = false },
            onAdd = viewModel::addSlot,
        )
    }

    editingSlot?.let { slot ->
        EditSlotSheet(
            slot = slot,
            subjects = uiState.subjects,
            onDismiss = { editingSlot = null },
            onSave = { subjectId, dayOfWeek, startTime, endTime, slotType, room ->
                viewModel.updateSlot(
                    slotId = slot.id,
                    subjectId = subjectId,
                    dayOfWeek = dayOfWeek,
                    time = startTime,
                    endTime = endTime,
                    slotType = slotType,
                    room = room,
                )
            },
            onDelete = { viewModel.deleteSlot(slot.id) },
        )
    }

    if (showShareSheet) {
        BatchShareSheet(
            generatedCode = uiState.generatedShareCode,
            isGenerating = uiState.isGeneratingCode,
            isLoadingShareCode = uiState.isLoadingShareCode,
            onLoadCode = viewModel::loadBatchSchedule,
            onGenerateCode = viewModel::generateShareCode,
            onDismiss = { showShareSheet = false },
        )
    }

    uiState.successDialogStats?.let { (subCount, slotCount) ->
        BatchImportSuccessDialog(
            title = "Batch Joined Successfully!",
            subtitle = "Your course tracker and timetable are now synced with this batch.",
            subjectCount = subCount,
            slotCount = slotCount,
            onDone = viewModel::dismissSuccessDialog,
        )
    }
}

@Composable
private fun ScheduleSkeletonBody(modifier: Modifier = Modifier) {
    val colors = BunkTheme.colors
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(3) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(colors.bgSurface)
                    .padding(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonLoader(width = 110.dp, height = 18.dp, cornerRadius = 6.dp)
                    SkeletonLoader(width = 64.dp, height = 22.dp, cornerRadius = 8.dp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonLoader(width = 40.dp, height = 40.dp, cornerRadius = 10.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    SkeletonLoader(width = 170.dp, height = 16.dp, cornerRadius = 6.dp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                SkeletonLoader(width = 130.dp, height = 12.dp, cornerRadius = 4.dp)
            }
        }
    }
}
