package com.osman.home_ui.utils

import android.graphics.Rect
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.osman.home_ui.model.QrCode
import com.osman.home_ui.utils.Constants.QR_ANALYZER_DEBOUNCE

@OptIn(ExperimentalGetImage::class)
class QrCodeAnalyzer(
    private val previewView: PreviewView,
    private val scannerBoxSize: Float,
    private val onDetected: (QrCode) -> Unit,
    private val onError: () -> Unit,
) : ImageAnalysis.Analyzer {

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    private var lastDetectedAt = 0L
    private var isProcessing = false

    override fun analyze(imageProxy: ImageProxy) {
        if (isProcessing) {
            imageProxy.close()
            return
        }

        isProcessing = true
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val scaleX = image.width.toFloat() / previewView.width.toFloat()
                    val scaleY = image.height.toFloat() / previewView.height.toFloat()

                    val boxWidth = scannerBoxSize * scaleX
                    val boxHeight = scannerBoxSize * scaleY

                    val centerBox = Rect(
                        (image.width / 2 - boxWidth / 2).toInt(),
                        (image.height / 2 - boxHeight / 2).toInt(),
                        (image.width / 2 + boxWidth / 2).toInt(),
                        (image.height / 2 + boxHeight / 2).toInt()
                    )

                    val barcode = barcodes.find { barcode ->
                        val box = barcode.boundingBox
                        box != null && Rect.intersects(centerBox, box)
                    }

                    if (barcode != null) {
                        val now = System.currentTimeMillis()
                        if (now - lastDetectedAt > QR_ANALYZER_DEBOUNCE) {
                            lastDetectedAt = now
                            checkQrCode(barcode)
                        }
                    }
                }
                .addOnFailureListener { onError() }
                .addOnCompleteListener {
                    isProcessing = false
                    imageProxy.close()
                }
        } else {
            isProcessing = false
            imageProxy.close()
        }
    }

    private fun checkQrCode(barcode: Barcode) {
        val text = barcode.rawValue
        when (barcode.valueType) {
            Barcode.TYPE_URL -> {
                val url = barcode.url
                if (url != null)
                    onDetected(
                        QrCode.Url(
                            url = url.url,
                            title = url.title,
                            text = text,
                        )
                    )
                else onError()
            }

            Barcode.TYPE_TEXT -> {
                if (!text.isNullOrEmpty())
                    onDetected(
                        QrCode.Text(
                            text = text,
                        )
                    )
                else onError()
            }

            Barcode.TYPE_WIFI -> {
                val wifi = barcode.wifi
                if (wifi != null)
                    onDetected(
                        QrCode.Wifi(
                            ssid = wifi.ssid,
                            password = wifi.password,
                            encryptionType = wifi.encryptionType,
                            text = text,
                        )
                    )
                else onError()
            }

            Barcode.TYPE_EMAIL -> {
                val email = barcode.email
                if (email != null)
                    onDetected(
                        QrCode.Email(
                            type = email.type,
                            address = email.address,
                            subject = email.subject,
                            body = email.body,
                            text = text,
                        )
                    )
                else onError()
            }

            Barcode.TYPE_PHONE -> {
                val phone = barcode.phone
                if (phone != null)
                    onDetected(
                        QrCode.Phone(
                            number = phone.number,
                            type = phone.type,
                            text = text,
                        )
                    )
                else onError()
            }

            else -> {
                if (!text.isNullOrEmpty())
                    onDetected(
                        QrCode.Text(
                            text = text,
                        )
                    )
                else onError()
            }
        }
    }
}