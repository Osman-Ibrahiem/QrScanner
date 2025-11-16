package com.osman.home_ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun QrBoxOverlay(
    modifier: Modifier = Modifier,
    boxSize: Dp = 220.dp,
    boxBorderColor: Color = Color(0xFFED7101),
    boxBorderSize: Dp = 3.dp,
) {
    Box(
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val rectSize = boxSize.toPx()
            val left = (canvasWidth - rectSize) / 2f
            val top = (canvasHeight - rectSize) / 2f
            val right = left + rectSize
            val bottom = top + rectSize

            // Dark overlay on the sides (four rectangles around the center box)
            val overlayColor = Color.Black.copy(alpha = 0.6f)

            // Top
            drawRect(
                color = overlayColor,
                topLeft = Offset(0f, 0f),
                size = Size(size.width, top)
            )
            // Bottom
            drawRect(
                color = overlayColor,
                topLeft = Offset(0f, bottom),
                size = Size(size.width, size.height - bottom)
            )
            // Left
            drawRect(
                color = overlayColor,
                topLeft = Offset(0f, top),
                size = Size(left, rectSize)
            )
            // Right
            drawRect(
                color = overlayColor,
                topLeft = Offset(right, top),
                size = Size(size.width - right, rectSize)
            )

            // Border around the clear center box
            drawRect(
                color = boxBorderColor,
                topLeft = Offset(left, top),
                size = Size(rectSize, rectSize),
                style = Stroke(width = boxBorderSize.toPx())
            )
        }

    }
}