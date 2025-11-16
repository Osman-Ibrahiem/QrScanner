package com.osman.home_ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osman.home_ui.HomeEvent
import com.osman.home_ui.HomeUIState

@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    state: HomeUIState = HomeUIState.Idle,
    onEvent: (HomeEvent) -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Black,
    ) { innerPadding ->
        when (state) {
            is HomeUIState.NeedPermission -> NeedPermissionUI(
                onEvent = onEvent,
            )

            is HomeUIState.TimeOut -> TimeOutUI(
                onEvent = onEvent,
            )

            is HomeUIState.Scanning -> ScanningUI(
                state = state,
                onEvent = onEvent,
                innerPadding = innerPadding,
            )

            else -> Unit
        }
    }
}

@Composable
fun NeedPermissionUI(
    modifier: Modifier = Modifier,
    onEvent: (HomeEvent) -> Unit = {},
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onEvent(HomeEvent.CheckCameraPermission)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(26.dp)
            .clickable {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            },
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.Center),
            text = "Camera Permission Needed, Tab to request",
            color = Color.White,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
fun TimeOutUI(
    modifier: Modifier = Modifier,
    onEvent: (HomeEvent) -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(26.dp)
            .clickable {
                onEvent(HomeEvent.StartScanning)
            },
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.Center),
            text = "No QR code was scanned. Tab to try again.",
            color = Color.White,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        )
    }
}

@Composable
fun ScanningUI(
    modifier: Modifier = Modifier,
    state: HomeUIState.Scanning = HomeUIState.Scanning(),
    onEvent: (HomeEvent) -> Unit = {},
    innerPadding: PaddingValues,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val scannerBoxSize: Dp = 220.dp

        if (state.code == null) {
            CameraPreview(
                modifier = Modifier
                    .matchParentSize()
                    .align(Alignment.Center),
                scannerBoxSize = scannerBoxSize,
                onCodeDetected = { code -> onEvent(HomeEvent.QrDetected(code)) },
                onCodeError = { onEvent(HomeEvent.QrError) }
            )
        }

        QrBoxOverlay(
            modifier = Modifier
                .matchParentSize(),
            boxSize = scannerBoxSize,
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .align(Alignment.Center)
                .padding(innerPadding),
        ) {

            Text(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(26.dp),
                text = "Scan the QR code to discover more",
                color = Color.White,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold)
            )

        }
    }


    if (state.code != null) {
        DetailsBottomSheet(state.code) {
            onEvent(HomeEvent.OnDismissMessageDialog)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HomeContentPreview() {
    HomeContent(state = HomeUIState.Scanning())
}

@Preview(showBackground = true)
@Composable
fun HomeContentIdlePreview() {
    HomeContent(state = HomeUIState.Idle)
}

@Preview(showBackground = true)
@Composable
fun HomeContentNeedPermissionPreview() {
    HomeContent(state = HomeUIState.NeedPermission)
}

@Preview(showBackground = true)
@Composable
fun HomeContentTimeOutPreview() {
    HomeContent(state = HomeUIState.TimeOut)
}