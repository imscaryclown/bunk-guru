package com.bunkguru.app.core.common

/**
 * One-shot UI feedback events emitted over ViewModel Channels (replacing silent `catch (_) {}`).
 */
sealed interface UiEvent {
    data class ShowMessage(
        val message: String,
        val isSuccess: Boolean = false,
        val retryAction: (() -> Unit)? = null,
    ) : UiEvent
}
