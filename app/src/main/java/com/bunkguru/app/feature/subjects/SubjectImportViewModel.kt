package com.bunkguru.app.feature.subjects

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.core.common.ImageUtils
import com.bunkguru.app.core.common.IoDispatcher
import com.bunkguru.app.core.common.UiEvent
import com.bunkguru.app.core.ui.components.ImportConflictMode
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.navigation.SubjectReviewRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class SubjectImportUiState(
    val isProcessing: Boolean = false,
    val processingMessage: String = "",
)

sealed interface SubjectImportNavEvent {
    data class OpenReview(val subjectsJson: String) : SubjectImportNavEvent
}

@HiltViewModel
class SubjectImportViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val subjectParser: SubjectParser,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubjectImportUiState())
    val uiState: StateFlow<SubjectImportUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _navEvents = Channel<SubjectImportNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    fun importFromImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = SubjectImportUiState(true, "AI is scanning images...")
            try {
                val imagesBytes = withContext(ioDispatcher) {
                    uris.mapNotNull { ImageUtils.readScaledImageBytes(appContext, it) }
                }
                val parsed = subjectParser.parseImages(imagesBytes)
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = SubjectImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to process images: ${t.message}"))
            }
        }
    }

    fun importFromCsv(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = SubjectImportUiState(true, "Parsing CSV...")
            try {
                val content = withContext(ioDispatcher) {
                    ImageUtils.readTextFromUri(appContext, uri).orEmpty()
                }
                val parsed = withContext(ioDispatcher) {
                    SubjectParser.parseCsv(content)
                }
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = SubjectImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to parse CSV: ${t.message}"))
            }
        }
    }

    fun importFromText(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = SubjectImportUiState(true, "AI is extracting subjects...")
            try {
                val parsed = subjectParser.parseText(text)
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = SubjectImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to extract: ${t.message}"))
            }
        }
    }

    private suspend fun handleParsedResult(parsed: List<ParsedSubject>) {
        _uiState.value = SubjectImportUiState()
        if (parsed.isEmpty()) {
            _events.send(UiEvent.ShowMessage("Could not find any subject data"))
            return
        }
        val encoded = json.encodeToString(parsed)
        _navEvents.send(SubjectImportNavEvent.OpenReview(encoded))
    }
}

data class SubjectReviewUiState(
    val parsedSubjects: List<ParsedSubject> = emptyList(),
    val existingSubjects: List<Subject> = emptyList(),
    val conflictMode: ImportConflictMode = ImportConflictMode.MERGE,
    val isSaving: Boolean = false,
)

@HiltViewModel
class SubjectReviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val attendanceRepository: AttendanceRepository,
    json: Json,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<SubjectReviewRoute>()
    private val parsedList: List<ParsedSubject> =
        runCatching { json.decodeFromString<List<ParsedSubject>>(route.subjectsJson) }
            .getOrDefault(emptyList())

    private val localState = MutableStateFlow(
        SubjectReviewUiState(parsedSubjects = parsedList),
    )

    val uiState: StateFlow<SubjectReviewUiState> = combine(
        attendanceRepository.observeSubjects(),
        localState,
    ) { existing, state ->
        state.copy(existingSubjects = existing)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = localState.value,
    )

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _completed = Channel<Unit>(Channel.BUFFERED)
    val completed = _completed.receiveAsFlow()

    fun setConflictMode(mode: ImportConflictMode) {
        localState.update { it.copy(conflictMode = mode) }
    }

    fun importAll() {
        val snapshot = uiState.value
        if (snapshot.parsedSubjects.isEmpty() || snapshot.isSaving) return

        viewModelScope.launch {
            localState.update { it.copy(isSaving = true) }
            try {
                if (snapshot.conflictMode == ImportConflictMode.REPLACE &&
                    snapshot.existingSubjects.isNotEmpty()
                ) {
                    for (sub in snapshot.existingSubjects) {
                        attendanceRepository.deleteSubject(sub.id)
                    }
                }

                val existingNames = if (snapshot.conflictMode == ImportConflictMode.REPLACE) {
                    emptySet()
                } else {
                    snapshot.existingSubjects.mapTo(HashSet()) { it.name.trim().lowercase() }
                }

                for (parsed in snapshot.parsedSubjects) {
                    val cleanName = parsed.subjectName.trim()
                    if (cleanName.isEmpty()) continue
                    if (cleanName.lowercase() in existingNames) continue

                    val isPracticalOnly = parsed.hasPractical &&
                        parsed.totalClasses == 0 &&
                        parsed.practicalTotal > 0

                    val result = attendanceRepository.addSubject(
                        name = cleanName,
                        professor = parsed.professor.trim(),
                        totalClasses = parsed.totalClasses,
                        attendedClasses = parsed.attendedClasses,
                        hasPractical = parsed.hasPractical,
                        isPracticalOnly = isPracticalOnly,
                        practicalTotal = parsed.practicalTotal,
                        practicalAttended = parsed.practicalAttended,
                    )
                    if (result is AppResult.Error) {
                        throw IllegalStateException(result.message)
                    }
                }

                _events.send(UiEvent.ShowMessage("Subjects imported successfully!", isSuccess = true))
                _completed.send(Unit)
            } catch (t: Throwable) {
                localState.update { it.copy(isSaving = false) }
                _events.send(UiEvent.ShowMessage("Error importing: ${t.message}"))
            }
        }
    }
}
