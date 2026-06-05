package dev.alsatianconsulting.traphouse.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.exifinterface.media.ExifInterface
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.alpha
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
fun AlignmentScreen(
    referenceUri: Uri,
    overlayOpacity: Float,
    useFrontCamera: Boolean,
    onOpacityChanged: (Float) -> Unit,
    onCameraFlip: () -> Unit,
    onComparisonCaptured: (File) -> Unit,
    onRetakeReference: () -> Unit,
    onChangeReference: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sessionRepo = remember { SessionRepository(context) }

    var isCapturing by remember { mutableStateOf(false) }
    var cameraHelper by remember { mutableStateOf<CameraHelper?>(null) }

    val cameraSelector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
                         else CameraSelector.DEFAULT_BACK_CAMERA

    LaunchedEffect(useFrontCamera, cameraHelper) {
        cameraHelper?.startCamera(cameraSelector)
    }

    val referenceBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, referenceUri) {
        value = loadBitmapFromUri(context, referenceUri)
    }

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

        referenceBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Reference overlay",
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(overlayOpacity),
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Overlay",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Slider(
                    value = overlayOpacity,
                    onValueChange = onOpacityChanged,
                    valueRange = 0.1f..0.9f,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCameraFlip) {
                    Icon(
                        imageVector = Icons.Filled.FlipCameraAndroid,
                        contentDescription = "Flip camera",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isCapturing) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(80.dp)
                )
            } else {
                ShutterButton(
                    onClick = {
                        val helper = cameraHelper ?: return@ShutterButton
                        isCapturing = true
                        val outputFile = sessionRepo.createImageFile("comparison")
                        helper.capturePhoto(
                            outputFile = outputFile,
                            executor = ContextCompat.getMainExecutor(context),
                            onSuccess = { file ->
                                isCapturing = false
                                onComparisonCaptured(file)
                            },
                            onError = { isCapturing = false }
                        )
                    }
                )
            }

            Text(
                text = "Capture Comparison",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 48.dp),
        ) {
            IconButton(onClick = onRetakeReference) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Retake reference",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Re-take\nReference",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 48.dp),
        ) {
            Text(
                text = "Change\nReference",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            IconButton(onClick = onChangeReference) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Change reference",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

fun loadBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 2048): Bitmap? {
    val raw = loadDownsampled(context, uri, maxDimension) ?: return null
    return applyExifRotation(context, uri, raw)
}

private fun loadDownsampled(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    decodeToBounds(context, uri, boundsOpts)

    val sampleSize = computeSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDimension)
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }

    return try {
        if (uri.scheme == "file") {
            BitmapFactory.decodeFile(uri.path, decodeOpts)
        } else {
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        }
    } catch (_: Exception) {
        null
    }
}

private fun decodeToBounds(context: Context, uri: Uri, opts: BitmapFactory.Options) {
    try {
        if (uri.scheme == "file") BitmapFactory.decodeFile(uri.path, opts)
        else context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    } catch (_: Exception) {}
}

private fun computeSampleSize(width: Int, height: Int, maxDimension: Int): Int {
    if (width <= 0 || height <= 0) return 1
    var size = 1
    while (maxOf(width, height) / size > maxDimension) size *= 2
    return size
}

private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
    val orientation = try {
        if (uri.scheme == "file") {
            uri.path?.let { ExifInterface(it) }
        } else {
            context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) }
        }?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
        else -> return bitmap
    }

    return try {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            .also { rotated -> if (rotated !== bitmap) bitmap.recycle() }
    } catch (_: Exception) {
        bitmap
    }
}
