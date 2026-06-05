package dev.alsatianconsulting.traphouse.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.alsatianconsulting.traphouse.data.SessionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class AppScreen {
    LAUNCH,
    REFERENCE_CAPTURE,
    ALIGNMENT,
    COMPARISON
}

data class TrapHouseUiState(
    val currentScreen: AppScreen = AppScreen.LAUNCH,
    val referenceImageUri: Uri? = null,
    val comparisonImageUri: Uri? = null,
    val saveReferenceToPhotos: Boolean = false,
    val overlayOpacity: Float = 0.4f,
    val showBeforeImage: Boolean = true,
    val blinkModeEnabled: Boolean = false,
    val useFrontCamera: Boolean = false,
)

class TrapHouseViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionRepo = SessionRepository(application)

    private val _uiState = MutableStateFlow(TrapHouseUiState())
    val uiState: StateFlow<TrapHouseUiState> = _uiState.asStateFlow()

    fun setSaveReferenceToPhotos(enabled: Boolean) {
        _uiState.update { it.copy(saveReferenceToPhotos = enabled) }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun setReferenceImage(uri: Uri) {
        _uiState.update {
            it.copy(
                referenceImageUri = uri,
                comparisonImageUri = null,
                currentScreen = AppScreen.ALIGNMENT
            )
        }
    }

    fun setComparisonImage(uri: Uri) {
        _uiState.update {
            it.copy(
                comparisonImageUri = uri,
                currentScreen = AppScreen.COMPARISON
            )
        }
    }

    fun setOverlayOpacity(opacity: Float) {
        _uiState.update { it.copy(overlayOpacity = opacity) }
    }

    fun toggleShowImage() {
        _uiState.update { it.copy(showBeforeImage = !it.showBeforeImage) }
    }

    fun setShowBeforeImage(show: Boolean) {
        _uiState.update { it.copy(showBeforeImage = show) }
    }

    fun toggleBlinkMode() {
        _uiState.update { it.copy(blinkModeEnabled = !it.blinkModeEnabled) }
    }

    fun toggleCamera() {
        _uiState.update { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun retakeReference() {
        _uiState.update {
            it.copy(
                referenceImageUri = null,
                comparisonImageUri = null,
                currentScreen = AppScreen.REFERENCE_CAPTURE
            )
        }
    }

    fun retakeComparison() {
        _uiState.update {
            it.copy(
                comparisonImageUri = null,
                currentScreen = AppScreen.ALIGNMENT
            )
        }
    }

    // Copies a gallery/content URI into the session directory, then sets the reference.
    // Runs on IO; safe to call from any thread.
    fun loadReferenceFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val sessionFile = sessionRepo.copyUriToSessionFile(uri, "reference")
            val fileUri = sessionFile?.let { Uri.fromFile(it) } ?: uri
            setReferenceImage(fileUri)
        }
    }

    // Confirms a freshly-captured reference file: optionally saves to the gallery,
    // then advances to Alignment. Runs on IO so the gallery write doesn't block the UI.
    fun confirmReferencePhoto(file: File) {
        if (_uiState.value.saveReferenceToPhotos) {
            viewModelScope.launch(Dispatchers.IO) {
                sessionRepo.saveToGallery(
                    file,
                    "TrapHouse_Reference_${System.currentTimeMillis()}.jpg"
                )
            }
        }
        setReferenceImage(Uri.fromFile(file))
    }

    // Clears session files in the background before resetting state.
    fun startNewSession() {
        viewModelScope.launch(Dispatchers.IO) { sessionRepo.clearSession() }
        _uiState.update { state ->
            TrapHouseUiState(saveReferenceToPhotos = state.saveReferenceToPhotos)
        }
    }
}
