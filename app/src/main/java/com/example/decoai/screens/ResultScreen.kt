package com.example.decoai.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.decoai.ui.theme.DecoBlue
import com.example.decoai.ui.theme.DecoGreen
import com.example.decoai.ui.theme.NavyDark
import com.example.decoai.ui.theme.NavyLight
import com.example.decoai.ui.theme.TextGray

@Composable
fun ResultScreen(
    capturedImage: Bitmap?,
    selectedImageUri: Uri?,
    generatedBitmap: Bitmap?,
    aiResponse: String,
    styleName: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(scrollState)
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "¡Resultado Listo!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Estilo: $styleName",
            fontSize = 18.sp,
            color = DecoGreen,
            fontWeight = FontWeight.Medium
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // =========================
        // IMAGEN RESULTADO
        // =========================

        Card(
            shape = RoundedCornerShape(24.dp),

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 250.dp, max = 350.dp),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp)),

                contentAlignment = Alignment.Center
            ) {

                when {

                    // IMAGEN IA
                    generatedBitmap != null -> {

                        Image(
                            bitmap = generatedBitmap.asImageBitmap(),
                            contentDescription = "Imagen generada por IA",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // IMAGEN GALERÍA
                    selectedImageUri != null -> {

                        Image(
                            painter = rememberAsyncImagePainter(
                                model = selectedImageUri
                            ),
                            contentDescription = "Imagen seleccionada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // IMAGEN CÁMARA
                    capturedImage != null -> {

                        Image(
                            bitmap = capturedImage.asImageBitmap(),
                            contentDescription = "Imagen capturada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // SIN IMAGEN
                    else -> {

                        Text(
                            text = "No hay imagen disponible",
                            color = Color.Gray,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        // =========================
        // RESPUESTA IA
        // =========================

        Card(
            shape = RoundedCornerShape(24.dp),

            colors = CardDefaults.cardColors(
                containerColor = NavyLight
            ),

            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "✨ Sugerencia Profesional",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = aiResponse,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = TextGray
                )
            }
        }

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        // =========================
        // BOTONES
        // =========================

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // FAVORITOS
            Button(
                onClick = onToggleFavorite,

                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (isFavorite) {
                            Color.Red
                        } else {
                            DecoBlue
                        }
                )
            ) {

                Icon(
                    imageVector =
                        if (isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },

                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text =
                        if (isFavorite) {
                            "Favorito"
                        } else {
                            "Guardar"
                        }
                )
            }

            // COMPARTIR
            Button(
                onClick = { },

                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyLight
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text("Compartir")
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // VOLVER
        TextButton(
            onClick = onBack,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = "Probar otro estilo",
                color = TextGray
            )
        }

        Spacer(
            modifier = Modifier.height(100.dp)
        )
    }
}