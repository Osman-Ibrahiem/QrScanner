package com.osman.home_ui

import androidx.compose.runtime.Immutable
import com.osman.core_ui.bases.Event
import com.osman.core_ui.bases.OneTimeAction
import com.osman.core_ui.bases.UIState
import com.osman.home_ui.model.QrCode

@Immutable
sealed interface HomeUIState : UIState {
    data object Idle : HomeUIState
    data object NeedPermission : HomeUIState
    data class Scanning(val code: QrCode? = null) : HomeUIState
    data object TimeOut : HomeUIState
}

sealed interface HomeEvent : Event {
    object CheckCameraPermission : HomeEvent
    object StartScanning : HomeEvent
    data class QrDetected(val code: QrCode) : HomeEvent
    data object QrError : HomeEvent
    object OnDismissMessageDialog : HomeEvent
}

sealed interface HomeOneTimeAction : OneTimeAction