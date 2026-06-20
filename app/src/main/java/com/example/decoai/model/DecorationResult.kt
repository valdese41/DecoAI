package com.example.decoai.model

import android.net.Uri

data class DecorationResult(
    val id: String,
    val imageUri: Uri?,
    val generatedImageUrl: String?,
    val styleName: String,
    val customPrompt: String?,
    val resultText: String,
    val date: String,
    val isFavorite: Boolean = false
)