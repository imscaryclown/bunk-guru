package com.bunkguru.app.feature.profile

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CorporateFare
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.BuildConfig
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
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.OutfitFontFamily
import com.bunkguru.app.data.model.Profile
import java.util.Locale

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

    ProfileScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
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
        onOpenEditProfile = { showEditSheet = true },
        onToggleDarkMode = viewModel::setDarkMode,
        onSyncNow = viewModel::syncNow,
        onOpenShareSheet = {
            viewModel.clearGeneratedCode()
            showShareSheet = true
        },
        onPdfExport = viewModel::notifyPdfComingSoon,
        onOpenAbout = onOpenAbout,
        onRequestLogout = { showLogoutDialog = true },
        modifier = modifier,
    )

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
        val colors = BunkTheme.colors
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = colors.bgSurface,
            titleContentColor = colors.textMain,
            textContentColor = colors.textMuted,
            title = {
                Text(
                    text = "Confirm Sign Out",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to sign out? All local offline caches and sessions will be reset.",
                    fontFamily = InterFontFamily,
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
                    Text(
                        text = "Sign Out",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFEF4444),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = "Cancel",
                        fontFamily = InterFontFamily,
                        color = colors.textMuted,
                    )
                }
            },
        )
    }
}

@Composable
internal fun ProfileScreenContent(
    uiState: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onPickAvatar: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onOpenShareSheet: () -> Unit,
    onPdfExport: () -> Unit,
    onOpenAbout: () -> Unit,
    onRequestLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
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
                subtitle = "Student passport & workspace",
                padding = PaddingValues(bottom = 16.dp),
            )

            AnimatedScreenLoadContent(
                isLoaded = uiState.isLoaded,
                showSkeleton = uiState.showSkeleton,
                modifier = Modifier.fillMaxWidth(),
                label = "profileHeaderLoad",
                skeletonContent = {
                    ProfileHeaderSkeletonCard(isDark = isDark)
                },
            ) {
                StudentPassportHeroCard(
                    uiState = uiState,
                    onPickAvatar = onPickAvatar,
                    onEditClick = onOpenEditProfile,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ProfileSectionLabel("APPEARANCE & SYNC")
            Spacer(modifier = Modifier.height(10.dp))
            SettingsGroupCard {
                DarkModeSettingRow(
                    checked = effectiveDarkSwitch,
                    onCheckedChange = { enabled ->
                        view.performBunkHaptic(
                            if (enabled) BunkHapticEffect.TOGGLE_ON else BunkHapticEffect.TOGGLE_OFF,
                        )
                        onToggleDarkMode(enabled)
                    },
                )
                SettingsGroupDivider()
                CloudSyncSettingRow(
                    isSyncing = uiState.isSyncing,
                    isCloudConnected = uiState.isCloudConnected,
                    onSyncNow = onSyncNow,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ProfileSectionLabel("BATCH WORKSPACE")
            Spacer(modifier = Modifier.height(10.dp))
            SettingsGroupCard {
                SettingsRowTile(
                    icon = Icons.Rounded.Share,
                    title = "Share & Import Timetable",
                    subtitle = "Sync schedule with roommates & classmates",
                    iconColor = Color(0xFF16A34A),
                    onClick = onOpenShareSheet,
                )
                SettingsGroupDivider()
                SettingsRowTile(
                    icon = Icons.Rounded.Download,
                    title = "Export Attendance Report",
                    subtitle = "Generate a detailed PDF summary",
                    iconColor = Color(0xFFF59E0B),
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(colors.bgSurfaceContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "SOON",
                                fontFamily = InterFontFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp,
                                color = colors.textMuted,
                            )
                        }
                    },
                    onClick = onPdfExport,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ProfileSectionLabel("ACCOUNT & INFO")
            Spacer(modifier = Modifier.height(10.dp))
            SettingsGroupCard {
                SettingsRowTile(
                    icon = Icons.Rounded.Edit,
                    title = "Edit Profile Details",
                    subtitle = "Update name, university, dept & year",
                    iconColor = Color(0xFF3B82F6),
                    onClick = onOpenEditProfile,
                )
                SettingsGroupDivider()
                SettingsRowTile(
                    icon = Icons.Rounded.Info,
                    title = "About Bunk Guru",
                    subtitle = "Story, capabilities & creators",
                    iconColor = Color(0xFF0D9488),
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.bgSurfaceLow)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME}",
                                    fontFamily = InterFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textMuted,
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = colors.outline,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    onClick = onOpenAbout,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sign Out Action Card
            val logoutShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(logoutShape)
                    .background(Color(0xFFEF4444).copy(alpha = if (isDark) 0.12f else 0.08f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.24f), logoutShape)
                    .clickable {
                        view.performBunkHaptic(BunkHapticEffect.TAP)
                        onRequestLogout()
                    }
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    fontFamily = InterFontFamily,
                    color = Color(0xFFEF4444),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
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
}

@Composable
private fun ProfileSectionLabel(text: String) {
    val colors = BunkTheme.colors
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp,
        color = colors.outline,
        modifier = Modifier.padding(start = 4.dp),
    )
}

@Composable
private fun SettingsGroupCard(
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val shape = RoundedCornerShape(20.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.bgSurface)
            .border(1.dp, borderColor, shape),
        content = content,
    )
}

@Composable
private fun SettingsGroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = BunkTheme.colors.borderSubtle,
    )
}

