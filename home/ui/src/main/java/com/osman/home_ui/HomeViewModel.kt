package com.osman.home_ui

import androidx.lifecycle.viewModelScope
import com.osman.home_ui.model.QrCode
import com.osman.core_ui.bases.BaseViewModel
import com.osman.home_domain.use_case.HasCameraPermissionUseCase
import com.osman.home_ui.utils.Constants.SCANNING_TIME_OUT
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val hasCameraPermissionUseCase: HasCameraPermissionUseCase,
) : BaseViewModel<HomeUIState, HomeEvent, HomeOneTimeAction>() {

    private var timeoutJob: Job? = null

    override fun createInitialState(): HomeUIState = HomeUIState.Idle

    override fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.CheckCameraPermission -> checkCameraPermission()
            is HomeEvent.StartScanning -> startScanning()
            is HomeEvent.QrDetected -> onQrDetected(event.code)
            is HomeEvent.QrError -> onInvalidQrCode()
            is HomeEvent.OnDismissMessageDialog -> onDismissMessageDialog()
        }
    }

    private fun checkCameraPermission() {
        if (hasCameraPermissionUseCase()) {
            sendEvent(HomeEvent.StartScanning)
        } else {
            setState { HomeUIState.NeedPermission }
        }
    }

    private fun startScanning() {
        setState { HomeUIState.Scanning() }

        timeoutJob?.cancel()
        timeoutJob = viewModelScope.launch {
            delay(SCANNING_TIME_OUT)
            if (currentState is HomeUIState.Scanning && (currentState as HomeUIState.Scanning).code == null) {
                onTimeOutScanning()
            }
        }
    }

    private fun onTimeOutScanning() {
        setState { HomeUIState.TimeOut }
    }

    private fun onQrDetected(code: QrCode) {
        timeoutJob?.cancel()
        setState { HomeUIState.Scanning(code = code) }
    }

    private fun onInvalidQrCode() {
        sendEvent(HomeEvent.StartScanning)
    }

    private fun onDismissMessageDialog() {
        sendEvent(HomeEvent.StartScanning)
    }
}