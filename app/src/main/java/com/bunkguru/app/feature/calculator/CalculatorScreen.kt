package com.bunkguru.app.feature.calculator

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.model.AttendanceStatus
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalculatorViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = BunkTheme.colors
    val isDark = colors.isDark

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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "Bunk Calculator",
                showBackButton = true,
                onBackClick = onBack,
                showLogo = false,
            )

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "calculatorLoadTransition",
                skeletonContent = {
                    CalculatorSkeletonBody()
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .navigationBarsPadding(),
                ) {
                    if (uiState.subjects.isEmpty()) {
                        CalculatorEmptyState()
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = BunkPalette.PrimaryLight,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Select Subject",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = colors.textMain,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        SubjectChipStrip(
                            chips = uiState.subjects,
                            selectedId = uiState.selectedSubjectId,
                            isDark = isDark,
                            onSelect = viewModel::selectSubject,
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        uiState.activeSubject?.let { active ->
                            ActiveSubjectSummaryCard(
                                chip = active,
                                isDark = isDark,
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            SlidersCard(
                                bunkCount = uiState.bunkCount,
                                attendCount = uiState.attendCount,
                                isDark = isDark,
                                onBunkChange = viewModel::setBunkCount,
                                onAttendChange = viewModel::setAttendCount,
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            PredictedResultCard(
                                uiState = uiState,
                                isDark = isDark,
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            QuickScenariosGrid(
                                isDark = isDark,
                                onSelectScenario = viewModel::applyScenario,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}

@Composable
private fun CalculatorSkeletonBody() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        SkeletonLoader(width = 110.dp, height = 16.dp, cornerRadius = 4.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) {
                SkeletonLoader(width = 104.dp, height = 40.dp, cornerRadius = 14.dp)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            cornerRadius = 20.dp,
        )
        Spacer(modifier = Modifier.height(20.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp),
            cornerRadius = 20.dp,
        )
        Spacer(modifier = Modifier.height(20.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            cornerRadius = 20.dp,
        )
    }
}

@Composable
private fun CalculatorEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x13EDFF00)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = Color(0xFF00505F),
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
            text = "Add subjects first to use the simulator.",
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun SubjectChipStrip(
    chips: List<SubjectChipItem>,
    selectedId: String?,
    isDark: Boolean,
    onSelect: (String) -> Unit,
) {
    val view = LocalView.current
    LazyRow(
        modifier = Modifier.height(42.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 4.dp),
    ) {
        items(chips, key = { it.subject.id }) { chip ->
            val isActive = chip.subject.id == selectedId
            val dotColor = statusColorFor(chip.status)
            val shape = RoundedCornerShape(12.dp)
            val bg = when {
                isActive -> BunkPalette.PrimaryLight.copy(alpha = 0.08f)
                isDark -> Color.White.copy(alpha = 0.04f)
                else -> BunkPalette.BgSurfaceContainerLight.copy(alpha = 0.50f)
            }
            val borderColor = when {
                isActive -> BunkPalette.PrimaryLight
                isDark -> Color.White.copy(alpha = 0.05f)
                else -> BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
            }

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .clip(shape)
                    .background(bg)
                    .border(if (isActive) 1.5.dp else 1.dp, borderColor, shape)
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TICK)
                        onSelect(chip.subject.id)
                    }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = chip.subject.name,
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) BunkPalette.PrimaryLight else BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${String.format(Locale.US, "%.1f", chip.percent)}%",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun ActiveSubjectSummaryCard(
    chip: SubjectChipItem,
    isDark: Boolean,
) {
    val sub = chip.subject
    val statusColor = statusColorFor(chip.status)
    val cardShape = RoundedCornerShape(16.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }
    val dividerColor = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, cardBorder, cardShape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sub.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                    color = BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val prof = sub.professor.ifEmpty { "No Professor" }
                val type = when {
                    sub.isPracticalOnly -> "Practical Only"
                    sub.hasPractical -> "Theory + Lab"
                    else -> "Theory"
                }
                Text(
                    text = "$prof · $type",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(statusColor.copy(alpha = 0.10f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "${String.format(Locale.US, "%.1f", chip.percent)}%",
                    fontFamily = InterFontFamily,
                    color = statusColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(dividerColor))
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BentoMetricCol("TOTAL", "${chip.total}", Modifier.weight(1f))
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(dividerColor))
            BentoMetricCol("PRESENT", "${chip.attended}", Modifier.weight(1f))
            Box(modifier = Modifier.width(1.dp).height(28.dp).background(dividerColor))
            BentoMetricCol("MISSED", "${chip.total - chip.attended}", Modifier.weight(1f))
        }
    }
}

@Composable
private fun BentoMetricCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            color = BunkPalette.OutlineLight,
            fontSize = 9.sp,
            fontWeight = FontWeight.Normal,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = BunkTheme.colors.textMain,
        )
    }
}

