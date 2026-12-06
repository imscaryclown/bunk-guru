package com.bunkguru.app.feature.schedule

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.util.TimeFormatter
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.components.SheetDragHandle
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.components.subjectIconForName
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject

@Composable
internal fun WeekDaySelectorStrip(
    weekDays: List<WeekDayPill>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        weekDays.forEach { pill ->
            val isActive = pill.dayIndex == selectedDay
            val pillShape = RoundedCornerShape(14.dp)
            val bgColor = when {
                isActive -> BunkPalette.PrimaryLight
                isDark -> Color.White.copy(alpha = 0.05f)
                else -> BunkPalette.BgSurfaceLowLight
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .then(
                        if (isActive) {
                            Modifier.shadow(
                                elevation = 8.dp,
                                shape = pillShape,
                                ambientColor = BunkPalette.PrimaryLight.copy(alpha = 0.30f),
                                spotColor = BunkPalette.PrimaryLight.copy(alpha = 0.30f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(pillShape)
                    .background(bgColor)
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TICK)
                        onSelectDay(pill.dayIndex)
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = pill.label,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (isActive) BunkPalette.PrimaryFixed else BunkPalette.OutlineLight,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${pill.dayOfMonth}",
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) Color.White else colors.textMain,
                )
            }
        }
    }
}

