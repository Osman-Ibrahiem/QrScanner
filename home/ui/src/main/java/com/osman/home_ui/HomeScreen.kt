package com.osman.home_ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.osman.home_ui.components.HomeContent

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onEvent: (HomeEvent) -> Unit,
    state: HomeUIState,
    oneTimeAction: HomeOneTimeAction?,
) {
    oneTimeAction?.let { action ->
        HandelHomeActions(
            action = action,
        )
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    onEvent(HomeEvent.CheckCameraPermission)
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    HomeContent(
        modifier = Modifier,
        state = state,
        onEvent = onEvent,
    )
}

@Composable
fun HandelHomeActions(
    action: HomeOneTimeAction,
) {
    LaunchedEffect(action) {
    }
}