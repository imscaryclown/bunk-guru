package com.bunkguru.app.feature.schedule

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.ImportOptionCard
import com.bunkguru.app.core.ui.components.ImportProcessingOverlay
import com.bunkguru.app.core.ui.components.PasteTextImportSheet
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily

@Composable
fun TimetableImportScreen(
    onBack: () -> Unit,
    onNavigateToReview: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TimetableImportViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPasteSheet by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.importFromImages(uris)
        }
    }

    val csvPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importFromCsv(uri)
        }
    }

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
        viewModel.navEvents.collect { navEvent ->
            if (navEvent is TimetableImportNavEvent.OpenReview) {
                onNavigateToReview(navEvent.slotsJson)
            }
        }
    }

    val colors = BunkTheme.colors
    val isDark = colors.isDark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "Import Timetable",
                showBackButton = true,
                onBackClick = onBack,
                showLogo = false,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(20.dp),
            ) {
                Text(
                    text = "Skip manual entry — import your schedule instantly",
                    fontFamily = InterFontFamily,
                    color = BunkPalette.OutlineLight,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(32.dp))

                ImportOptionCard(
                    title = "Scan from Photo",
                    subtitle = "Take a photo of your printed timetable",
                    icon = Icons.Filled.CameraAlt,
                    isPrimary = true,
                    isDark = isDark,
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
                Spacer(modifier = Modifier.height(16.dp))
                ImportOptionCard(
                    title = "Paste as Text",
                    subtitle = "Copy-paste your timetable text",
                    icon = Icons.Filled.ContentPaste,
                    isPrimary = false,
                    isDark = isDark,
                    onClick = { showPasteSheet = true },
                )
                Spacer(modifier = Modifier.height(16.dp))
                ImportOptionCard(
                    title = "From CSV File",
                    subtitle = "Import from spreadsheet",
                    icon = Icons.Filled.TableChart,
                    isPrimary = false,
                    isDark = isDark,
                    onClick = {
                        csvPicker.launch(
                            arrayOf(
                                "text/csv",
                                "text/comma-separated-values",
                                "application/csv",
                                "text/plain",
                            ),
                        )
                    },
                )
            }
        }

        if (uiState.isProcessing) {
            ImportProcessingOverlay(
                message = uiState.processingMessage,
                isDark = isDark,
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }

    if (showPasteSheet) {
        PasteTextImportSheet(
            title = "Paste Timetable Text",
            placeholderText = "Monday\n9:00 - 10:00 Data Structures\n...",
            buttonLabel = "Parse Text",
            onDismiss = { showPasteSheet = false },
            onSubmit = viewModel::importFromText,
        )
    }
}
