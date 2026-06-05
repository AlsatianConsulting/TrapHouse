package dev.alsatianconsulting.traphouse.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionRepository(private val context: Context) {

    companion object {
        private const val TAG = "SessionRepository"
    }

    private val sessionDir: File
        get() = File(context.filesDir, "session").also { it.mkdirs() }

    fun createImageFile(prefix: String): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        return File(sessionDir, "${prefix}_$timestamp.jpg")
    }

    fun saveToGallery(sourceFile: File, displayName: String): Uri? {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TrapHouse")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return null

        return try {
            resolver.openOutputStream(uri)?.use { output ->
                sourceFile.inputStream().use { input -> input.copyTo(output) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            uri
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save ${sourceFile.name} to gallery", e)
            resolver.delete(uri, null, null)
            null
        }
    }

    fun saveComparisonSet(referenceFile: File, comparisonFile: File): Boolean {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val refSaved = saveToGallery(referenceFile, "TrapHouse_Before_$timestamp.jpg") != null
        val compSaved = saveToGallery(comparisonFile, "TrapHouse_After_$timestamp.jpg") != null
        return refSaved && compSaved
    }

    fun copyUriToSessionFile(uri: Uri, prefix: String): File? {
        return try {
            val outputFile = createImageFile(prefix)
            context.contentResolver.openInputStream(uri)?.use { input ->
                outputFile.outputStream().use { output -> input.copyTo(output) }
            }
            outputFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to copy uri to session file", e)
            null
        }
    }

    fun clearSession() {
        sessionDir.listFiles()?.forEach { file ->
            if (!file.delete()) Log.w(TAG, "Failed to delete session file: ${file.name}")
        }
    }
}
