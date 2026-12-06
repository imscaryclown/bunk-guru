package com.bunkguru.app.feature.schedule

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
import com.bunkguru.app.data.model.ScheduleSlot
import com.bunkguru.app.data.model.Subject
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.navigation.TimetableReviewRoute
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

data class TimetableImportUiState(
    val isProcessing: Boolean = false,
    val processingMessage: String = "",
)

sealed interface TimetableImportNavEvent {
    data class OpenReview(val slotsJson: String) : TimetableImportNavEvent
}

@HiltViewModel
class TimetableImportViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val timetableParser: TimetableParser,
    private val json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimetableImportUiState())
    val uiState: StateFlow<TimetableImportUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _navEvents = Channel<TimetableImportNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    fun importFromImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = TimetableImportUiState(true, "AI is scanning images...")
            try {
                val imagesBytes = withContext(ioDispatcher) {
                    uris.mapNotNull { ImageUtils.readScaledImageBytes(appContext, it) }
                }
                val parsed = timetableParser.parseImages(imagesBytes)
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = TimetableImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to process images: ${t.message}"))
            }
        }
    }

    fun importFromCsv(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = TimetableImportUiState(true, "Parsing CSV...")
            try {
                val content = withContext(ioDispatcher) {
                    ImageUtils.readTextFromUri(appContext, uri).orEmpty()
                }
                val parsed = withContext(ioDispatcher) {
                    TimetableParser.parseCsv(content)
                }
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = TimetableImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to parse CSV: ${t.message}"))
            }
        }
    }

    fun importFromText(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = TimetableImportUiState(true, "AI is parsing text...")
            try {
                val parsed = timetableParser.parseText(text)
                handleParsedResult(parsed)
            } catch (t: Throwable) {
                _uiState.value = TimetableImportUiState()
                _events.send(UiEvent.ShowMessage("Failed to parse text: ${t.message}"))
            }
        }
    }

    private suspend fun handleParsedResult(parsed: List<ParsedSlot>) {
        _uiState.value = TimetableImportUiState()
        if (parsed.isEmpty()) {
            _events.send(UiEvent.ShowMessage("Could not find any timetable data"))
            return
        }
        val encoded = json.encodeToString(parsed)
        _navEvents.send(TimetableImportNavEvent.OpenReview(encoded))
    }
}

data class TimetableReviewUiState(
    val parsedSlots: List<ParsedSlot> = emptyList(),
    val existingSubjects: List<Subject> = emptyList(),
    val existingSlots: List<ScheduleSlot> = emptyList(),
    val conflictMode: ImportConflictMode = ImportConflictMode.MERGE,
    val isSaving: Boolean = false,
)

@HiltViewModel
class TimetableReviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val attendanceRepository: AttendanceRepository,
    json: Json,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<TimetableReviewRoute>()
    private val parsedList: List<ParsedSlot> =
        runCatching { json.decodeFromString<List<ParsedSlot>>(route.slotsJson) }
            .getOrDefault(emptyList())

    private val localState = MutableStateFlow(
        TimetableReviewUiState(parsedSlots = parsedList),
    )

    val uiState: StateFlow<TimetableReviewUiState> = combine(
        attendanceRepository.observeSubjects(),
        attendanceRepository.observeScheduleSlots(),
        localState,
    ) { existingSubjects, existingSlots, state ->
        state.copy(
            existingSubjects = existingSubjects,
            existingSlots = existingSlots,
        )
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
        if (snapshot.parsedSlots.isEmpty() || snapshot.isSaving) return

        viewModelScope.launch {
            localState.update { it.copy(isSaving = true) }
            try {
                if (snapshot.conflictMode == ImportConflictMode.REPLACE &&
                    snapshot.existingSlots.isNotEmpty()
                ) {
                    for (slot in snapshot.existingSlots) {
                        attendanceRepository.deleteScheduleSlot(slot.id)
                    }
                }

                val subjectNameToId = mutableMapOf<String, String>()
                for (sub in snapshot.existingSubjects) {
                    subjectNameToId[sub.name.trim().lowercase()] = sub.id
                }

                for (parsed in snapshot.parsedSlots) {
                    val cleanName = parsed.subjectName.trim()
                    if (cleanName.isEmpty()) continue
                    val key = cleanName.lowercase()
                    if (!subjectNameToId.containsKey(key)) {
                        when (
                            val created = attendanceRepository.addSubject(
                                name = cleanName,
                                professor = parsed.professor.trim(),
                                hasPractical = parsed.slotType == "practical",
                            )
                        ) {
                            is AppResult.Success -> subjectNameToId[key] = created.data.id
                            is AppResult.Error -> throw IllegalStateException(created.message)
                        }
                    }
                }

                for (parsed in snapshot.parsedSlots) {
                    val key = parsed.subjectName.trim().lowercase()
                    val subjectId = subjectNameToId[key] ?: continue
                    val result = attendanceRepository.addScheduleSlot(
                        subjectId = subjectId,
                        dayOfWeek = parsed.dayOfWeek.coerceIn(0, 6),
                        time = parsed.startTime,
                        endTime = parsed.endTime,
                        slotType = parsed.slotType,
                        room = parsed.room,
                    )
                    if (result is AppResult.Error) {
                        throw IllegalStateException(result.message)
                    }
                }

                _events.send(
                    UiEvent.ShowMessage("Timetable imported successfully!", isSuccess = true),
                )
                _completed.send(Unit)
            } catch (t: Throwable) {
                localState.update { it.copy(isSaving = false) }
                _events.send(UiEvent.ShowMessage("Error importing: ${t.message}"))
            }
        }
    }
}
