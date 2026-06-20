package com.example.decoai.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.decoai.model.DecorationStyle
import com.example.decoai.model.RoomType
import com.example.decoai.model.decorationStyles
import com.example.decoai.model.roomTypes
import com.example.decoai.ui.theme.*

@Composable
fun StyleSelectionScreen(
    selectedStyle: DecorationStyle?,
    selectedRoomType: RoomType?,
    customPrompt: String,
    onStyleSelected: (DecorationStyle) -> Unit,
    onRoomTypeSelected: (RoomType) -> Unit,
    onCustomPromptChanged: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDark)
            .verticalScroll(scrollState)
            .padding(24.dp)
    ) {

        // =========================
        // TÍTULO
        // =========================

        Text(
            text = "Selecciona un Estilo",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Text(
            text = "¿Cómo quieres que luzca tu espacio?",
            fontSize = 16.sp,
            color = TextGray,
            modifier = Modifier.padding(
                top = 8.dp,
                bottom = 24.dp
            )
        )

        // =========================
        // TIPO DE HABITACIÓN
        // =========================

        Text(
            text = "Tipo de habitación",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        roomTypes.chunked(2).forEach { pair ->

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                pair.forEach { roomType ->

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    ) {

                        RoomTypeCard(
                            roomType = roomType,
                            isSelected =
                                selectedRoomType?.id == roomType.id,
                            onClick = {
                                onRoomTypeSelected(roomType)
                            }
                        )
                    }
                }

                if (pair.size == 1) {

                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        // =========================
        // ESTILOS
        // =========================

        Text(
            text = "Estilo de decoración",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        decorationStyles.chunked(2).forEach { pair ->

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                pair.forEach { style ->

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    ) {

                        StyleCard(
                            style = style,
                            isSelected =
                                selectedStyle?.id == style.id,
                            onClick = {
                                onStyleSelected(style)
                            }
                        )
                    }
                }

                if (pair.size == 1) {

                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // =========================
        // PROMPT PERSONALIZADO
        // =========================

        Text(
            text = "Indicaciones adicionales (opcional)",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = customPrompt,

            onValueChange = onCustomPromptChanged,

            placeholder = {

                Text(
                    text =
                        "Ej: quiero un ambiente más cálido, elegante y luminoso",
                    fontSize = 14.sp
                )
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),

            shape = RoundedCornerShape(16.dp),

            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = NavyLight,
                unfocusedContainerColor = NavyLight,
                cursorColor = DecoBlue,
                focusedBorderColor = DecoBlue,
                unfocusedBorderColor = Color.Transparent,
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // =========================
        // BOTONES
        // =========================

        Row(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedButton(
                onClick = onBack,

                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                )
            ) {

                Text("Atrás")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onContinue,

                enabled =
                    selectedStyle != null &&
                            selectedRoomType != null,

                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = DecoBlue,
                    disabledContainerColor = Color.Gray
                )
            ) {

                Text(
                    text = "Continuar",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun StyleCard(
    style: DecorationStyle,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    Card(
        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                if (isSelected) {
                    DecoBlue
                } else {
                    NavyLight
                }
        ),

        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable {
                onClick()
            }
    ) {

        Column(
            modifier = Modifier.padding(12.dp),

            horizontalAlignment = Alignment.Start,

            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = style.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = style.description,

                fontSize = 11.sp,

                color =
                    if (isSelected) {
                        Color(0xFFE2E8F0)
                    } else {
                        TextDarkGray
                    },

                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun RoomTypeCard(
    roomType: RoomType,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    Card(
        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                if (isSelected) {
                    DecoGreen
                } else {
                    NavyLight
                }
        ),

        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clickable {
                onClick()
            }
    ) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {

            Text(
                text = roomType.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}