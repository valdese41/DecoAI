package com.example.decoai.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.decoai.model.DecorationResult
import com.example.decoai.model.DecorationStyle
import com.example.decoai.model.RoomType
import com.example.decoai.network.OpenAIService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainViewModel : ViewModel() {

    var capturedImage by mutableStateOf<Bitmap?>(null)
        private set

    var selectedImageUri by mutableStateOf<Uri?>(null)
        private set

    var generatedBitmap by mutableStateOf<Bitmap?>(null)
        private set

    // URI FINAL GUARDADA EN GALERÍA
    var generatedImageUri by mutableStateOf<Uri?>(null)
        private set

    var aiResponse by mutableStateOf("")
        private set

    var selectedStyle by mutableStateOf<DecorationStyle?>(null)
        private set

    var selectedRoomType by mutableStateOf<RoomType?>(null)
        private set

    var customPrompt by mutableStateOf("")
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var processingMessage by mutableStateOf("")
        private set

    var tempPhotoUri: Uri? = null

    // =========================
    // HISTORIAL
    // =========================

    var historyResults by mutableStateOf<List<DecorationResult>>(emptyList())
        private set

    val favoriteResults: List<DecorationResult>
        get() = historyResults.filter { it.isFavorite }

    val totalStylesTried: Int
        get() = historyResults
            .map { it.styleName }
            .distinct()
            .size

    private var currentResultId: String? = null

    // =========================
    // IMAGEN
    // =========================

    fun onImageCaptured(success: Boolean) {

        if (success && tempPhotoUri != null) {

            selectedImageUri = tempPhotoUri

            clearGeneration()
        }
    }

    fun onImageSelected(uri: Uri?) {

        selectedImageUri = uri

        if (uri != null) {

            clearGeneration()
        }
    }

    private fun clearGeneration() {

        capturedImage = null

        generatedBitmap = null

        generatedImageUri = null

        aiResponse = ""
    }

    // =========================
    // ESTILO
    // =========================

    fun selectStyle(style: DecorationStyle) {

        selectedStyle = style
    }

    fun selectRoomType(roomType: RoomType) {

        selectedRoomType = roomType
    }

    fun updateCustomPrompt(text: String) {

        customPrompt = text
    }

    // =========================
    // PROCESAMIENTO IA
    // =========================

    fun startProcessing(
        context: Context,
        onComplete: () -> Unit
    ) {

        viewModelScope.launch {

            try {

                isProcessing = true

                generatedBitmap = null

                generatedImageUri = null

                val messages = listOf(
                    "Subiendo imagen...",
                    "Analizando habitación...",
                    "Detectando muebles...",
                    "Aplicando estilo ${selectedStyle?.name ?: "Modern"}...",
                    "Generando nuevo diseño..."
                )

                for (message in messages) {

                    processingMessage = message

                    delay(1200)
                }

                val uri = selectedImageUri

                if (selectedRoomType == null) {

                    aiResponse =
                        "Debes seleccionar un tipo de habitación."

                    isProcessing = false

                    return@launch
                }

                if (selectedStyle == null) {

                    aiResponse =
                        "Debes seleccionar un estilo."

                    isProcessing = false

                    return@launch
                }

                if (uri == null) {

                    aiResponse =
                        "No se seleccionó ninguna imagen."

                    return@launch
                }

                val inputStream =
                    context.contentResolver
                        .openInputStream(uri)

                if (inputStream == null) {

                    aiResponse =
                        "No se pudo abrir la imagen."

                    return@launch
                }

                val tempFile = File.createTempFile(
                    "room_image",
                    ".jpg",
                    context.cacheDir
                )

                tempFile.outputStream().use { output ->

                    inputStream.copyTo(output)
                }

                inputStream.close()

                // OPENAI
                val generatedImage =
                    OpenAIService.generateRoomDesign(

                        imageFile = tempFile,

                        style =
                            selectedStyle?.name ?: "Modern",

                        roomType =
                            selectedRoomType?.name ?: "Room"
                    )

                generatedBitmap = generatedImage

                aiResponse =
                    if (generatedImage != null) {

                        "Diseño generado correctamente."

                    } else {

                        "No fue posible generar la imagen."
                    }

                // GUARDAR EN GALERÍA
                if (generatedImage != null) {

                    generatedImageUri =
                        saveGeneratedImageToGallery(
                            context,
                            generatedImage
                        )

                    addCurrentResultToHistory()

                    onComplete()
                }

            } catch (e: Exception) {

                e.printStackTrace()

                aiResponse =
                    "Error al generar el diseño."

            } finally {

                isProcessing = false
            }
        }
    }

    // =========================
    // HISTORIAL
    // =========================

    private fun addCurrentResultToHistory() {

        val id = UUID.randomUUID().toString()

        val date =
            SimpleDateFormat(
                "dd MMM yyyy · hh:mm a",
                Locale.getDefault()
            ).format(Date())

        val newResult = DecorationResult(

            id = id,

            imageUri =
                generatedImageUri,

            generatedImageUrl =
                generatedImageUri?.toString(),

            styleName =
                selectedStyle?.name ?: "Personalizado",

            customPrompt =
                if (customPrompt.isNotBlank()) {

                    customPrompt

                } else {

                    null
                },

            resultText = aiResponse,

            date = date,

            isFavorite = false
        )

        historyResults =
            listOf(newResult) + historyResults

        currentResultId = id
    }

    fun toggleFavorite(resultId: String) {

        historyResults = historyResults.map {

            if (it.id == resultId) {

                it.copy(
                    isFavorite = !it.isFavorite
                )

            } else {

                it
            }
        }
    }

    fun deleteHistoryItem(resultId: String) {

        historyResults =
            historyResults.filter {

                it.id != resultId
            }
    }

    fun getCurrentResult(): DecorationResult? {

        return historyResults.find {

            it.id == currentResultId
        }
    }

    // =========================
    // RESET
    // =========================

    fun resetFlow() {

        capturedImage = null

        selectedImageUri = null

        generatedBitmap = null

        generatedImageUri = null

        aiResponse = ""

        selectedStyle = null

        selectedRoomType = null

        customPrompt = ""

        isProcessing = false

        processingMessage = ""

        currentResultId = null
    }

    // =========================
    // CAMERA URI
    // =========================

    fun createPhotoUri(
        context: Context
    ): Uri? {

        val timeStamp =
            SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
            ).format(Date())

        val storageDir =
            context.getExternalFilesDir(
                Environment.DIRECTORY_PICTURES
            )

        val file = File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )

        tempPhotoUri =
            FileProvider.getUriForFile(
                context,
                "com.example.decoai.fileprovider",
                file
            )

        return tempPhotoUri
    }

    // =========================
    // GUARDAR EN GALERÍA
    // =========================

    fun saveGeneratedImageToGallery(
        context: Context,
        bitmap: Bitmap
    ): Uri? {

        return try {

            val filename =
                "DecoAI_${System.currentTimeMillis()}.png"

            val values = ContentValues().apply {

                put(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    filename
                )

                put(
                    MediaStore.Images.Media.MIME_TYPE,
                    "image/png"
                )

                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/DecoAI"
                )
            }

            val uri =
                context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values
                )

            uri?.let {

                val outputStream: OutputStream? =
                    context.contentResolver
                        .openOutputStream(it)

                outputStream?.use { stream ->

                    bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        stream
                    )

                    stream.flush()
                }
            }

            uri

        } catch (e: Exception) {

            e.printStackTrace()

            null
        }
    }
}

//generatedBitmap