@Composable
internal fun ScheduleSlotCard(
    slot: ScheduleSlot,
    subject: Subject?,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val cardShape = RoundedCornerShape(16.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    val isPractical = slot.slotType == "practical"
    val timeRange = if (slot.endTime.isNotEmpty()) {
        "${TimeFormatter.formatTime(slot.time)} - ${TimeFormatter.formatTime(slot.endTime)}"
    } else {
        TimeFormatter.formatTime(slot.time)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .shadow(
                elevation = if (isDark) 4.dp else 3.dp,
                shape = cardShape,
                ambientColor = accentColor.copy(alpha = if (isDark) 0.08f else 0.04f),
                spotColor = accentColor.copy(alpha = if (isDark) 0.08f else 0.04f),
            )
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, cardShape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .height(IntrinsicSize.Min),
    ) {
        // Left 4.dp accent bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
        ) {
            // Top Row: Time Range & Slot Type Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeRange,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMain.copy(alpha = 0.75f),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isPractical) {
                                BunkPalette.SecondaryLight.copy(alpha = 0.12f)
                            } else {
                                BunkPalette.PrimaryLight.copy(alpha = 0.12f)
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = if (isPractical) "Practical" else "Theory",
                        fontFamily = InterFontFamily,
                        color = if (isPractical) {
                            BunkPalette.SecondaryLight
                        } else {
                            BunkPalette.PrimaryLight
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Row: Subject Icon + Title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = subjectIconForName(subject?.icon ?: "school"),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = subject?.name ?: "Unknown",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 18.75.sp,
                    color = colors.textMain,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Row: Room & Optional Professor
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = BunkPalette.OutlineLight,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = slot.room.ifEmpty { "TBD" },
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                )

                val professor = subject?.professor.orEmpty()
                if (professor.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•",
                        fontFamily = InterFontFamily,
                        color = BunkPalette.OutlineLight,
                        fontSize = 11.sp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        tint = BunkPalette.OutlineLight,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = professor,
                        fontFamily = InterFontFamily,
                        color = BunkPalette.OutlineLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
internal fun EmptyScheduleState(modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(400)),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF006A7C).copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF00505F),
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Classes Today",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add time slots to build your weekly schedule.",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
internal fun AddSlotSheet(
    subjects: List<Subject>,
    initialDay: Int,
    onDismiss: () -> Unit,
    onAdd: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
) {
    SlotEditorModalSheet(
        title = "Add Time Slot",
        subjects = subjects,
        initialSubjectId = subjects.firstOrNull()?.id.orEmpty(),
        initialDay = initialDay,
        initialType = "theory",
        initialStartTime = "09:00",
        initialEndTime = "10:00",
        initialRoom = "",
        isEdit = false,
        onDismiss = onDismiss,
        onSubmit = { subId, day, start, end, type, room ->
            onAdd(subId, day, start, end, type, room)
            onDismiss()
        },
        onDelete = null,
    )
}

@Composable
internal fun EditSlotSheet(
    slot: ScheduleSlot,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
    onDelete: () -> Unit,
) {
    SlotEditorModalSheet(
        title = "Edit Time Slot",
        subjects = subjects,
        initialSubjectId = slot.subjectId,
        initialDay = slot.dayOfWeek,
        initialType = slot.slotType,
        initialStartTime = slot.time,
        initialEndTime = slot.endTime,
        initialRoom = slot.room,
        isEdit = true,
        onDismiss = onDismiss,
        onSubmit = { subId, day, start, end, type, room ->
            onSave(subId, day, start, end, type, room)
            onDismiss()
        },
        onDelete = onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlotEditorModalSheet(
    title: String,
    subjects: List<Subject>,
    initialSubjectId: String,
    initialDay: Int,
    initialType: String,
    initialStartTime: String,
    initialEndTime: String,
    initialRoom: String,
    isEdit: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        subjectId: String,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        slotType: String,
        room: String,
    ) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSubjectId by remember(initialSubjectId) { mutableStateOf(initialSubjectId) }
    var selectedDay by remember(initialDay) { mutableIntStateOf(initialDay.coerceIn(0, 6)) }
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var startTime by remember(initialStartTime) { mutableStateOf(initialStartTime) }
    var endTime by remember(initialEndTime) { mutableStateOf(initialEndTime) }
    var room by remember(initialRoom) { mutableStateOf(initialRoom) }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var dayMenuExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedSubjectName = subjects.firstOrNull { it.id == selectedSubjectId }?.name
        ?: subjects.firstOrNull()?.name
        ?: "Select subject"
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.85f).dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = if (isDark) Color(0xFF1D2022) else Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Subject dropdown
            SheetFieldLabel("SUBJECT")
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                DropdownSelectorBox(
                    label = selectedSubjectName,
                    isDark = isDark,
                    onClick = { subjectMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = subjectMenuExpanded,
                    onDismissRequest = { subjectMenuExpanded = false },
                    containerColor = if (isDark) Color(0xFF1D2022) else Color.White,
                ) {
                    subjects.forEach { subject ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = subject.name,
                                    fontFamily = InterFontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = BunkTheme.colors.textMain,
                                )
                            },
                            onClick = {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                selectedSubjectId = subject.id
                                subjectMenuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Day dropdown
            SheetFieldLabel("DAY")
            Spacer(modifier = Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                DropdownSelectorBox(
                    label = ScheduleUiState.DAY_NAMES[selectedDay],
                    isDark = isDark,
                    onClick = { dayMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = dayMenuExpanded,
                    onDismissRequest = { dayMenuExpanded = false },
                    containerColor = if (isDark) Color(0xFF1D2022) else Color.White,
                ) {
                    ScheduleUiState.DAY_NAMES.forEachIndexed { index, dayName ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = dayName,
                                    fontFamily = InterFontFamily,
                                    color = BunkTheme.colors.textMain,
                                )
                            },
                            onClick = {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                selectedDay = index
                                dayMenuExpanded = false
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Class Type Toggle Chips
            SheetFieldLabel("CLASS TYPE")
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SlotTypeChip(
                    label = "THEORY",
                    selected = selectedType == "theory",
                    onClick = { selectedType = "theory" },
                    modifier = Modifier.weight(1f),
                )
                SlotTypeChip(
                    label = "PRACTICAL",
                    selected = selectedType == "practical",
                    onClick = { selectedType = "practical" },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Times
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CustomTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    hintText = "e.g. 09:00",
                    labelText = "START TIME (HH:MM)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.weight(1f),
                )
                CustomTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    hintText = "e.g. 10:00",
                    labelText = "END TIME (HH:MM)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            CustomTextField(
                value = room,
                onValueChange = { room = it },
                hintText = "e.g. Room 302",
                labelText = "ROOM / LOCATION",
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (!isEdit) {
                CustomButton(
                    color = Color(0xFF4F46E5),
                    hapticEffect = BunkHapticEffect.CONFIRM,
                    onClick = {
                        if (selectedSubjectId.isEmpty()) return@CustomButton
                        onSubmit(selectedSubjectId, selectedDay, startTime, endTime, selectedType, room)
                    },
                ) {
                    Text(
                        text = "ADD SLOT",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CustomButton(
                        color = if (isDark) {
                            Color(0xFF282C2F)
                        } else {
                            Color(0xFFEF4444).copy(alpha = 0.06f)
                        },
                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.20f)),
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "DELETE",
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }

                    CustomButton(
                        color = Color(0xFF4F46E5),
                        hapticEffect = BunkHapticEffect.CONFIRM,
                        onClick = {
                            if (selectedSubjectId.isEmpty()) return@CustomButton
                            onSubmit(selectedSubjectId, selectedDay, startTime, endTime, selectedType, room)
                        },
                        modifier = Modifier.weight(2f),
                    ) {
                        Text(
                            text = "SAVE CHANGES",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Slot?") },
            text = {
                Text("Are you sure you want to remove this time slot from your schedule?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        view.performBunkHaptic(BunkHapticEffect.REJECT)
                        showDeleteConfirm = false
                        onDismiss()
                        onDelete()
                    },
                ) {
                    Text("DELETE", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("CANCEL")
                }
            },
        )
    }
}

@Composable
private fun SheetFieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = BunkPalette.OutlineLight,
    )
}

@Composable
private fun DropdownSelectorBox(
    label: String,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isDark) BunkPalette.BgSurfaceContainerDark else BunkPalette.BgSurfaceContainerLight,
            )
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            color = BunkTheme.colors.textMain,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = BunkPalette.OutlineLight,
        )
    }
}

@Composable
private fun SlotTypeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CustomButton(
        color = if (selected) BunkPalette.PrimaryLight.copy(alpha = 0.10f) else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) BunkPalette.PrimaryLight else BunkPalette.OutlineVariantLight,
        ),
        padding = PaddingValues(vertical = 8.dp),
        hapticEffect = BunkHapticEffect.TICK,
        onClick = onClick,
        modifier = modifier,
    ) {
        Text(
            text = label,
            color = if (selected) BunkPalette.PrimaryLight else BunkPalette.OutlineLight,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
        )
    }
}
