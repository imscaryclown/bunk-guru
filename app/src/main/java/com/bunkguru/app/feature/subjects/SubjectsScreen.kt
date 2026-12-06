package com.bunkguru.app.feature.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BatchImportSuccessDialog
import com.bunkguru.app.core.ui.components.BatchShareSheet
import com.bunkguru.app.core.ui.components.BatchSyncSheet
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.HeaderIconButton
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.data.model.Subject
import java.util.Locale

@Composable
fun SubjectsScreen(
    onOpenSubjectImport: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubjectsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<Subject?>(null) }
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

    val colors = BunkTheme.colors
    val view = LocalView.current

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
                title = "Your Subjects",
                subtitle = "Track your attendance and manage your bunks wisely.",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderIconButton(
                            icon = Icons.Outlined.FileDownload,
                            onClick = onOpenSubjectImport,
                            contentDescription = "Import Subjects",
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        HeaderIconButton(
                            icon = Icons.Outlined.PeopleOutline,
                            onClick = {
                                viewModel.clearGeneratedCode()
                                showShareSheet = true
                            },
                            contentDescription = "Share Subjects",
                        )
                    }
                },
            )

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "subjectsLoadTransition",
                skeletonContent = {
                    SubjectsSkeletonBody(modifier = Modifier.fillMaxSize())
                },
            ) {
                if (uiState.subjects.isEmpty()) {
                    SubjectsEmptyState(
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            top = 8.dp,
                            end = 20.dp,
                            bottom = 120.dp,
                        ),
                    ) {
                        items(uiState.subjects, key = { it.id }) { subject ->
                            SubjectCard(
                                subject = subject,
                                onClick = { editingSubject = subject },
                            )
                        }
                        item(key = "subjects_nav_clearance") {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
            }
        }

        // Circular FAB positioned just above the floating pill navbar right side
        FloatingActionButton(
            onClick = {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                showAddSheet = true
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
                contentDescription = "Add Subject",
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
        AddSubjectSheet(
            onDismiss = { showAddSheet = false },
            onAdd = viewModel::addSubject,
        )
    }

    editingSubject?.let { subject ->
        EditSubjectSheet(
            subject = subject,
            onDismiss = { editingSubject = null },
            onSave = { name, prof, total, attended, hasPrac, isPracOnly, pracTotal, pracAtt ->
                viewModel.updateSubject(
                    subject = subject,
                    name = name,
                    professor = prof,
                    totalClasses = total,
                    attendedClasses = attended,
                    hasPractical = hasPrac,
                    isPracticalOnly = isPracOnly,
                    practicalTotal = pracTotal,
                    practicalAttended = pracAtt,
                )
            },
            onDelete = { viewModel.deleteSubject(subject.id) },
        )
    }

    if (showShareSheet) {
        BatchShareSheet(
            generatedCode = uiState.generatedShareCode,
            isGenerating = uiState.isGeneratingCode,
            isLoadingShareCode = uiState.isLoadingShareCode,
            onLoadCode = viewModel::loadBatchCode,
            onGenerateCode = viewModel::generateShareCode,
            onDismiss = { showShareSheet = false },
        )
    }

    LaunchedEffect(uiState.pendingBatchSync) {
        if (uiState.pendingBatchSync != null) {
            showShareSheet = false
        }
    }

    uiState.pendingBatchSync?.let { batch ->
        BatchSyncSheet(
            subjects = batch.subjects,
            isSubmitting = uiState.isCommittingBatch,
            onDismiss = viewModel::dismissBatchSync,
            onConfirm = { updatedSubjects ->
                viewModel.commitBatchSync(updatedSubjects, batch.schedule)
            },
        )
    }

    uiState.successDialogStats?.let { (subCount, slotCount) ->
        BatchImportSuccessDialog(
            subjectCount = subCount,
            slotCount = slotCount,
            onDone = viewModel::dismissSuccessDialog,
        )
    }
}

@Composable
private fun SubjectsSkeletonBody(modifier: Modifier = Modifier) {
    val colors = BunkTheme.colors
    val cardShape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier.padding(start = 20.dp, top = 8.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
                    verticalAlignment = Alignment.Top,
                ) {
                    Column {
                        SkeletonLoader(width = 160.dp, height = 18.dp, cornerRadius = 6.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        SkeletonLoader(width = 96.dp, height = 12.dp, cornerRadius = 4.dp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        SkeletonLoader(width = 64.dp, height = 28.dp, cornerRadius = 10.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        SkeletonLoader(width = 58.dp, height = 10.dp, cornerRadius = 4.dp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                SkeletonLoader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    cornerRadius = 4.dp,
                )
                Spacer(modifier = Modifier.height(16.dp))
                SkeletonLoader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    cornerRadius = 12.dp,
                )
            }
        }
    }
}

@Composable
private fun SubjectsEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BunkPalette.PrimaryContainer.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = BunkPalette.PrimaryContainer,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No Subjects Yet",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = BunkTheme.colors.textMain,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tap the + button to add your first subject.",
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    onClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current

    val theoryPct = AttendanceMath.currentPercent(subject.attendedClasses, subject.totalClasses)
    val practicalPct = if (subject.hasPractical) {
        AttendanceMath.currentPercent(subject.practicalAttended, subject.practicalTotal)
    } else {
        0.0
    }

    val totalA = if (subject.isPracticalOnly) {
        subject.practicalAttended
    } else {
        subject.attendedClasses + if (subject.hasPractical) subject.practicalAttended else 0
    }
    val totalT = if (subject.isPracticalOnly) {
        subject.practicalTotal
    } else {
        subject.totalClasses + if (subject.hasPractical) subject.practicalTotal else 0
    }
    val combinedPct = AttendanceMath.currentPercent(totalA, totalT)
    val status = AttendanceMath.getStatus(totalA, totalT)
    val msg = AttendanceMath.getStatusMessage(totalA, totalT)
    val statusColor = if (status == AttendanceStatus.DANGER) {
        Color(0xFFDC2626)
    } else {
        Color(0xFF22C55E)
    }
    val statusIcon = if (status == AttendanceStatus.DANGER) {
        Icons.Filled.Error
    } else {
        Icons.Filled.CheckCircle
    }

    val cardShape = RoundedCornerShape(20.dp)
    val cardBg = if (isDark) Color(0xFF242729) else Color.White
    val cardBorder = when {
        status == AttendanceStatus.DANGER -> BunkPalette.RedBg.copy(alpha = 0.15f)
        isDark -> Color.White.copy(alpha = 0.05f)
        else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .shadow(
                elevation = 4.dp,
                shape = cardShape,
                ambientColor = statusColor.copy(alpha = 0.04f),
                spotColor = statusColor.copy(alpha = 0.04f),
            )
            .clip(cardShape)
            .background(cardBg)
            .border(1.dp, cardBorder, cardShape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(16.dp),
    ) {
        // Header Row (Subject name & percentage badge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = colors.textMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subject.professor.ifEmpty { "No Professor" },
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.10f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", combinedPct)}%",
                        fontFamily = InterFontFamily,
                        color = statusColor,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        subject.isPracticalOnly -> "PRACTICAL ONLY"
                        subject.hasPractical -> "COMBINED"
                        else -> "THEORY ONLY"
                    },
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.3.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress bars (flat rounded-4 tracks without Material3 stop dot)
        if (!subject.isPracticalOnly) {
            SubjectProgressBar(
                label = "THEORY",
                summary = "${String.format(Locale.US, "%.1f", theoryPct)}% (${subject.attendedClasses}/${subject.totalClasses})",
                fraction = (theoryPct / 100.0).toFloat(),
                fillColor = BunkPalette.PrimaryLight,
                isDark = isDark,
            )
        }

        if (subject.hasPractical) {
            if (!subject.isPracticalOnly) {
                Spacer(modifier = Modifier.height(12.dp))
            }
            SubjectProgressBar(
                label = "PRACTICAL / LAB",
                summary = "${String.format(Locale.US, "%.1f", practicalPct)}% (${subject.practicalAttended}/${subject.practicalTotal})",
                fraction = (practicalPct / 100.0).toFloat(),
                fillColor = Color(0xFF006A7C),
                isDark = isDark,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom status verdict strip
        val stripShape = RoundedCornerShape(12.dp)
        val stripBg = when {
            status == AttendanceStatus.DANGER -> BunkPalette.RedBg.copy(alpha = 0.06f)
            isDark -> Color.White.copy(alpha = 0.03f)
            else -> BunkPalette.BgSurfaceLowLight
        }
        val stripBorder = when {
            status == AttendanceStatus.DANGER -> BunkPalette.RedBg.copy(alpha = 0.10f)
            isDark -> Color.White.copy(alpha = 0.05f)
            else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.15f)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(stripShape)
                .background(stripBg)
                .border(1.dp, stripBorder, stripShape)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = msg,
                fontFamily = InterFontFamily,
                color = when {
                    status == AttendanceStatus.DANGER -> BunkPalette.RedBg
                    isDark -> Color.White.copy(alpha = 0.70f)
                    else -> Color.Black.copy(alpha = 0.87f)
                },
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SubjectProgressBar(
    label: String,
    summary: String,
    fraction: Float,
    fillColor: Color,
    isDark: Boolean,
) {
    val trackColor = if (isDark) Color(0xFF282C2F) else BunkPalette.BgSurfaceContainerLight
    val barShape = RoundedCornerShape(4.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 9.sp,
                fontWeight = FontWeight.Normal,
            )
            Text(
                text = summary,
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 9.sp,
                fontWeight = FontWeight.Normal,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(barShape)
                .background(trackColor),
        ) {
            val clamped = fraction.coerceIn(0f, 1f)
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(barShape)
                        .background(fillColor),
                )
            }
        }
    }
}
