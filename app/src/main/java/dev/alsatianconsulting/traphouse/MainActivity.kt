package dev.alsatianconsulting.traphouse

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import dev.alsatianconsulting.traphouse.ui.screens.AlignmentScreen
import dev.alsatianconsulting.traphouse.ui.screens.ComparisonScreen
import dev.alsatianconsulting.traphouse.ui.screens.LaunchScreen
import dev.alsatianconsulting.traphouse.ui.screens.ReferenceCaptureScreen
import dev.alsatianconsulting.traphouse.ui.theme.TrapHouseTheme
import dev.alsatianconsulting.traphouse.viewmodel.AppScreen
import dev.alsatianconsulting.traphouse.viewmodel.TrapHouseViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TrapHouseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrapHouseTheme {
                TrapHouseApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun TrapHouseApp(viewModel: TrapHouseViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentScreen) {
                AppScreen.LAUNCH -> {
                    LaunchScreen(
                        saveReferenceToPhotos = uiState.saveReferenceToPhotos,
                        onSaveToggleChanged = viewModel::setSaveReferenceToPhotos,
                        onTakeReferencePhoto = {
                            if (hasCameraPermission) {
                                viewModel.navigateTo(AppScreen.REFERENCE_CAPTURE)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        onLoadReferencePhoto = { uri ->
                            viewModel.loadReferenceFromUri(uri)
                        }
                    )
                }

                AppScreen.REFERENCE_CAPTURE -> {
                    if (!hasCameraPermission) {
                        LaunchedEffect(Unit) {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                        CameraPermissionDeniedScreen(
                            onRequestPermission = {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        )
                    } else {
                        ReferenceCaptureScreen(
                            useFrontCamera = uiState.useFrontCamera,
                            onCameraFlip = viewModel::toggleCamera,
                            onPhotoConfirmed = { file ->
                                viewModel.confirmReferencePhoto(file)
                            },
                            onBack = { viewModel.navigateTo(AppScreen.LAUNCH) }
                        )
                    }
                }

                AppScreen.ALIGNMENT -> {
                    val refUri = uiState.referenceImageUri
                    if (refUri == null) {
                        viewModel.navigateTo(AppScreen.LAUNCH)
                    } else {
                        if (!hasCameraPermission) {
                            LaunchedEffect(Unit) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                            CameraPermissionDeniedScreen(
                                onRequestPermission = {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            )
                        } else {
                            AlignmentScreen(
                                referenceUri = refUri,
                                overlayOpacity = uiState.overlayOpacity,
                                useFrontCamera = uiState.useFrontCamera,
                                onOpacityChanged = viewModel::setOverlayOpacity,
                                onCameraFlip = viewModel::toggleCamera,
                                onComparisonCaptured = { file ->
                                    viewModel.setComparisonImage(
                                        android.net.Uri.fromFile(file)
                                    )
                                },
                                onRetakeReference = viewModel::retakeReference,
                                onChangeReference = { viewModel.navigateTo(AppScreen.LAUNCH) },
                            )
                        }
                    }
                }

                AppScreen.COMPARISON -> {
                    val refUri = uiState.referenceImageUri
                    val compUri = uiState.comparisonImageUri
                    if (refUri == null || compUri == null) {
                        viewModel.navigateTo(AppScreen.LAUNCH)
                    } else {
                        ComparisonScreen(
                            referenceUri = refUri,
                            comparisonUri = compUri,
                            showBeforeImage = uiState.showBeforeImage,
                            blinkModeEnabled = uiState.blinkModeEnabled,
                            onToggleImage = viewModel::toggleShowImage,
                            onSetShowBefore = viewModel::setShowBeforeImage,
                            onToggleBlink = viewModel::toggleBlinkMode,
                            onRetakeReference = viewModel::retakeReference,
                            onRetakeComparison = viewModel::retakeComparison,
                            onNewSession = viewModel::startNewSession,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionDeniedScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Camera permission required",
                color = MaterialTheme.colorScheme.onBackground,
            )
            Button(onClick = onRequestPermission) {
                Text("Grant permission")
            }
        }
    }
}
