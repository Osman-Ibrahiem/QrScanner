package com.osman.home_ui.components

import android.content.ClipData
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.osman.home_ui.model.QrCode
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsBottomSheet(
    code: QrCode = QrCode.Text("Test"),
    onDismiss: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        sheetState.expand()
    }

    BasicBottomSheet(
        sheetState = sheetState,
        showDragHandle = true,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Title(code = code)

            Content(code = code)

            Spacer(modifier = Modifier.height(8.dp))

            Buttons(code = code, onDismiss = onDismiss)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    ),
    onDismiss: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
    ),
    containerColor: Color = Color(0xFFF3F3F3),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    showDragHandle: Boolean = true,
    limitContentHeight: Boolean = false,
    maxHeightFraction: Float = 0.75f,
    content: @Composable () -> Unit,
) {
    ModalBottomSheet(
        modifier = modifier,
        shape = shape,
        sheetState = sheetState,
        containerColor = containerColor,
        onDismissRequest = { onDismiss?.invoke() },
        dragHandle = if (showDragHandle) {
            {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(0.36f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFC4C4C4))

                )
            }
        } else null,
    ) {
        Box(
            modifier = Modifier
                .background(containerColor, shape)
                .then(
                    if (limitContentHeight) Modifier.fillMaxHeight(maxHeightFraction)
                    else Modifier
                )
                .padding(contentPadding)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
fun Title(
    modifier: Modifier = Modifier,
    code: QrCode = QrCode.Text("Test"),
) {
    Text(
        modifier = modifier.fillMaxWidth(),
        text = getTitleText(code),
        style = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
        )
    )
}

fun getTitleText(code: QrCode): String {
    return when (code) {
        is QrCode.Email -> "Email"
        is QrCode.Phone -> "Phone"
        is QrCode.Text -> "Result"
        is QrCode.Url -> "Url"
        is QrCode.Wifi -> "WiFi"
    }
}

@Composable
fun Content(
    modifier: Modifier = Modifier,
    code: QrCode = QrCode.Text("Test"),
) {
    Text(
        modifier = modifier.fillMaxWidth(),
        text = when (code) {
            is QrCode.Email -> buildEmailContent(code)
            is QrCode.Phone -> code.number ?: code.text ?: ""
            is QrCode.Text -> code.text
            is QrCode.Url -> code.url ?: code.text ?: ""
            is QrCode.Wifi -> buildWifiContent(code)
        },
        style = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
        )
    )
}

fun buildEmailContent(code: QrCode.Email): String {
    val texts = mutableListOf<String>()
    if (!code.address.isNullOrEmpty())
        texts.add("To: ${code.address}")
    if (!code.subject.isNullOrEmpty())
        texts.add("Subject: ${code.subject}")
    if (!code.body.isNullOrEmpty())
        texts.add("Body: ${code.body}")
    return texts.joinToString("\n")
}

fun buildWifiContent(code: QrCode.Wifi): String {
    val texts = mutableListOf<String>()
    if (!code.ssid.isNullOrEmpty())
        texts.add("SSID: ${code.ssid}")
    if (!code.password.isNullOrEmpty())
        texts.add("Password: ${code.password}")
    return texts.joinToString("\n")
}

@Composable
fun Buttons(
    modifier: Modifier = Modifier,
    code: QrCode = QrCode.Text("Test"),
    onDismiss: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val context = LocalContext.current
        val textToCopy = when (code) {
            is QrCode.Email -> code.address
            is QrCode.Phone -> code.number ?: code.text
            is QrCode.Text -> code.text
            is QrCode.Url -> code.url ?: code.text
            is QrCode.Wifi -> code.password
        }
        if (!textToCopy.isNullOrEmpty()) {
            val clipboard = LocalClipboard.current
            val scope = rememberCoroutineScope()
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val clipData = ClipData.newPlainText(getTitleText(code), textToCopy)
                    val clipEntry = ClipEntry(clipData)
                    scope.launch {
                        clipboard.setClipEntry(clipEntry)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC7203),
                    contentColor = Color.White
                )
            ) {
                Text("Copy")
            }
        }

        if (code is QrCode.Url && !code.url.isNullOrEmpty()) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val browserIntent = Intent(Intent.ACTION_VIEW, code.url.toUri())
                    context.startActivity(browserIntent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC7203),
                    contentColor = Color.White
                )
            ) {
                Text("Browse")
            }
        }

        if (code is QrCode.Phone && !code.number.isNullOrEmpty()) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val callIntent = Intent(Intent.ACTION_DIAL, "tel:${code.number}".toUri())
                    context.startActivity(callIntent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC7203),
                    contentColor = Color.White
                )
            ) {
                Text("Call")
            }
        }

        if (code is QrCode.Email) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        if (!code.address.isNullOrEmpty())
                            data = "mailto:${code.address}".toUri()
                        putExtra(Intent.EXTRA_SUBJECT, code.subject)
                        putExtra(Intent.EXTRA_TEXT, code.body)
                    }
                    context.startActivity(emailIntent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC7203),
                    contentColor = Color.White
                )
            ) {
                Text("Email")
            }
        }

        if (!textToCopy.isNullOrEmpty()) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, textToCopy)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, getTitleText(code))
                    context.startActivity(shareIntent)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEC7203),
                    contentColor = Color.White
                )
            ) {
                Text("Share")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun DetailsBottomSheetPreview() {
    DetailsBottomSheet()
}