@Composable
private fun SlidersCard(
    bunkCount: Int,
    attendCount: Int,
    isDark: Boolean,
    onBunkChange: (Int) -> Unit,
    onAttendChange: (Int) -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }
    val dividerColor = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, cardBorder, cardShape)
            .padding(16.dp),
    ) {
        SliderRowBlock(
            icon = Icons.Filled.FlightTakeoff,
            title = "IF I BUNK NEXT",
            accentColor = BunkPalette.RedBg,
            badgeBg = BunkPalette.RedBg.copy(alpha = 0.10f),
            value = bunkCount,
            isDark = isDark,
            onValueChange = onBunkChange,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(dividerColor))
        Spacer(modifier = Modifier.height(16.dp))

        SliderRowBlock(
            icon = Icons.Filled.CheckCircle,
            title = "AND ATTEND NEXT",
            accentColor = BunkPalette.GreenText,
            badgeBg = BunkPalette.GreenBg.copy(alpha = 0.10f),
            value = attendCount,
            isDark = isDark,
            onValueChange = onAttendChange,
        )
    }
}

@Composable
private fun SliderRowBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    accentColor: Color,
    badgeBg: Color,
    value: Int,
    isDark: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val view = LocalView.current
    val inactiveTrack = if (isDark) {
        Color.White.copy(alpha = 0.10f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg)
                .padding(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            color = BunkPalette.OutlineLight,
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Slider(
            value = value.toFloat(),
            onValueChange = { raw ->
                val stepped = raw.roundToInt()
                if (stepped != value) {
                    view.performBunkHaptic(BunkHapticEffect.SLIDER_STEP)
                    onValueChange(stepped)
                }
            },
            valueRange = 0f..20f,
            steps = 19,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = inactiveTrack,
            ),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = "$value",
                fontFamily = InterFontFamily,
                color = accentColor,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun PredictedResultCard(
    uiState: CalculatorUiState,
    isDark: Boolean,
) {
    val newPct = uiState.newPercent
    val diff = uiState.percentDiff
    val status = uiState.predictedStatus

    val bg: Color
    val border: Color
    val iconBg: Color
    val iconColor: Color
    val icon: androidx.compose.ui.graphics.vector.ImageVector
    when (status) {
        AttendanceStatus.DANGER -> {
            bg = if (isDark) Color(0xFF2E1C1D) else Color(0xFFFFDAD6).copy(alpha = 0.50f)
            border = BunkPalette.RedBg.copy(alpha = 0.20f)
            iconBg = Color(0xFFFFDAD6)
            iconColor = BunkPalette.RedBg
            icon = Icons.Filled.Warning
        }
        AttendanceStatus.WARNING -> {
            bg = if (isDark) Color(0xFF2E2C1D) else Color(0xFFFEF9C3).copy(alpha = 0.50f)
            border = BunkPalette.YellowBg.copy(alpha = 0.20f)
            iconBg = Color(0xFFFEF9C3)
            iconColor = BunkPalette.YellowText
            icon = Icons.Filled.Info
        }
        AttendanceStatus.SAFE -> {
            bg = if (isDark) Color(0xFF1C2E1F) else Color(0xFFDCFCE7).copy(alpha = 0.50f)
            border = BunkPalette.GreenBg.copy(alpha = 0.20f)
            iconBg = Color(0xFFDCFCE7)
            iconColor = BunkPalette.GreenText
            icon = Icons.Filled.CheckCircle
        }
    }

    val diffStr = if (diff >= 0.0) {
        "+${String.format(Locale.US, "%.2f", diff)}%"
    } else {
        "${String.format(Locale.US, "%.2f", diff)}%"
    }
    val diffColor = if (diff >= 0.0) BunkPalette.GreenText else BunkPalette.RedBg

    val (verdictEmoji, verdictText) = when (status) {
        AttendanceStatus.DANGER -> {
            val needed = uiState.requiredToRecover
            val msg = if (needed > 0) {
                "Attend $needed more class${if (needed != 1) "es" else ""} after this to reach 75%"
            } else {
                "Below 75% — debar risk!"
            }
            "🚨" to msg
        }
        AttendanceStatus.WARNING -> {
            "⚠️" to "Cutting it close! One more miss could push you below 75%"
        }
        AttendanceStatus.SAFE -> {
            val bunks = uiState.safeBunksRemaining
            val emoji = if (bunks > 3) "😎" else "✅"
            emoji to "You'll still have $bunks safe bunk${if (bunks != 1) "s" else ""} remaining"
        }
    }

    val cardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bg)
            .border(1.5.dp, border, cardShape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Predicted Result",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = BunkTheme.colors.textMain,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "AFTER SIMULATING SLIDER CHANGES",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text(
                    text = "NEW ATTENDANCE",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format(Locale.US, "%.2f", newPct)}%",
                    fontFamily = InterFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = BunkTheme.colors.textMain,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "CHANGE",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Normal,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = diffStr,
                    fontFamily = InterFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = diffColor,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Flat rounded linear progress bar matching Flutter & bunk_calculator.jpg
        val progress = (newPct / 100.0).toFloat().coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF3F51B5).copy(alpha = 0.05f),
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(iconColor),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isDark) Color.Black.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.60f),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = verdictEmoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = verdictText,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = BunkTheme.colors.textMain,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${uiState.newAttended}/${uiState.newTotal} classes",
                fontFamily = InterFontFamily,
                color = BunkPalette.OutlineLight,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Normal,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (newPct >= 75.0) BunkPalette.GreenBg else BunkPalette.RedBg),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (newPct >= 75.0) "Above 75%" else "Below 75%",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun QuickScenariosGrid(
    isDark: Boolean,
    onSelectScenario: (CalculatorScenario) -> Unit,
) {
    val scenarios = CalculatorUiState.QUICK_SCENARIOS
    val view = LocalView.current
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = BunkPalette.PrimaryLight,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Quick Scenarios",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = BunkTheme.colors.textMain,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        scenarios.chunked(2).forEachIndexed { rowIdx, rowItems ->
            if (rowIdx > 0) Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowItems.forEach { scenario ->
                    val shape = RoundedCornerShape(16.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clip(shape)
                            .background(if (isDark) Color(0xFF242729) else Color.White)
                            .border(1.dp, cardBorder, shape)
                            .clickable {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                onSelectScenario(scenario)
                            }
                            .padding(10.dp),
                    ) {
                        Text(text = scenario.emoji, fontSize = 16.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = scenario.title,
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = BunkTheme.colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = scenario.subtitle,
                            fontFamily = InterFontFamily,
                            color = BunkPalette.OutlineLight,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun statusColorFor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.SAFE -> BunkPalette.GreenBg
    AttendanceStatus.WARNING -> BunkPalette.YellowBg
    AttendanceStatus.DANGER -> BunkPalette.RedBg
}
