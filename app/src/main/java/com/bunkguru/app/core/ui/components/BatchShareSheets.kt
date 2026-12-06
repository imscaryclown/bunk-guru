package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.data.model.Subject
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/**
 * Shared modal bottom sheet drag indicator used across bottom sheets.
 */
@Composable
fun SheetDragHandle(isDark: Boolean) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    if (isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.12f),
                ),
        )
    }
}

/**
 * Shared +/- stepper button used in EditSubjectSheet and BatchSyncSheet.
 */
@Composable
fun CircularCounterButton(
    symbol: String,
    onClick: () -> Unit,
    isAdd: Boolean,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val bg = if (isAdd) {
        if (isDark) BunkPalette.PrimaryDark.copy(alpha = 0.10f) else BunkPalette.PrimaryFixed
    } else {
        if (isDark) Color.White.copy(alpha = 0.04f) else BunkPalette.BgSurfaceContainerLight
    }
    val fg = if (isAdd) {
        BunkPalette.PrimaryLight
    } else {
        if (isDark) Color.White.copy(alpha = 0.70f) else Color.Black.copy(alpha = 0.87f)
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TICK)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            fontFamily = InterFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
        )
    }
}

/**
 * Shared Batch Schedule Share / Load bottom sheet used by Subjects and Schedule screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchShareSheet(
    generatedCode: String,
    isGenerating: Boolean,
    isLoadingShareCode: Boolean,
    onLoadCode: (String) -> Unit,
    onGenerateCode: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var codeInput by remember { mutableStateOf("") }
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
                text = "Batch Schedule",
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Share your schedule with classmates or load one.",
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 12.sp,
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Load Schedule Box
            val loadShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(loadShape)
                    .background(
                        if (isDark) {
                            Color(0xFF242729)
                        } else {
                            BunkPalette.BgSurfaceContainerLight.copy(alpha = 0.50f)
                        },
                    )
                    .border(1.dp, BunkPalette.PrimaryLight.copy(alpha = 0.15f), loadShape)
                    .padding(14.dp),
            ) {
                Text(
                    text = "Load Class Schedule",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.PrimaryLight,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val fieldShape = RoundedCornerShape(12.dp)
                    BasicTextField(
                        value = codeInput,
                        onValueChange = { input ->
                            if (input.length <= 6) {
                                codeInput = input.uppercase(Locale.US)
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                        ),
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 2.sp,
                            fontSize = 15.sp,
                            color = BunkTheme.colors.textMain,
                        ),
                        cursorBrush = SolidColor(BunkPalette.PrimaryLight),
                        modifier = Modifier
                            .weight(1f)
                            .clip(fieldShape)
                            .background(if (isDark) Color(0xFF1D2022) else Color.White)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        decorationBox = { inner ->
                            if (codeInput.isEmpty()) {
                                Text(
                                    text = "Enter 6-digit code",
                                    fontFamily = InterFontFamily,
                                    color = BunkPalette.OutlineLight,
                                    fontSize = 14.sp,
                                )
                            }
                            inner()
                        },
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onLoadCode(codeInput)
                        },
                        enabled = !isLoadingShareCode,
                        modifier = Modifier
                            .width(80.dp)
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BunkPalette.PrimaryLight,
                            contentColor = Color.White,
                        ),
                    ) {
                        if (isLoadingShareCode) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Text(
                                text = "LOAD",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Generate Share Code Box
            val shareShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shareShape)
                    .background(if (isDark) Color(0xFF242729) else BunkPalette.BgSurfaceLowLight)
                    .border(
                        1.dp,
                        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f),
                        shareShape,
                    )
                    .padding(14.dp),
            ) {
                Text(
                    text = "Share My Schedule",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Generate a code to share your current subjects & schedule with others.",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 11.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (generatedCode.isEmpty()) {
                    CustomButton(
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, BunkPalette.PrimaryLight),
                        padding = PaddingValues(vertical = 10.dp),
                        onClick = if (isGenerating) null else onGenerateCode,
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = BunkPalette.PrimaryLight,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Text(
                                text = "GENERATE SHARE CODE",
                                color = BunkPalette.PrimaryLight,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isDark) Color(0xFF1D2022) else BunkPalette.BgSurfaceContainerLight,
                            )
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "YOUR CODE",
                            fontFamily = InterFontFamily,
                            color = BunkPalette.OutlineLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = generatedCode,
                            fontFamily = InterFontFamily,
                            color = BunkPalette.PrimaryLight,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 4.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shared Batch Attendance Sync sheet used when joining a batch with full attendance tracking
 * (Subjects screen, and Profile screen with optional AI screenshot auto-fill).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchSyncSheet(
    subjects: List<Subject>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (List<Subject>) -> Unit,
    isScanning: Boolean = false,
    scanMessage: Pair<String, Boolean>? = null,
    scannedOverrides: Map<String, Pair<Int, Int>>? = null,
    onAutoFillScan: (() -> Unit)? = null,
) {
    val isDark = BunkTheme.colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val theoryCounts = remember(subjects) {
        mutableStateMapOf<String, Int>().apply {
            subjects.forEach { put(it.id, it.totalClasses) }
        }
    }
    val practicalCounts = remember(subjects) {
        mutableStateMapOf<String, Int>().apply {
            subjects.forEach { put(it.id, it.practicalTotal) }
        }
    }

    LaunchedEffect(scannedOverrides) {
        scannedOverrides?.forEach { (id, counts) ->
            theoryCounts[id] = counts.first
            practicalCounts[id] = counts.second
        }
    }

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
                .navigationBarsPadding()
                .padding(24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Sync Attendance",
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "How many of these classes have you attended so far?",
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 12.sp,
            )

            if (onAutoFillScan != null) {
                Spacer(modifier = Modifier.height(12.dp))
                val scanShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(scanShape)
                        .background(
                            if (isDark) {
                                BunkPalette.PrimaryDark.copy(alpha = 0.10f)
                            } else {
                                BunkPalette.PrimaryFixed.copy(alpha = 0.30f)
                            },
                        )
                        .border(1.dp, BunkPalette.PrimaryLight.copy(alpha = 0.50f), scanShape)
                        .clickable(enabled = !isScanning) {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onAutoFillScan()
                        }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = BunkPalette.PrimaryLight,
                            modifier = Modifier.size(16.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.DocumentScanner,
                            contentDescription = null,
                            tint = BunkPalette.PrimaryLight,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isScanning) "Extracting data" else "Auto-fill via Scan",
                        fontFamily = InterFontFamily,
                        color = BunkPalette.PrimaryLight,
                        fontWeight = FontWeight.Medium,
                    )
                }

                scanMessage?.let { (message, isSuccess) ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        fontFamily = InterFontFamily,
                        color = if (isSuccess) Color(0xFF16A34A) else Color(0xFFFF5252),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(subjects, key = { it.id }) { sub ->
                    val cardShape = RoundedCornerShape(20.dp)
                    val cardBorder = if (isDark) {
                        Color.White.copy(alpha = 0.04f)
                    } else {
                        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(if (isDark) Color(0xFF242729) else BunkPalette.BgSurfaceLight)
                            .border(1.dp, cardBorder, cardShape)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = sub.name,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = BunkTheme.colors.textMain,
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (!sub.isPracticalOnly) {
                            SyncCounterRow(
                                title = "Theory Classes",
                                titleColor = BunkTheme.colors.textMain,
                                held = sub.totalClasses,
                                count = theoryCounts[sub.id] ?: 0,
                                onDecrement = {
                                    theoryCounts[sub.id] = max(0, (theoryCounts[sub.id] ?: 0) - 1)
                                },
                                onIncrement = {
                                    theoryCounts[sub.id] =
                                        min(sub.totalClasses, (theoryCounts[sub.id] ?: 0) + 1)
                                },
                            )
                        }

                        if (sub.hasPractical) {
                            if (!sub.isPracticalOnly) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    thickness = 1.dp,
                                    color = if (isDark) {
                                        Color.White.copy(alpha = 0.10f)
                                    } else {
                                        Color.Black.copy(alpha = 0.12f)
                                    },
                                )
                            }
                            SyncCounterRow(
                                title = "Practical / Lab",
                                titleColor = Color(0xFF006A7C),
                                held = sub.practicalTotal,
                                count = practicalCounts[sub.id] ?: 0,
                                onDecrement = {
                                    practicalCounts[sub.id] =
                                        max(0, (practicalCounts[sub.id] ?: 0) - 1)
                                },
                                onIncrement = {
                                    practicalCounts[sub.id] = min(
                                        sub.practicalTotal,
                                        (practicalCounts[sub.id] ?: 0) + 1,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            CustomButton(
                color = Color(0xFF4F46E5),
                hapticEffect = BunkHapticEffect.CONFIRM,
                onClick = if (isSubmitting) {
                    null
                } else {
                    {
                        val updated = subjects.map { sub ->
                            sub.copy(
                                attendedClasses = theoryCounts[sub.id] ?: 0,
                                practicalAttended = practicalCounts[sub.id] ?: 0,
                            )
                        }
                        onConfirm(updated)
                    }
                },
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        strokeWidth = 2.2.dp,
                        color = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "LOADING DATA...",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                    )
                } else {
                    Text(
                        text = "LOAD DATA AND FINISH",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncCounterRow(
    title: String,
    titleColor: Color,
    held: Int,
    count: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = titleColor,
            )
            Text(
                text = "$held Held",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = BunkPalette.OutlineLight,
                fontWeight = FontWeight.Normal,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularCounterButton("-", onClick = onDecrement, isAdd = false)
            Box(
                modifier = Modifier.width(38.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$count",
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