@Composable
private fun ProfileHeaderSkeletonCard(isDark: Boolean) {
    val colors = BunkTheme.colors
    val cardShape = RoundedCornerShape(24.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(1.dp, borderColor, cardShape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonLoader(width = 76.dp, height = 76.dp, cornerRadius = 38.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                SkeletonLoader(width = 148.dp, height = 22.dp, cornerRadius = 6.dp)
                Spacer(modifier = Modifier.height(8.dp))
                SkeletonLoader(width = 180.dp, height = 13.dp, cornerRadius = 4.dp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonLoader(width = 130.dp, height = 26.dp, cornerRadius = 13.dp)
            SkeletonLoader(width = 110.dp, height = 26.dp, cornerRadius = 13.dp)
        }
        Spacer(modifier = Modifier.height(18.dp))
        SkeletonLoader(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            cornerRadius = 12.dp,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentPassportHeroCard(
    uiState: ProfileUiState,
    onPickAvatar: () -> Unit,
    onEditClick: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val cardShape = RoundedCornerShape(24.dp)
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.07f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.32f)
    }

    val ringGradient = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF818CF8), Color(0xFFC084FC)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF9333EA)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 8.dp else 6.dp,
                shape = cardShape,
                ambientColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.14f else 0.06f),
                spotColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.14f else 0.06f),
            )
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(1.dp, borderColor, cardShape),
    ) {
        // Ambient top-right brand glow matching Dashboard
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 36.dp, y = (-36).dp)
                .size(160.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BunkPalette.PrimaryContainer.copy(alpha = if (isDark) 0.18f else 0.09f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Avatar with gradient ring
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clickable(enabled = !uiState.isUploadingAvatar) {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onPickAvatar()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, ringGradient, CircleShape)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(colors.primary.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (uiState.isUploadingAvatar) {
                            CircularProgressIndicator(
                                strokeWidth = 2.5.dp,
                                color = colors.primary,
                                modifier = Modifier.size(30.dp),
                            )
                        } else {
                            UserAvatar(
                                displayName = uiState.displayName,
                                avatarUrl = uiState.profile?.avatarUrl,
                                radius = 34.dp,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(colors.bgSurface)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(BunkPalette.PrimaryContainer),
                        contentAlignment = Alignment.Center,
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
                        fontFamily = OutfitFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = (-0.3).sp,
                        color = colors.textMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MailOutline,
                            contentDescription = null,
                            tint = colors.outline,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = uiState.effectiveEmail,
                            fontFamily = InterFontFamily,
                            fontSize = 12.5.sp,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Quick Edit button
                val editShape = RoundedCornerShape(11.dp)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(editShape)
                        .background(colors.bgSurfaceLow)
                        .border(1.dp, colors.borderSubtle, editShape)
                        .clickable {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onEditClick()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit Profile",
                        tint = colors.primary,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Academic identity chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = uiState.effectiveUniversity,
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.bgSurfaceLow)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "${uiState.effectiveDepartment} · ${uiState.effectiveYear}",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.borderSubtle)
            Spacer(modifier = Modifier.height(14.dp))

            // Academic Snapshot 3-Column Strip
            val pctText = uiState.overallPercent?.let {
                "${String.format(Locale.US, "%.1f", it)}%"
            } ?: "—"
            val pctColor = when {
                uiState.overallPercent == null -> colors.textMain
                uiState.overallPercent >= 75.0 -> colors.greenText
                else -> colors.redText
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PassportStatColumn(
                    label = "SUBJECTS",
                    value = "${uiState.subjectCount}",
                    valueColor = colors.textMain,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.borderSubtle),
                )
                PassportStatColumn(
                    label = "WEEKLY SLOTS",
                    value = "${uiState.weeklySlotCount}",
                    valueColor = colors.textMain,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(colors.borderSubtle),
                )
                PassportStatColumn(
                    label = "OVERALL",
                    value = pctText,
                    valueColor = pctColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PassportStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            color = colors.outline,
        )
    }
}

@Composable
private fun DarkModeSettingRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = BunkTheme.colors
    val accentColor = Color(0xFF9333EA)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (checked) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Dark Theme",
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (checked) "Dark palette active" else "Light palette active",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = colors.textMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BunkPalette.PrimaryContainer,
                uncheckedThumbColor = colors.outline,
                uncheckedTrackColor = colors.bgSurfaceContainer,
                uncheckedBorderColor = colors.outlineVariant,
            ),
        )
    }
}

