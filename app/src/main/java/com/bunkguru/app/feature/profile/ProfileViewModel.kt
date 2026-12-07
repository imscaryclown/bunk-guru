package com.bunkguru.app.feature.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.ImageUtils
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.domain.math.AttendanceMath
import com.bunkguru.app.data.model.Profile
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.SharedBatchData
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.data.repository.AuthRepository
import com.bunkguru.app.data.repository.ProfileRepository
import com.bunkguru.app.feature.subjects.SubjectParser
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val attendanceRepository: AttendanceRepository,
    private val subjectParser: SubjectParser,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val localState = MutableStateFlow(ProfileLocalState())
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<ProfileUiState> = combine(
        profileRepository.observeProfile(),
        profileRepository.observeDarkModePreference(),
        attendanceRepository.isSyncing,
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        localState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profile = values[0] as Profile?
        val darkPref = values[1] as Boolean?
        val syncing = values[2] as Boolean
        @Suppress("UNCHECKED_CAST")
        val subjects = values[3] as List<Subject>
        @Suppress("UNCHECKED_CAST")
        val slots = values[4] as List<ScheduleSlot>
        val local = values[5] as ProfileLocalState

        buildProfileUiState(
            profile = profile,
            darkPref = darkPref,
            syncing = syncing,
            subjects = subjects,
            slots = slots,
            local = local,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createInitialUiState(),
    )

    private fun createInitialUiState(): ProfileUiState {
        if (!profileRepository.isProfileCacheReadyNow() ||
            !profileRepository.isDarkModeCacheReadyNow()
        ) {
            return ProfileUiState(isLoaded = false)
        }
        return buildProfileUiState(
            profile = profileRepository.currentProfileSnapshot(),
            darkPref = profileRepository.currentDarkModePreferenceSnapshot(),
            syncing = attendanceRepository.isSyncing.value,
            subjects = attendanceRepository.currentSubjectsSnapshot().orEmpty(),
            slots = attendanceRepository.currentScheduleSlotsSnapshot().orEmpty(),
            local = localState.value,
        )
    }

    private fun buildProfileUiState(
        profile: Profile?,
        darkPref: Boolean?,
        syncing: Boolean,
        subjects: List<Subject>,
        slots: List<ScheduleSlot>,
        local: ProfileLocalState,
    ): ProfileUiState {
        var totalClasses = 0
        var attendedClasses = 0
        for (subject in subjects) {
            totalClasses += subject.totalClasses + subject.practicalTotal
            attendedClasses += subject.attendedClasses + subject.practicalAttended
        }
        val overallPct = if (totalClasses > 0) {
            AttendanceMath.currentPercent(attendedClasses, totalClasses)
        } else {
            null
        }

        return computeProfileUiState(
            profile = profile,
            darkModePreference = darkPref,
            syncing = syncing,
        ).copy(
            isUploadingAvatar = local.isUploadingAvatar,
            generatedShareCode = local.generatedShareCode,
            isGeneratingCode = local.isGeneratingCode,
            isLoadingShareCode = local.isLoadingShareCode,
            pendingBatchSync = local.pendingBatchSync,
            isScanningAttendance = local.isScanningAttendance,
            scanMessage = local.scanMessage,
            scannedAttendanceOverrides = local.scannedAttendanceOverrides,
            isCommittingBatch = local.isCommittingBatch,
            successDialogStats = local.successDialogStats,
            subjectCount = subjects.size,
            weeklySlotCount = slots.size,
            overallPercent = overallPct,
            isSyncing = syncing,
            isCloudConnected = authRepository.isAuthenticated(),
        )
    }

    fun isAuthenticated(): Boolean = authRepository.isAuthenticated()

    fun uploadAvatar(uri: Uri) {
        if (!authRepository.isAuthenticated()) {
            viewModelScope.launch {
                _events.send(
                    UiEvent.ShowMessage("Please log in online to upload a profile avatar picture."),
                )
            }
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isUploadingAvatar = true) }
            try {
                val bytes = withContext(ioDispatcher) {
                    ImageUtils.readScaledImageBytes(
                        context = appContext,
                        uri = uri,
                        maxDimension = 500,
                        quality = 85,
                    )
                }
                if (bytes == null) {
                    _events.send(UiEvent.ShowMessage("Could not read selected image."))
                    return@launch
                }
                if (bytes.size > MAX_AVATAR_BYTES) {
                    _events.send(UiEvent.ShowMessage("Image size must be under 2MB."))
                    return@launch
                }

                when (val result = profileRepository.uploadAvatar(bytes, "jpg")) {
                    is AppResult.Success -> {
                        _events.send(
                            UiEvent.ShowMessage(
                                "Profile picture updated successfully! 📸",
                                isSuccess = true,
                            ),
                        )
                    }
                    is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
                }
            } catch (t: Throwable) {
                _events.send(UiEvent.ShowMessage("Upload failed: ${t.message}"))
            } finally {
                localState.update { it.copy(isUploadingAvatar = false) }
            }
        }
    }

    fun updateProfile(
        displayName: String,
        university: String,
        department: String,
        year: String,
    ) {
        viewModelScope.launch {
            _events.send(UiEvent.ShowMessage("Updating profile..."))
            when (
                val result = profileRepository.updateProfile(
                    displayName = displayName.trim(),
                    university = university.trim(),
                    department = department.trim(),
                    year = year.trim(),
                )
            ) {
                is AppResult.Success -> {
                    _events.send(UiEvent.ShowMessage("Profile updated! ✨", isSuccess = true))
                }
                is AppResult.Error -> {
                    _events.send(UiEvent.ShowMessage("Failed to update: ${result.message}"))
                }
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            profileRepository.setDarkMode(enabled)
        }
    }

    fun clearGeneratedCode() {
        localState.update { it.copy(generatedShareCode = "", isGeneratingCode = false) }
    }

    fun generateShareCode() {
        if (!authRepository.isAuthenticated()) {
            viewModelScope.launch {
                _events.send(
                    UiEvent.ShowMessage("Please log in online to generate sharing codes."),
                )
            }
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isGeneratingCode = true, generatedShareCode = "") }
            when (val result = attendanceRepository.generateShareCode()) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(isGeneratingCode = false, generatedShareCode = result.data)
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isGeneratingCode = false) }
                    _events.send(UiEvent.ShowMessage("Failed: ${result.message}"))
                }
            }
        }
    }

    fun loadBatchCode(code: String) {
        val trimmed = code.trim()
        if (trimmed.length < 3) {
            viewModelScope.launch {
                _events.send(UiEvent.ShowMessage("Please enter a valid share code."))
            }
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isLoadingShareCode = true) }
            when (val result = attendanceRepository.fetchSharedBatch(trimmed)) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(
                            isLoadingShareCode = false,
                            pendingBatchSync = result.data,
                            scanMessage = null,
                            scannedAttendanceOverrides = null,
                            isScanningAttendance = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isLoadingShareCode = false) }
                    _events.send(UiEvent.ShowMessage("Import failed: ${result.message}"))
                }
            }
        }
    }

    fun scanAttendanceForBatch(uris: List<Uri>) {
        val batch = localState.value.pendingBatchSync ?: return
        if (uris.isEmpty() || localState.value.isScanningAttendance) return

        viewModelScope.launch {
            localState.update { it.copy(isScanningAttendance = true, scanMessage = null) }
            try {
                val imagesBytes = withContext(ioDispatcher) {
                    uris.mapNotNull { ImageUtils.readScaledImageBytes(appContext, it) }
                }
                if (imagesBytes.isEmpty()) {
                    localState.update {
                        it.copy(
                            isScanningAttendance = false,
                            scanMessage = "❌ Error scanning images." to false,
                        )
                    }
                    return@launch
                }

                val expectedSubjects = batch.subjects.map { it.name }
                val parsed = subjectParser.parseMappedImages(imagesBytes, expectedSubjects)

                when {
                    parsed == null -> {
                        localState.update {
                            it.copy(
                                isScanningAttendance = false,
                                scanMessage =
                                    "⚠️ AI service was temporarily busy or timed out. Please tap scan again." to false,
                            )
                        }
                    }
                    parsed.isEmpty() -> {
                        localState.update {
                            it.copy(
                                isScanningAttendance = false,
                                scanMessage =
                                    "❌ No attendance records found in screenshot. Ensure the table is clearly visible." to false,
                            )
                        }
                    }
                    else -> {
                        val overrides = mutableMapOf<String, Pair<Int, Int>>()
                        var autoFilledCount = 0
                        for (entry in parsed) {
                            val match = matchSubjectByNameOrAcronym(entry.subjectName, batch.subjects)
                            if (match != null) {
                                overrides[match.id] = entry.attendedClasses to entry.practicalAttended
                                autoFilledCount++
                            }
                        }

                        val msg = if (autoFilledCount > 0) {
                            "✅ Auto-filled $autoFilledCount subjects!" to true
                        } else {
                            "⚠️ Detected ${parsed.size} subjects, but none matched your course names." to false
                        }

                        localState.update {
                            it.copy(
                                isScanningAttendance = false,
                                scannedAttendanceOverrides = overrides,
                                scanMessage = msg,
                            )
                        }
                    }
                }
            } catch (_: Throwable) {
                localState.update {
                    it.copy(
                        isScanningAttendance = false,
                        scanMessage = "❌ Error scanning images." to false,
                    )
                }
            }
        }
    }

    fun dismissBatchSync() {
        localState.update {
            it.copy(
                pendingBatchSync = null,
                isCommittingBatch = false,
                isScanningAttendance = false,
                scanMessage = null,
                scannedAttendanceOverrides = null,
            )
        }
    }

    fun commitBatchSync(
        updatedSubjects: List<Subject>,
        schedule: List<ScheduleSlot>,
    ) {
        viewModelScope.launch {
            localState.update { it.copy(isCommittingBatch = true) }
            when (
                val result = attendanceRepository.commitSharedData(
                    importedSubjects = updatedSubjects,
                    importedSlots = schedule,
                    includeAttendanceStats = true,
                )
            ) {
                is AppResult.Success -> {
                    localState.update {
                        it.copy(
                            isCommittingBatch = false,
                            pendingBatchSync = null,
                            scanMessage = null,
                            scannedAttendanceOverrides = null,
                            successDialogStats = updatedSubjects.size to schedule.size,
                        )
                    }
                }
                is AppResult.Error -> {
                    localState.update { it.copy(isCommittingBatch = false) }
                    _events.send(UiEvent.ShowMessage("Failed to join batch: ${result.message}"))
                }
            }
        }
    }

    fun dismissSuccessDialog() {
        localState.update { it.copy(successDialogStats = null) }
    }

    fun notifyPdfComingSoon() {
        viewModelScope.launch {
            _events.send(UiEvent.ShowMessage("PDF export coming soon! 📑"))
        }
    }

    fun syncNow() {
        if (!authRepository.isAuthenticated()) {
            viewModelScope.launch {
                _events.send(UiEvent.ShowMessage("Sign in online to sync with cloud backup."))
            }
            return
        }
        if (attendanceRepository.isSyncing.value) return
        viewModelScope.launch {
            when (val result = attendanceRepository.syncFromCloud(force = true)) {
                is AppResult.Success -> _events.send(
                    UiEvent.ShowMessage("Cloud backup is up to date", isSuccess = true),
                )
                is AppResult.Error -> _events.send(UiEvent.ShowMessage(result.message))
            }
        }
    }

    fun notifyMessage(message: String) {
        viewModelScope.launch {
            _events.send(UiEvent.ShowMessage(message))
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _events.send(UiEvent.ShowMessage("Signing out..."))
            authRepository.signOut()
        }
    }

    private data class ProfileLocalState(
        val isUploadingAvatar: Boolean = false,
        val generatedShareCode: String = "",
        val isGeneratingCode: Boolean = false,
        val isLoadingShareCode: Boolean = false,
        val pendingBatchSync: SharedBatchData? = null,
        val isScanningAttendance: Boolean = false,
        val scanMessage: Pair<String, Boolean>? = null,
        val scannedAttendanceOverrides: Map<String, Pair<Int, Int>>? = null,
        val isCommittingBatch: Boolean = false,
        val successDialogStats: Pair<Int, Int>? = null,
    )

    companion object {
        private const val MAX_AVATAR_BYTES = 2 * 1024 * 1024
        private val WORD_SPLIT_REGEX = Regex("[^a-zA-Z0-9]+")

        internal fun matchSubjectByNameOrAcronym(
            parsedName: String,
            candidates: List<Subject>,
        ): Subject? {
            val cleanParsed = parsedName.lowercase().trim()
            if (cleanParsed.isEmpty()) return null

            // 1. Exact match
            candidates.firstOrNull { it.name.lowercase().trim() == cleanParsed }?.let { return it }

            // 2. Substring match
            candidates.firstOrNull { candidate ->
                val name = candidate.name.lowercase().trim()
                name.contains(cleanParsed) || cleanParsed.contains(name)
            }?.let { return it }

            // 3. Acronym match (e.g., EDP -> Engineering Design and Prototyping)
            candidates.firstOrNull { candidate ->
                val initials = candidate.name.lowercase().trim()
                    .split(WORD_SPLIT_REGEX)
                    .filter { it.isNotEmpty() }
                    .map { it[0] }
                    .joinToString("")
                initials == cleanParsed
            }?.let { return it }

            return null
        }
    }
}

internal fun computeProfileUiState(
    profile: com.bunkguru.app.data.model.Profile?,
    darkModePreference: Boolean?,
    syncing: Boolean,
): ProfileUiState = ProfileUiState(
    profile = profile,
    authEmail = profile?.email.orEmpty(),
    darkModePreference = darkModePreference,
    isLoaded = true,
    showSkeleton = profile == null && syncing,
)
