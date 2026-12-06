package com.bunkguru.app.feature.subjects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CircularCounterButton
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.components.SheetDragHandle
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.data.model.Subject
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddSubjectSheet(
    onDismiss: () -> Unit,
    onAdd: (
        name: String,
        professor: String,
        totalClasses: Int,
        attendedClasses: Int,
        hasPractical: Boolean,
        isPracticalOnly: Boolean,
        practicalTotal: Int,
        practicalAttended: Int,
    ) -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var professor by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("0") }
    var attendedText by remember { mutableStateOf("0") }
    var practicalTotalText by remember { mutableStateOf("0") }
    var practicalAttendedText by remember { mutableStateOf("0") }
    var hasPractical by remember { mutableStateOf(false) }
    var isPracticalOnly by remember { mutableStateOf(false) }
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
                text = "Add Subject",
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                hintText = "Subject name",
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = professor,
                onValueChange = { professor = it },
                hintText = "Professor name",
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isPracticalOnly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CustomTextField(
                        value = totalText,
                        onValueChange = { totalText = it.filter(Char::isDigit) },
                        hintText = "0",
                        labelText = "TOTAL CLASSES",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    CustomTextField(
                        value = attendedText,
                        onValueChange = { attendedText = it.filter(Char::isDigit) },
                        hintText = "0",
                        labelText = "ATTENDED",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            PracticalCheckboxBox(
                checked = hasPractical,
                onCheckedChange = { hasPractical = it },
                label = "Subject has Practical / Lab?",
                isTeal = false,
                isDark = isDark,
            )
            Spacer(modifier = Modifier.height(12.dp))
            PracticalCheckboxBox(
                checked = isPracticalOnly,
                onCheckedChange = { checked ->
                    isPracticalOnly = checked
                    if (checked) hasPractical = true
                },
                label = "Only Practical / Lab Subject?",
                isTeal = true,
                isDark = isDark,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (hasPractical) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CustomTextField(
                        value = practicalTotalText,
                        onValueChange = { practicalTotalText = it.filter(Char::isDigit) },
                        hintText = "0",
                        labelText = "LAB TOTAL",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    CustomTextField(
                        value = practicalAttendedText,
                        onValueChange = { practicalAttendedText = it.filter(Char::isDigit) },
                        hintText = "0",
                        labelText = "LAB ATTENDED",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            CustomButton(
                color = Color(0xFF4F46E5),
                hapticEffect = BunkHapticEffect.CONFIRM,
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) return@CustomButton
                    onAdd(
                        trimmedName,
                        professor.trim(),
                        if (isPracticalOnly) 0 else totalText.toIntOrNull() ?: 0,
                        if (isPracticalOnly) 0 else attendedText.toIntOrNull() ?: 0,
                        hasPractical,
                        isPracticalOnly,
                        practicalTotalText.toIntOrNull() ?: 0,
                        practicalAttendedText.toIntOrNull() ?: 0,
                    )
                    onDismiss()
                },
            ) {
                Text(
                    text = "ADD SUBJECT",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditSubjectSheet(
    subject: Subject,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        professor: String,
        totalClasses: Int,
        attendedClasses: Int,
        hasPractical: Boolean,
        isPracticalOnly: Boolean,
        practicalTotal: Int,
        practicalAttended: Int,
    ) -> Unit,
    onDelete: () -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val view = LocalView.current
    var name by remember(subject.id) { mutableStateOf(subject.name) }
    var professor by remember(subject.id) { mutableStateOf(subject.professor) }
    var total by remember(subject.id) { mutableIntStateOf(subject.totalClasses) }
    var attended by remember(subject.id) { mutableIntStateOf(subject.attendedClasses) }
    var practicalTotal by remember(subject.id) { mutableIntStateOf(subject.practicalTotal) }
    var practicalAttended by remember(subject.id) { mutableIntStateOf(subject.practicalAttended) }
    var hasPractical by remember(subject.id) { mutableStateOf(subject.hasPractical) }
    var isPracticalOnly by remember(subject.id) { mutableStateOf(subject.isPracticalOnly) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val tA = if (isPracticalOnly) {
        practicalAttended
    } else {
        attended + if (hasPractical) practicalAttended else 0
    }
    val tT = if (isPracticalOnly) {
        practicalTotal
    } else {
        total + if (hasPractical) practicalTotal else 0
    }
    val simPct = AttendanceMath.currentPercent(tA, tT)
    val simMsg = AttendanceMath.getStatusMessage(tA, tT)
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
                text = "Edit Subject — ${subject.name}",
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                hintText = "Subject name",
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = professor,
                onValueChange = { professor = it },
                hintText = "Professor name",
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (!isPracticalOnly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    LabeledCounterControl(
                        label = "TOTAL CLASSES",
                        value = total,
                        onDecrement = { total = max(0, total - 1) },
                        onIncrement = { total += 1 },
                        modifier = Modifier.weight(1f),
                    )
                    LabeledCounterControl(
                        label = "ATTENDED",
                        value = attended,
                        onDecrement = { attended = max(0, attended - 1) },
                        onIncrement = { attended += 1 },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            PracticalCheckboxBox(
                checked = hasPractical,
                onCheckedChange = { hasPractical = it },
                label = "Subject has Practical / Lab?",
                isTeal = false,
                isDark = isDark,
                compact = true,
            )
            Spacer(modifier = Modifier.height(12.dp))
            PracticalCheckboxBox(
                checked = isPracticalOnly,
                onCheckedChange = { checked ->
                    isPracticalOnly = checked
                    if (checked) hasPractical = true
                },
                label = "Only Practical / Lab Subject?",
                isTeal = true,
                isDark = isDark,
                compact = true,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (hasPractical) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    LabeledCounterControl(
                        label = "LAB TOTAL",
                        value = practicalTotal,
                        onDecrement = { practicalTotal = max(0, practicalTotal - 1) },
                        onIncrement = { practicalTotal += 1 },
                        modifier = Modifier.weight(1f),
                    )
                    LabeledCounterControl(
                        label = "LAB ATTENDED",
                        value = practicalAttended,
                        onDecrement = { practicalAttended = max(0, practicalAttended - 1) },
                        onIncrement = { practicalAttended += 1 },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Live simulated preview block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDark) Color(0xFF282C2F) else BunkPalette.BgSurfaceContainerLight,
                    )
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                val prefix = if (isPracticalOnly) "Practical" else "Combined"
                Text(
                    text = "$prefix: ${String.format(Locale.US, "%.1f", simPct)}% — $simMsg",
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    color = BunkTheme.colors.textMain,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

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
                        val trimmed = name.trim()
                        if (trimmed.isEmpty()) return@CustomButton
                        onSave(
                            trimmed,
                            professor.trim(),
                            if (isPracticalOnly) 0 else total,
                            if (isPracticalOnly) 0 else attended,
                            hasPractical,
                            isPracticalOnly,
                            practicalTotal,
                            practicalAttended,
                        )
                        onDismiss()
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

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Subject?") },
            text = {
                Text(
                    "Are you sure you want to remove this subject? This will delete all its schedule entries and check-ins.",
                )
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
private fun PracticalCheckboxBox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    isTeal: Boolean,
    isDark: Boolean,
    compact: Boolean = false,
) {
    val view = LocalView.current
    val toggleChecked: (Boolean) -> Unit = { newChecked ->
        view.performBunkHaptic(
            if (newChecked) BunkHapticEffect.TOGGLE_ON else BunkHapticEffect.TOGGLE_OFF,
        )
        onCheckedChange(newChecked)
    }
    val shape = RoundedCornerShape(12.dp)
    val bgColor = when {
        isTeal && isDark -> Color(0xFF006A7C).copy(alpha = 0.10f)
        isTeal -> Color(0x13006A7C)
        isDark -> Color.White.copy(alpha = 0.02f)
        else -> BunkPalette.BgSurfaceLowLight
    }
    val borderColor = if (isTeal) {
        Color(0xFF006A7C).copy(alpha = 0.15f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }
    val checkColor = if (isTeal) Color(0xFF006A7C) else BunkPalette.PrimaryLight

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable { toggleChecked(!checked) }
            .padding(horizontal = 12.dp, vertical = if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = toggleChecked,
            colors = CheckboxDefaults.colors(checkedColor = checkColor),
        )
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = BunkTheme.colors.textMain,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LabeledCounterControl(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = BunkPalette.OutlineLight,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularCounterButton("-", onClick = onDecrement, isAdd = false)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$value",
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = BunkTheme.colors.textMain,
                )
            }
            CircularCounterButton("+", onClick = onIncrement, isAdd = true)
        }
    }
}
