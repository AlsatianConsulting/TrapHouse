package dev.alsatianconsulting.traphouse.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import dev.alsatianconsulting.traphouse.ui.theme.BrandError
import dev.alsatianconsulting.traphouse.ui.theme.EmberPressed
import dev.alsatianconsulting.traphouse.ui.theme.EmberPrimary
import dev.alsatianconsulting.traphouse.ui.theme.EmberSoft
import dev.alsatianconsulting.traphouse.ui.theme.WarmCream100
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.alsatianconsulting.traphouse.data.SessionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ComparisonScreen(
    referenceUri: Uri,
    comparisonUri: Uri,
    showBeforeImage: Boolean,
    blinkModeEnabled: Boolean,
    onToggleImage: () -> Unit,
    onSetShowBefore: (Boolean) -> Unit,
    onToggleBlink: () -> Unit,
    onRetakeReference: () -> Unit,
    onRetakeComparison: () -> Unit,
    onNewSession: () -> Unit,
) {
    val context = LocalContext.current
    val sessionRepo = remember { SessionRepository(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val referenceBitmap by produceState<android.graphics.Bitmap?>(null, referenceUri) {
        value = loadBitmapFromUri(context, referenceUri)
    }
    val comparisonBitmap by produceState<android.graphics.Bitmap?>(null, comparisonUri) {
        value = loadBitmapFromUri(context, comparisonUri)
    }

    LaunchedEffect(blinkModeEnabled) {
        if (blinkModeEnabled) {
            while (true) {
                delay(500)
                onToggleImage()
            }
        }
    }

    val activeBitmap = if (showBeforeImage) referenceBitmap else comparisonBitmap
    val label = if (showBeforeImage) "BEFORE" else "AFTER"
    val labelColor = if (showBeforeImage) EmberPrimary else EmberSoft

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(enabled = !blinkModeEnabled) { onToggleImage() }
    ) {
        activeBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(labelColor.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = Color.Black,
            )
        }

        if (!blinkModeEnabled) {
            Text(
                text = "Tap to toggle",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onSetShowBefore(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showBeforeImage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("Before", color = if (showBeforeImage) Color.Black else Color.White)
                }
                Button(
                    onClick = { onSetShowBefore(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!showBeforeImage) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("After", color = if (!showBeforeImage) Color.Black else Color.White)
                }
                Button(
                    onClick = onToggleBlink,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (blinkModeEnabled) BrandError
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text(if (blinkModeEnabled) "Stop" else "Blink")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRetakeReference,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("New Ref", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(
                    onClick = onRetakeComparison,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Retake", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedButton(
                    onClick = {
                        val refFile = if (referenceUri.scheme == "file")
                            referenceUri.path?.let { File(it) } else null
                        val compFile = if (comparisonUri.scheme == "file")
                            comparisonUri.path?.let { File(it) } else null

                        if (refFile != null && compFile != null) {
                            scope.launch {
                                val saved = sessionRepo.saveComparisonSet(refFile, compFile)
                                snackbarHostState.showSnackbar(
                                    if (saved) "Saved to Photos!" else "Save failed."
                                )
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Cannot save loaded reference.")
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Save", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Button(
                onClick = onNewSession,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmberPressed,
                    contentColor = WarmCream100,
                )
            ) {
                Text("New Comparison Set")
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp)
        )
    }
}
