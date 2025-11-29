package com.osman.home_ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.osman.core_ui.utils.hasPermission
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

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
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