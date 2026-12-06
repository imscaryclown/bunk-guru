package com.bunkguru.app.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.ui.components.AnimatedScreenLoadContent
import com.bunkguru.app.core.ui.components.BatchImportSuccessDialog
import com.bunkguru.app.core.ui.components.BatchShareSheet
import com.bunkguru.app.core.ui.components.BatchSyncSheet
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.components.PageHeader
import com.bunkguru.app.core.ui.components.SheetDragHandle
import com.bunkguru.app.core.ui.components.SkeletonLoader
import com.bunkguru.app.core.ui.components.UserAvatar
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.BunkTypography
import com.bunkguru.app.core.ui.theme.InterFontFamily

@Composable
fun ProfileScreen(
    onOpenAbout: () -> Unit,
    onBatchSyncedNavigateDashboard: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val view = LocalView.current

    var showEditSheet by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.uploadAvatar(uri)
        }
    }

    val batchScanPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.scanAttendanceForBatch(uris)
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

    LaunchedEffect(uiState.pendingBatchSync) {
        if (uiState.pendingBatchSync != null) {
            showShareSheet = false
        }
    }

    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val systemDark = isSystemInDarkTheme()
    val effectiveDarkSwitch = uiState.darkModePreference ?: systemDark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 120.dp)
                .navigationBarsPadding(),
        ) {
            PageHeader(
                title = "Profile",
                padding = PaddingValues(bottom = 16.dp),
            )

            // Profile Header Card (Bento Box)
            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier.fillMaxWidth(),
                label = "profileHeaderLoad",
                skeletonContent = {
                    ProfileHeaderSkeletonCard(isDark = isDark)
                },
            ) {
                ProfileHeaderCard(
                    uiState = uiState,
                    isDark = isDark,
                    onPickAvatar = {
                        if (!viewModel.isAuthenticated()) {
                            viewModel.notifyMessage(
                                "Please log in online to upload a profile avatar picture.",
                            )
                        } else {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        }
                    },
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ProfileSectionLabel("PROFILE SETTINGS")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsTile(
                icon = Icons.Filled.Edit,
                title = "Edit Profile Details",
                subtitle = "Change name, university, dept, or year",
                iconColor = Color(0xFF3B82F6),
                isDark = isDark,
                onClick = { showEditSheet = true },
            )

            Spacer(modifier = Modifier.height(16.dp))
            ProfileSectionLabel("PREFERENCES")
            Spacer(modifier = Modifier.height(8.dp))
            DarkModeTile(
                checked = effectiveDarkSwitch,
                isDark = isDark,
                onCheckedChange = { enabled ->
                    view.performBunkHaptic(
                        if (enabled) BunkHapticEffect.TOGGLE_ON else BunkHapticEffect.TOGGLE_OFF,
                    )
                    viewModel.setDarkMode(enabled)
                },
            )

            Spacer(modifier = Modifier.height(16.dp))
            ProfileSectionLabel("BATCH WORKSPACE")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsTile(
                icon = Icons.Filled.Share,
                title = "Share & Import Timetable",
                subtitle = "Sync schedule with roommates & classmates",
                iconColor = Color(0xFF22C55E),
                isDark = isDark,
                onClick = {
                    viewModel.clearGeneratedCode()
                    showShareSheet = true
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingsTile(
                icon = Icons.Filled.Download,
                title = "Export Attendance Report (PDF)",
                subtitle = "Save a detailed report of your records",
                iconColor = Color(0xFFF59E0B),
                isDark = isDark,
                onClick = viewModel::notifyPdfComingSoon,
            )

            Spacer(modifier = Modifier.height(16.dp))
            ProfileSectionLabel("ABOUT")
            Spacer(modifier = Modifier.height(8.dp))
            SettingsTile(
                icon = Icons.Filled.Info,
                title = "About Bunk Guru",
                subtitle = "Meet the creators of Bunk Guru",
                iconColor = Color(0xFF14B8A6),
                isDark = isDark,
                onClick = onOpenAbout,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Logout button card
            val logoutShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(logoutShape)
                    .background(Color(0xFFEF4444).copy(alpha = 0.08f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.20f), logoutShape)
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TAP)
                        showLogoutDialog = true
                    }
                    .padding(vertical = 16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Logout",
                    fontFamily = InterFontFamily,
                    color = Color(0xFFEF4444),
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 88.dp, start = 20.dp, end = 20.dp),
        )
    }

    if (showEditSheet) {
        EditProfileModalSheet(
            initialName = uiState.displayName,
            initialUniversity = uiState.effectiveUniversity,
            initialDepartment = uiState.effectiveDepartment,
            initialYear = uiState.effectiveYear,
            onDismiss = { showEditSheet = false },
            onSave = { name, uni, dept, year ->
                showEditSheet = false
                viewModel.updateProfile(name, uni, dept, year)
            },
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

    uiState.pendingBatchSync?.let { batch ->
        BatchSyncSheet(
            subjects = batch.subjects,
            isSubmitting = uiState.isCommittingBatch,
            onDismiss = viewModel::dismissBatchSync,
            onConfirm = { updatedSubjects ->
                viewModel.commitBatchSync(updatedSubjects, batch.schedule)
            },
            isScanning = uiState.isScanningAttendance,
            scanMessage = uiState.scanMessage,
            scannedOverrides = uiState.scannedAttendanceOverrides,
            onAutoFillScan = {
                batchScanPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
        )
    }

    uiState.successDialogStats?.let { (subCount, slotCount) ->
        BatchImportSuccessDialog(
            title = "Batch Joined Successfully!",
            subtitle = "Your course tracker and timetable are now synced with this batch.",
            subjectCount = subCount,
            slotCount = slotCount,
            onDone = {
                viewModel.dismissSuccessDialog()
                onBatchSyncedNavigateDashboard()
            },
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout") },
            text = {
                Text(
                    "Are you sure you want to log out? All your local databases and sessions will be reset.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        view.performBunkHaptic(BunkHapticEffect.REJECT)
                        showLogoutDialog = false
                        viewModel.signOut()
                    },
                ) {
                    Text("Logout", color = Color(0xFFEF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ProfileSectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        color = Color.Gray,
    )
}

@Composable
private fun ProfileHeaderSkeletonCard(isDark: Boolean) {
    val cardShape = RoundedCornerShape(20.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, cardShape)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonLoader(width = 76.dp, height = 76.dp, cornerRadius = 38.dp)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            SkeletonLoader(width = 140.dp, height = 20.dp, cornerRadius = 6.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonLoader(width = 175.dp, height = 12.dp, cornerRadius = 4.dp)
            Spacer(modifier = Modifier.height(10.dp))
            SkeletonLoader(width = 120.dp, height = 10.dp, cornerRadius = 4.dp)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonLoader(width = 160.dp, height = 20.dp, cornerRadius = 10.dp)
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    uiState: ProfileUiState,
    isDark: Boolean,
    onPickAvatar: () -> Unit,
) {
    val view = LocalView.current
    val cardShape = RoundedCornerShape(20.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 8.dp else 6.dp,
                shape = cardShape,
                ambientColor = if (isDark) Color.Black.copy(alpha = 0.30f) else Color(0xFF3F51B5).copy(alpha = 0.04f),
                spotColor = if (isDark) Color.Black.copy(alpha = 0.30f) else Color(0xFF3F51B5).copy(alpha = 0.04f),
            )
            .clip(cardShape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, cardShape)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clickable(enabled = !uiState.isUploadingAvatar) {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onPickAvatar()
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (isDark) {
                            Color.White.copy(alpha = 0.10f)
                        } else {
                            Color(0xFF3F51B5).copy(alpha = 0.10f)
                        },
                        shape = CircleShape,
                    )
                    .background(BunkPalette.PrimaryLight.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.isUploadingAvatar) {
                    CircularProgressIndicator(
                        strokeWidth = 2.5.dp,
                        color = BunkPalette.PrimaryLight,
                        modifier = Modifier.size(32.dp),
                    )
                } else {
                    UserAvatar(
                        displayName = uiState.displayName,
                        avatarUrl = uiState.profile?.avatarUrl,
                        radius = 38.dp,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(BunkPalette.PrimaryLight)
                    .padding(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Upload photo",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = uiState.displayName,
                style = BunkTypography.displayMedium.copy(fontSize = 20.sp),
                color = BunkTheme.colors.textMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MailOutline,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = uiState.effectiveEmail,
                    style = BunkTypography.bodySmall.copy(fontSize = 12.sp),
                    color = BunkTheme.colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.effectiveUniversity,
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFFC3C0FF) else BunkPalette.PrimaryLight.copy(alpha = 0.80f),
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isDark) {
                            Color(0xFF3F51B5).copy(alpha = 0.20f)
                        } else {
                            BunkPalette.PrimaryFixed.copy(alpha = 0.20f)
                        },
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "${uiState.effectiveDepartment} · ${uiState.effectiveYear}",
                    fontFamily = InterFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) BunkPalette.PrimaryDark else BunkPalette.PrimaryLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DarkModeTile(
    checked: Boolean,
    isDark: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.04f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.04f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF9333EA).copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.DarkMode,
                contentDescription = null,
                tint = Color(0xFF9333EA),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Dark Theme",
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Text(
                text = "Easy on the eyes at night",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = Color.Gray,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BunkPalette.PrimaryLight,
            ),
        )
    }
}

@Composable
private fun SettingsTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.04f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.04f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, borderColor, shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = Color.Gray,
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = Color.Gray,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileModalSheet(
    initialName: String,
    initialUniversity: String,
    initialDepartment: String,
    initialYear: String,
    onDismiss: () -> Unit,
    onSave: (name: String, university: String, department: String, year: String) -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialName) }
    var uni by remember { mutableStateOf(initialUniversity) }
    var dept by remember { mutableStateOf(initialDepartment) }
    var year by remember { mutableStateOf(initialYear) }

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
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Edit Profile",
                style = BunkTypography.displayMedium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(20.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                hintText = "Display Name",
                prefixIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = uni,
                onValueChange = { uni = it },
                hintText = "University",
                prefixIcon = { Icon(Icons.Filled.School, contentDescription = null) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = dept,
                onValueChange = { dept = it },
                hintText = "Department",
                prefixIcon = { Icon(Icons.Filled.CorporateFare, contentDescription = null) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = year,
                onValueChange = { year = it },
                hintText = "Year (e.g. 1st Year)",
                prefixIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null) },
            )
            Spacer(modifier = Modifier.height(20.dp))

            CustomButton(
                hapticEffect = BunkHapticEffect.CONFIRM,
                onClick = {
                    onSave(name, uni, dept, year)
                },
            ) {
                Text(
                    text = "Save Profile",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
