package com.bunkguru.app.feature.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import com.bunkguru.app.core.ui.components.AiConfidenceBadge
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.ImportConflictModeCard
import com.bunkguru.app.core.ui.components.ImportReviewBottomBar
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import java.util.Locale

@Composable
fun SubjectReviewScreen(
    onBack: () -> Unit,
    onImportComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubjectReviewViewModel = hiltViewModel(),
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
    val subjects = uiState.parsedSubjects
    val avgConfidence = if (subjects.isEmpty()) {
        0.0
    } else {
        subjects.sumOf { it.confidence } / subjects.size.toDouble()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "Review Imported Subjects",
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

                        if (uiState.existingSubjects.isNotEmpty()) {
                            ImportConflictModeCard(
                                title = "Existing Subjects Detected",
                                headerIcon = Icons.Filled.WarningAmber,
                                accentColor = BunkPalette.RedBg,
                                mergeSubtitle = "Add new subjects, skip duplicates",
                                replaceTitle = "Start Fresh (DANGER)",
                                replaceSubtitle = "Deletes all existing subjects AND schedule slots before importing.",
                                selected = uiState.conflictMode,
                                onSelect = viewModel::setConflictMode,
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        if (subjects.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No subjects found in input",
                                    fontFamily = InterFontFamily,
                                    color = colors.textMuted,
                                )
                            }
                        } else {
                            subjects.forEach { subject ->
                                ReviewedSubjectCard(subject = subject, isDark = isDark)
                            }
                        }
                    }

                    ImportReviewBottomBar(
                        importEnabled = subjects.isNotEmpty(),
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
private fun ReviewedSubjectCard(
    subject: ParsedSubject,
    isDark: Boolean,
) {
    val hasWarning = subject.confidence < 0.7 ||
        subject.subjectName.lowercase() == "unknown" ||
        subject.subjectName.isEmpty()
    val theoryPct = if (subject.totalClasses > 0) {
        (subject.attendedClasses.toDouble() / subject.totalClasses.toDouble()) * 100.0
    } else {
        0.0
    }

    val shape = RoundedCornerShape(12.dp)
    val borderColor = if (hasWarning) {
        BunkPalette.OutlineVariantLight
    } else {
        Color(0xFF4F46E5).copy(alpha = 0.50f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.5.dp, borderColor, shape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = subject.subjectName,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = BunkTheme.colors.textMain,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = if (hasWarning) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (hasWarning) BunkPalette.RedBg else Color(0xFF16A34A),
            )
        }

        if (subject.professor.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Prof: ${subject.professor}",
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 12.sp,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Theory: ${subject.attendedClasses}/${subject.totalClasses} (${String.format(Locale.US, "%.1f", theoryPct)}%)",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            if (subject.hasPractical) {
                Text(
                    text = "Lab: ${subject.practicalAttended}/${subject.practicalTotal}",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = Color(0xFF006A7C),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
