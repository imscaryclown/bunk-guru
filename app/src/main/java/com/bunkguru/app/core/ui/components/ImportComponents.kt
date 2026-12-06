package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import kotlin.math.roundToInt

enum class ImportConflictMode {
    MERGE,
    REPLACE,
}

@Composable
fun ImportOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isPrimary: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val bgColor = if (isDark) Color(0xFF242729) else Color.White
    val borderColor = when {
        isPrimary -> Color(0xFF4F46E5).copy(alpha = 0.50f)
        isDark -> Color.White.copy(alpha = 0.05f)
        else -> Color.Gray.copy(alpha = 0.20f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(if (isPrimary) 1.5.dp else 1.dp, borderColor, shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isPrimary) {
                        Color(0xFF4F46E5).copy(alpha = 0.10f)
                    } else if (isDark) {
                        Color.White.copy(alpha = 0.05f)
                    } else {
                        Color.Gray.copy(alpha = 0.10f)
                    },
                )
                .padding(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isPrimary) {
                    Color(0xFF4F46E5)
                } else if (isDark) {
                    Color.White.copy(alpha = 0.70f)
                } else {
                    Color.Black.copy(alpha = 0.87f)
                },
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 12.sp,
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = BunkPalette.OutlineLight,
        )
    }
}

@Composable
fun ImportProcessingOverlay(
    message: String,
    isDark: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.54f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color(0xFF1D2022) else Color.White)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(color = Color(0xFF4F46E5))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasteTextImportSheet(
    title: String,
    placeholderText: String,
    buttonLabel: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pastedText by remember { mutableStateOf("") }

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
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        ) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = pastedText,
                onValueChange = { pastedText = it },
                minLines = 8,
                maxLines = 10,
                placeholder = {
                    Text(
                        text = placeholderText,
                        fontFamily = InterFontFamily,
                        color = colors.outline,
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (isDark) {
                        Color(0xFF242729)
                    } else {
                        Color.Gray.copy(alpha = 0.10f)
                    },
                    unfocusedContainerColor = if (isDark) {
                        Color(0xFF242729)
                    } else {
                        Color.Gray.copy(alpha = 0.10f)
                    },
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val trimmed = pastedText.trim()
                    if (trimmed.isEmpty()) return@Button
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onDismiss()
                    onSubmit(trimmed)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4F46E5),
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = buttonLabel,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun AiConfidenceBadge(avgConfidence: Double) {
    val highConfidence = avgConfidence > 0.8
    val badgeColor = if (highConfidence) {
        Color(0xFF22C55E).copy(alpha = 0.10f)
    } else {
        BunkPalette.RedBg.copy(alpha = 0.10f)
    }
    val badgeFg = if (highConfidence) Color(0xFF16A34A) else BunkPalette.RedBg

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(badgeColor)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (highConfidence) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = badgeFg,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "AI Confidence: ${(avgConfidence * 100.0).roundToInt()}%",
                fontFamily = InterFontFamily,
                color = badgeFg,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
fun ImportConflictModeCard(
    title: String,
    headerIcon: ImageVector,
    accentColor: Color,
    mergeSubtitle: String,
    replaceTitle: String,
    replaceSubtitle: String,
    selected: ImportConflictMode,
    onSelect: (ImportConflictMode) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accentColor.copy(alpha = 0.10f))
            .border(1.dp, accentColor.copy(alpha = 0.30f), shape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = headerIcon,
                contentDescription = null,
                tint = accentColor,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                color = accentColor,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        ConflictOptionRow(
            title = "Merge",
            subtitle = mergeSubtitle,
            accentColor = accentColor,
            selected = selected == ImportConflictMode.MERGE,
            hapticEffect = BunkHapticEffect.TICK,
            onClick = { onSelect(ImportConflictMode.MERGE) },
        )
        ConflictOptionRow(
            title = replaceTitle,
            subtitle = replaceSubtitle,
            accentColor = accentColor,
            selected = selected == ImportConflictMode.REPLACE,
            hapticEffect = BunkHapticEffect.REJECT,
            onClick = { onSelect(ImportConflictMode.REPLACE) },
        )
    }
}

@Composable
private fun ConflictOptionRow(
    title: String,
    subtitle: String,
    accentColor: Color,
    selected: Boolean,
    hapticEffect: BunkHapticEffect,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val selectOption = {
        view.performBunkHaptic(hapticEffect)
        onClick()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = selectOption)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = selectOption,
            colors = RadioButtonDefaults.colors(selectedColor = accentColor),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = BunkTheme.colors.textMain,
            )
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = BunkTheme.colors.textMuted,
            )
        }
    }
}

@Composable
fun ImportReviewBottomBar(
    importEnabled: Boolean,
    isDark: Boolean,
    onCancel: () -> Unit,
    onImportAll: () -> Unit,
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp)
            .background(if (isDark) Color(0xFF1D2022) else Color.White)
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedButton(
            onClick = {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onCancel()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        ) {
            Text(
                text = "Cancel",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
            )
        }
        Button(
            onClick = {
                view.performBunkHaptic(BunkHapticEffect.CONFIRM)
                onImportAll()
            },
            enabled = importEnabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5),
                contentColor = Color.White,
            ),
            modifier = Modifier
                .weight(2f)
                .height(52.dp),
        ) {
            Text(
                text = "Import All ✓",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
