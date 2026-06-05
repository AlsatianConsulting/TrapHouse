package dev.alsatianconsulting.traphouse.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import dev.alsatianconsulting.traphouse.camera.CameraHelper
import dev.alsatianconsulting.traphouse.data.SessionRepository
import java.io.File

@Composable
fun ReferenceCaptureScreen(
    useFrontCamera: Boolean,
    onCameraFlip: () -> Unit,
    onPhotoConfirmed: (File) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sessionRepo = remember { SessionRepository(context) }

    var capturedFile by remember { mutableStateOf<File?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraHelper by remember { mutableStateOf<CameraHelper?>(null) }

    val cameraSelector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                         else CameraSelector.DEFAULT_BACK_CAMERA

    LaunchedEffect(useFrontCamera, cameraHelper) {
        cameraHelper?.startCamera(cameraSelector)
    }

    val captured = capturedFile
    if (captured != null) {
        PhotoConfirmScreen(
            photoFile = captured,
            onUse = { onPhotoConfirmed(captured) },
            onRetake = {
                captured.delete()
                capturedFile = null
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).also { pv ->
                        pv.scaleType = PreviewView.ScaleType.FILL_CENTER
                        val helper = CameraHelper(lifecycleOwner, pv)
                        cameraHelper = helper
                        helper.startCamera(cameraSelector)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                )
            }

            Text(
                text = "Take Reference Photo",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 20.dp)
            )

            IconButton(
                onClick = onCameraFlip,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FlipCameraAndroid,
                    contentDescription = "Flip camera",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 56.dp)
            ) {
                if (isCapturing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(72.dp))
                } else {
                    ShutterButton(
                        onClick = {
                            val helper = cameraHelper ?: return@ShutterButton
                            isCapturing = true
                            val outputFile = sessionRepo.createImageFile("reference")
                            helper.capturePhoto(
                                outputFile = outputFile,
                                executor = ContextCompat.getMainExecutor(context),
                                onSuccess = { file ->
                                    capturedFile = file
                                    isCapturing = false
                                },
                                onError = { isCapturing = false }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoConfirmScreen(
    photoFile: File,
    onUse: () -> Unit,
    onRetake: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap: Bitmap? by produceState<Bitmap?>(initialValue = null, photoFile) {
        value = loadBitmapFromUri(context, Uri.fromFile(photoFile))
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Captured reference photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 48.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            OutlinedButton(onClick = onRetake) {
                Text("Retake")
            }
            Button(onClick = onUse) {
                Text("Use Photo")
            }
        }
    }
}

@Composable
fun ShutterButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .border(4.dp, Color.White, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
