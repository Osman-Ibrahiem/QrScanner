package com.osman.home_ui.components

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.osman.home_ui.R
import com.osman.home_ui.model.QrCode
import com.osman.home_ui.utils.QrCodeAnalyzer
import androidx.compose.ui.tooling.preview.Preview as ComposePreview

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    scannerBoxSize: Dp = 220.dp,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    onCodeDetected: (QrCode) -> Unit = {},
    onCodeError: () -> Unit = {}
) {
    val isInPreview = LocalInspectionMode.current
    if (isInPreview) {
        StaticCameraPreview(modifier, scannerBoxSize)
    } else {
        BasicCameraPreview(modifier, scannerBoxSize, lifecycleOwner, onCodeDetected, onCodeError)
    }
}

@Composable
fun BasicCameraPreview(
    modifier: Modifier = Modifier,
    scannerBoxSize: Dp = 220.dp,
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    onCodeDetected: (QrCode) -> Unit = {},
    onCodeError: () -> Unit = {}
) {
    AndroidView(
        modifier = modifier.clipToBounds(),
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }


            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val resolutionSelector = ResolutionSelector.Builder()
                    .setAspectRatioStrategy(
                        AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
                    )
                    .build()
                val preview = Preview.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .build()
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                val cameraExecutor = ContextCompat.getMainExecutor(ctx)

                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(
                    cameraExecutor,
                    QrCodeAnalyzer(
                        previewView = previewView,
                        scannerBoxSize = scannerBoxSize.value * ctx.resources.displayMetrics.density,
                        onDetected = onCodeDetected,
                        onError = onCodeError,
                    )
                )

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        analysis
                    )
                    preview.surfaceProvider = previewView.surfaceProvider
                } catch (_: Exception) {
                    onCodeError()
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

@Composable
fun StaticCameraPreview(
    modifier: Modifier = Modifier,
    scannerBoxSize: Dp = 220.dp,
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF58529),
                        Color(0xFFDD2A7B),
                        Color(0xFF8134AF),
                        Color(0xFF515BD4),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1500f, 1500f)
                ),
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            modifier = Modifier
                .size(scannerBoxSize)
                .padding(5.dp),
            painter = painterResource(id = R.drawable.ic_qr_scanner_play_store),
            contentDescription = null,
        )
    }
}


@ComposePreview(showBackground = true)
@Composable
fun CameraPreviewPreview() {
    CameraPreview(modifier = Modifier.fillMaxSize())
}