@Composable
private fun CloudSyncSettingRow(
    isSyncing: Boolean,
    isCloudConnected: Boolean,
    onSyncNow: () -> Unit,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val accentColor = when {
        isSyncing -> colors.primary
        isCloudConnected -> Color(0xFF16A34A)
        else -> colors.outline
    }
    val icon = when {
        isSyncing -> Icons.Rounded.CloudSync
        isCloudConnected -> Icons.Rounded.CloudDone
        else -> Icons.Rounded.CloudOff
    }
    val subtitle = when {
        isSyncing -> "Syncing your records..."
        isCloudConnected -> "Synced with Supabase"
        else -> "Local offline mode"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isSyncing) {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onSyncNow()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Cloud Backup",
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = colors.textMuted,
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(colors.primary.copy(alpha = if (colors.isDark) 0.16f else 0.10f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = colors.primary,
                    modifier = Modifier.size(14.dp),
                )
            } else {
                Text(
                    text = "Sync",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }
    }
}

@Composable
private fun SettingsRowTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = colors.textMuted,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileModalSheet(
    initialName: String,
    initialUniversity: String,
    initialDepartment: String,
    initialYear: String,
    onDismiss: () -> Unit,
    onSave: (name: String, university: String, department: String, year: String) -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialName) }
    var uni by remember { mutableStateOf(initialUniversity) }
    var dept by remember { mutableStateOf(initialDepartment) }
    var year by remember { mutableStateOf(initialYear) }
    val yearPresets = remember { listOf("1st Year", "2nd Year", "3rd Year", "4th Year") }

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
                .padding(start = 22.dp, top = 12.dp, end = 22.dp, bottom = 24.dp),
        ) {
            SheetDragHandle(isDark = isDark)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Edit Profile",
                fontFamily = OutfitFontFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Update your student identity and campus info",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = colors.textMuted,
            )
            Spacer(modifier = Modifier.height(20.dp))

            CustomTextField(
                value = name,
                onValueChange = { name = it },
                labelText = "DISPLAY NAME",
                hintText = "Your name",
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(19.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(14.dp))
            CustomTextField(
                value = uni,
                onValueChange = { uni = it },
                labelText = "UNIVERSITY",
                hintText = "University or college",
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(19.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(14.dp))
            CustomTextField(
                value = dept,
                onValueChange = { dept = it },
                labelText = "DEPARTMENT",
                hintText = "e.g. Computer Science",
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Filled.CorporateFare,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(19.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(14.dp))
            CustomTextField(
                value = year,
                onValueChange = { year = it },
                labelText = "ACADEMIC YEAR",
                hintText = "e.g. 2nd Year",
                prefixIcon = {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                yearPresets.forEach { preset ->
                    val selected = year.trim().equals(preset, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) {
                                    colors.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
                                } else {
                                    colors.bgSurfaceContainer
                                },
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.primary else Color.Transparent,
                                shape = RoundedCornerShape(20.dp),
                            )
                            .clickable {
                                view.performBunkHaptic(BunkHapticEffect.TICK)
                                year = preset
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = preset,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) colors.primary else colors.textMuted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            CustomButton(
                color = BunkPalette.PrimaryContainer,
                hapticEffect = BunkHapticEffect.CONFIRM,
                onClick = { onSave(name, uni, dept, year) },
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

private fun sampleProfileUiState(): ProfileUiState = ProfileUiState(
    profile = Profile(
        id = "u-1",
        displayName = "Md Alfaaz",
        email = "alfaaz@galgotias.edu.in",
        university = "Galgotias University",
        department = "Computer Science",
        year = "2nd Year",
    ),
    darkModePreference = false,
    isLoaded = true,
    subjectCount = 6,
    weeklySlotCount = 19,
    overallPercent = 82.4,
    isCloudConnected = true,
)

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun ProfileLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        ProfileScreenContent(
            uiState = sampleProfileUiState(),
            snackbarHostState = remember { SnackbarHostState() },
            onPickAvatar = {},
            onOpenEditProfile = {},
            onToggleDarkMode = {},
            onSyncNow = {},
            onOpenShareSheet = {},
            onPdfExport = {},
            onOpenAbout = {},
            onRequestLogout = {},
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        ProfileScreenContent(
            uiState = sampleProfileUiState().copy(darkModePreference = true),
            snackbarHostState = remember { SnackbarHostState() },
            onPickAvatar = {},
            onOpenEditProfile = {},
            onToggleDarkMode = {},
            onSyncNow = {},
            onOpenShareSheet = {},
            onPdfExport = {},
            onOpenAbout = {},
            onRequestLogout = {},
        )
    }
}
